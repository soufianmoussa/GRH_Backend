-- ============================================================================
-- V10: Multi-role migration
--
-- Migrates from single-role column on users to a user_roles join table.
-- This supports users having multiple roles (e.g., AGENT + RESPONSABLE_UNITE).
-- Also renames RESPONSABLE to RESPONSABLE_UNITE for clarity.
--
-- Note:
-- - Avoid using special characters in SQL migration files
-- - Always use plain ASCII in comments to prevent encoding issues
-- ============================================================================

-- 1. Create the user_roles join table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id  BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role     VARCHAR(30) NOT NULL,
    PRIMARY KEY (user_id, role)
);

-- 2. Migrate existing single-role data into the join table
--    Also rename RESPONSABLE to RESPONSABLE_UNITE during migration
INSERT INTO user_roles (user_id, role)
SELECT id,
       CASE WHEN role = 'RESPONSABLE' THEN 'RESPONSABLE_UNITE' ELSE role END
FROM users
WHERE NOT EXISTS (SELECT 1 FROM user_roles WHERE user_roles.user_id = users.id);

-- 3. Drop the old role column constraint
ALTER TABLE users DROP CONSTRAINT IF EXISTS ck_users_role;
