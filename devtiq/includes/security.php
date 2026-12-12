<?php
declare(strict_types=1);

require_once __DIR__ . '/database.php';

function e(?string $value): string
{
    return htmlspecialchars((string)$value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function csrf_token(): string
{
    if (empty($_SESSION['csrf_token'])) {
        $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
    }
    return $_SESSION['csrf_token'];
}

function csrf_field(): string
{
    return '<input type="hidden" name="csrf_token" value="' . e(csrf_token()) . '">';
}

function verify_csrf(): void
{
    $submitted = $_POST['csrf_token'] ?? '';
    $sessionToken = $_SESSION['csrf_token'] ?? '';
    if (!is_string($submitted) || $sessionToken === '' || !hash_equals($sessionToken, $submitted)) {
        http_response_code(403);
        exit('Security validation failed (invalid CSRF token). Please refresh and try again.');
    }
}

function client_ip_hash(): string
{
    $ip = $_SERVER['REMOTE_ADDR'] ?? '0.0.0.0';
    return hash('sha256', $ip . '|' . APP_SECRET_KEY);
}

function check_rate_limit(string $scope, int $maxAttempts = 5, int $windowSeconds = 300): array
{
    $key = hash('sha256', $scope . '|' . client_ip_hash());
    $now = time();
    $stmt = db()->prepare('SELECT attempts, window_start, locked_until FROM rate_limits WHERE rate_key = ?');
    $stmt->execute([$key]);
    $row = $stmt->fetch();

    if ($row && (int)$row['locked_until'] > $now) {
        $wait = (int)$row['locked_until'] - $now;
        return ['allowed' => false, 'message' => "Too many attempts. Please wait {$wait} seconds."];
    }
    if ($row && ($now - (int)$row['window_start']) > $windowSeconds) {
        db()->prepare('DELETE FROM rate_limits WHERE rate_key = ?')->execute([$key]);
    }
    return ['allowed' => true, 'key' => $key];
}

function record_rate_failure(string $scope, int $maxAttempts = 5, int $windowSeconds = 300): void
{
    $key = hash('sha256', $scope . '|' . client_ip_hash());
    $now = time();
    $stmt = db()->prepare('SELECT attempts, window_start FROM rate_limits WHERE rate_key = ?');
    $stmt->execute([$key]);
    $row = $stmt->fetch();

    if (!$row || ($now - (int)$row['window_start']) > $windowSeconds) {
        $locked = ($maxAttempts <= 1) ? $now + $windowSeconds : 0;
        $up = db()->prepare('REPLACE INTO rate_limits (rate_key, attempts, window_start, locked_until) VALUES (?, 1, ?, ?)');
        $up->execute([$key, $now, $locked]);
    } else {
        $attempts = (int)$row['attempts'] + 1;
        $locked = ($attempts >= $maxAttempts) ? $now + $windowSeconds : 0;
        $up = db()->prepare('UPDATE rate_limits SET attempts = ?, locked_until = ? WHERE rate_key = ?');
        $up->execute([$attempts, $locked, $key]);
    }
}

function clear_rate_limit(string $scope): void
{
    $key = hash('sha256', $scope . '|' . client_ip_hash());
    db()->prepare('DELETE FROM rate_limits WHERE rate_key = ?')->execute([$key]);
}

function validate_strong_password(string $password): bool
{
    return strlen($password) >= 8
        && preg_match('/[A-Z]/', $password)
        && preg_match('/[a-z]/', $password)
        && preg_match('/[0-9]/', $password);
}

function validate_and_store_pdf_resume(array $file): array
{
    if (($file['error'] ?? UPLOAD_ERR_NO_FILE) !== UPLOAD_ERR_OK) {
        return ['ok' => false, 'error' => 'Please upload a valid PDF resume.'];
    }
    if (($file['size'] ?? 0) <= 0 || $file['size'] > MAX_RESUME_BYTES) {
        return ['ok' => false, 'error' => 'Resume PDF must be under 5 MB.'];
    }
    $ext = strtolower(pathinfo((string)$file['name'], PATHINFO_EXTENSION));
    if ($ext !== 'pdf') {
        return ['ok' => false, 'error' => 'Only PDF files are accepted for resumes.'];
    }
    $handle = fopen($file['tmp_name'], 'rb');
    $magic = $handle ? fread($handle, 5) : '';
    if ($handle) fclose($handle);
    if ($magic !== '%PDF-') {
        return ['ok' => false, 'error' => 'Uploaded file does not have a valid PDF signature.'];
    }
    if (!is_dir(RESUME_UPLOAD_DIR)) {
        mkdir(RESUME_UPLOAD_DIR, 0755, true);
    }
    $safeName = 'resume_' . bin2hex(random_bytes(16)) . '.pdf';
    $dest = RESUME_UPLOAD_DIR . $safeName;
    if (!move_uploaded_file($file['tmp_name'], $dest)) {
        return ['ok' => false, 'error' => 'Unable to store uploaded resume.'];
    }
    return ['ok' => true, 'filename' => $safeName];
}
