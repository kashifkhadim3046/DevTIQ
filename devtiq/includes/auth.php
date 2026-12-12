<?php
declare(strict_types=1);

require_once __DIR__ . '/security.php';

function current_applicant(): ?array
{
    if (!empty($_SESSION['applicant_id'])) {
        $stmt = db()->prepare('SELECT id, full_name, email, mobile_number, country, university, education_level FROM applicants WHERE id = ?');
        $stmt->execute([(int)$_SESSION['applicant_id']]);
        $row = $stmt->fetch();
        if ($row) return $row;
    }

    if (!empty($_COOKIE['devtiq_remember'])) {
        $parts = explode(':', $_COOKIE['devtiq_remember'], 2);
        if (count($parts) === 2) {
            [$uid, $token] = $parts;
            $stmt = db()->prepare('SELECT id, full_name, email, mobile_number, country, university, education_level, remember_token_hash FROM applicants WHERE id = ?');
            $stmt->execute([(int)$uid]);
            $row = $stmt->fetch();
            if ($row && !empty($row['remember_token_hash']) && hash_equals($row['remember_token_hash'], hash_hmac('sha256', $token, APP_SECRET_KEY))) {
                session_regenerate_id(true);
                $_SESSION['applicant_id'] = (int)$row['id'];
                unset($row['remember_token_hash']);
                return $row;
            }
        }
    }
    return null;
}

function require_applicant(): array
{
    $applicant = current_applicant();
    if (!$applicant) {
        header('Location: /applicant/login.php');
        exit;
    }
    return $applicant;
}

function set_applicant_remember_cookie(int $applicantId): void
{
    $token = bin2hex(random_bytes(32));
    $hash = hash_hmac('sha256', $token, APP_SECRET_KEY);
    db()->prepare('UPDATE applicants SET remember_token_hash = ? WHERE id = ?')->execute([$hash, $applicantId]);
    $isHttps = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off');
    setcookie('devtiq_remember', $applicantId . ':' . $token, [
        'expires' => time() + (30 * 86400),
        'path' => '/',
        'secure' => $isHttps,
        'httponly' => true,
        'samesite' => 'Lax',
    ]);
}

function current_admin(): ?array
{
    if (empty($_SESSION['admin_id']) || empty($_SESSION['admin_role']) || $_SESSION['admin_role'] !== 'FOUNDER') {
        return null;
    }
    $stmt = db()->prepare('SELECT id, full_name, email, role FROM admins WHERE id = ?');
    $stmt->execute([(int)$_SESSION['admin_id']]);
    return $stmt->fetch() ?: null;
}

function require_admin(): array
{
    $admin = current_admin();
    if (!$admin) {
        header('Location: /admin/login.php');
        exit;
    }
    return $admin;
}

function logout_all(): void
{
    if (!empty($_SESSION['applicant_id'])) {
        db()->prepare('UPDATE applicants SET remember_token_hash = NULL WHERE id = ?')->execute([(int)$_SESSION['applicant_id']]);
    }
    setcookie('devtiq_remember', '', time() - 3600, '/');
    $_SESSION = [];
    session_destroy();
}
