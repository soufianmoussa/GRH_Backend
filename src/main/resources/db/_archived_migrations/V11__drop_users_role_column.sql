-- ============================================================================
-- V11: Drop the legacy role column from users table
--
-- The role data has been migrated to user_roles join table in V10.
-- This column is no longer mapped by the User entity.
-- ============================================================================

ALTER TABLE users DROP COLUMN IF EXISTS role;
