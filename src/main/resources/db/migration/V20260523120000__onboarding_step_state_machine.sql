-- =============================================================================
-- Onboarding step state machine cleanup (Slice 1)
-- -----------------------------------------------------------------------------
-- Replaces the free-text step_key + reused OnboardingStatus-typed step status
-- with two dedicated enums backing the formal state machine:
--   - step_key   becomes OnboardingStepType  (MATRICULE_ALLOCATION,
--                ACCOUNT_ACTIVATION, PROFILE, DOCUMENTS, REVIEW, VALIDATION)
--   - status     becomes OnboardingStepStatus (PENDING, IN_PROGRESS, COMPLETED)
--
-- The existing onboarding_processes.current_step VARCHAR column already holds
-- canonical names ("PROFILE", "DOCUMENTS", "VALIDATION") so the only change
-- there is the length (VARCHAR(80) -> VARCHAR(40)) to match the enum.
--
-- Existing rows are migrated:
--   * step_key values are kept as-is (already match the enum names).
--   * status PROFILE_INCOMPLETE / IN_PROGRESS -> PENDING / IN_PROGRESS;
--     statuses VALIDATED / ACTIVE             -> COMPLETED;
--     status   PENDING_VALIDATION             -> IN_PROGRESS;
--     status   REJECTED                       -> PENDING.
--   * Missing steps for the new flow (MATRICULE_ALLOCATION, ACCOUNT_ACTIVATION,
--     REVIEW) are backfilled so existing onboardings stay queryable. Their
--     statuses are set to COMPLETED for processes that have already moved past
--     them, otherwise PENDING.
-- =============================================================================

-- 1) Onboarding steps: status enum + step_type rename ------------------------

-- Drop the default that referenced the old enum so we can rewrite values.
ALTER TABLE onboarding_steps ALTER COLUMN status DROP DEFAULT;

UPDATE onboarding_steps
SET status = CASE status
    WHEN 'PROFILE_INCOMPLETE'   THEN 'PENDING'
    WHEN 'IN_PROGRESS'          THEN 'IN_PROGRESS'
    WHEN 'PENDING_VALIDATION'   THEN 'IN_PROGRESS'
    WHEN 'VALIDATED'            THEN 'COMPLETED'
    WHEN 'ACTIVE'               THEN 'COMPLETED'
    WHEN 'REJECTED'             THEN 'PENDING'
    ELSE 'PENDING'
END;

ALTER TABLE onboarding_steps ALTER COLUMN status SET DEFAULT 'PENDING';

-- Shorten step_key column so it fits the enum naming.
ALTER TABLE onboarding_steps ALTER COLUMN step_key TYPE VARCHAR(40);

-- 2) Onboarding processes: current_step type alignment -----------------------

ALTER TABLE onboarding_processes ALTER COLUMN current_step TYPE VARCHAR(40);

-- 3) Backfill missing steps for the new 6-step model -------------------------

-- MATRICULE_ALLOCATION: always completed at process creation time.
INSERT INTO onboarding_steps (process_id, step_key, status, completed_at, created_at, updated_at)
SELECT p.id, 'MATRICULE_ALLOCATION', 'COMPLETED', p.started_at, p.started_at, p.started_at
FROM onboarding_processes p
WHERE NOT EXISTS (
    SELECT 1 FROM onboarding_steps s
    WHERE s.process_id = p.id AND s.step_key = 'MATRICULE_ALLOCATION'
);

-- ACCOUNT_ACTIVATION: completed when at least one invitation has been USED.
INSERT INTO onboarding_steps (process_id, step_key, status, completed_at, created_at, updated_at)
SELECT p.id,
       'ACCOUNT_ACTIVATION',
       CASE WHEN EXISTS (
            SELECT 1 FROM onboarding_invitations i
            WHERE i.onboarding_process_id = p.id AND i.status = 'USED'
       ) THEN 'COMPLETED' ELSE 'IN_PROGRESS' END,
       (SELECT MAX(i.used_at) FROM onboarding_invitations i
            WHERE i.onboarding_process_id = p.id AND i.status = 'USED'),
       p.started_at, p.started_at
FROM onboarding_processes p
WHERE NOT EXISTS (
    SELECT 1 FROM onboarding_steps s
    WHERE s.process_id = p.id AND s.step_key = 'ACCOUNT_ACTIVATION'
);

-- REVIEW: completed when the process has been submitted at least once.
INSERT INTO onboarding_steps (process_id, step_key, status, completed_at, created_at, updated_at)
SELECT p.id,
       'REVIEW',
       CASE WHEN p.submitted_at IS NOT NULL THEN 'COMPLETED' ELSE 'PENDING' END,
       p.submitted_at,
       p.started_at, p.started_at
FROM onboarding_processes p
WHERE NOT EXISTS (
    SELECT 1 FROM onboarding_steps s
    WHERE s.process_id = p.id AND s.step_key = 'REVIEW'
);

-- Existing PROFILE / DOCUMENTS / VALIDATION rows: promote their status when
-- the process has clearly moved past them.
UPDATE onboarding_steps s
SET status = 'COMPLETED',
    completed_at = COALESCE(s.completed_at, p.submitted_at)
FROM onboarding_processes p
WHERE s.process_id = p.id
  AND s.step_key IN ('PROFILE', 'DOCUMENTS')
  AND s.status <> 'COMPLETED'
  AND p.submitted_at IS NOT NULL;

UPDATE onboarding_steps s
SET status = 'COMPLETED',
    completed_at = COALESCE(s.completed_at, p.validated_at)
FROM onboarding_processes p
WHERE s.process_id = p.id
  AND s.step_key = 'VALIDATION'
  AND s.status <> 'COMPLETED'
  AND p.validated_at IS NOT NULL;
