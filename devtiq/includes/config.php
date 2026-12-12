<?php
declare(strict_types=1);

// InfinityFree / Production Configuration
// Update these values with your InfinityFree MySQL credentials from VistaPanel.
define('DB_HOST', getenv('DEVTIQ_DB_HOST') ?: 'sqlXXX.infinityfree.com');
define('DB_NAME', getenv('DEVTIQ_DB_NAME') ?: 'if0_XXXXXXXX_devtiq');
define('DB_USER', getenv('DEVTIQ_DB_USER') ?: 'if0_XXXXXXXX');
define('DB_PASS', getenv('DEVTIQ_DB_PASS') ?: '');
define('DB_CHARSET', 'utf8mb4');

// Base URL of your deployed site (no trailing slash)
define('APP_BASE_URL', getenv('DEVTIQ_BASE_URL') ?: 'https://yourdomain.com');

// Secret key for Remember-Me token HMAC (replace with a random 64-char hex string in production)
define('APP_SECRET_KEY', getenv('DEVTIQ_SECRET_KEY') ?: 'change_this_to_a_long_random_secret_string_before_deploying');

define('RESUME_UPLOAD_DIR', __DIR__ . '/../uploads/resumes/');
define('MAX_RESUME_BYTES', 5 * 1024 * 1024); // 5 MB PDF limit

if (session_status() === PHP_SESSION_NONE) {
    $isHttps = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off');
    session_set_cookie_params([
        'lifetime' => 0,
        'path' => '/',
        'secure' => $isHttps,
        'httponly' => true,
        'samesite' => 'Lax',
    ]);
    session_start();
}
