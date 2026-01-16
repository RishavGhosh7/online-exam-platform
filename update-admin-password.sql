-- Update admin password to admin123
USE online_exam_system;

-- Generate BCrypt hash for "admin123" - this is a pre-generated hash
UPDATE users 
SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ3m2'
WHERE username = 'admin';

-- If the above doesn't work, let's create a new hash
-- First, let's verify the current hash matches
SELECT username, LEFT(password, 30) as password_hash FROM users WHERE username = 'admin';
