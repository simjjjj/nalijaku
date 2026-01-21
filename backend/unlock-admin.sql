UPDATE users SET account_locked = 0, account_enabled = 1 WHERE id = 1;
SELECT id, username, account_locked, account_enabled FROM users WHERE id = 1;
