<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$msg = null;
$err = null;
$token = trim((string)($_GET['token'] ?? $_POST['token'] ?? ''));

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $action = $_POST['action'] ?? 'request';
    if ($action === 'request') {
        $email = strtolower(trim((string)($_POST['email'] ?? '')));
        $stmt = db()->prepare('SELECT id, full_name FROM applicants WHERE email = ? LIMIT 1');
        $stmt->execute([$email]);
        $user = $stmt->fetch();
        if ($user) {
            $rawToken = bin2hex(random_bytes(24));
            $tokenHash = hash('sha256', $rawToken);
            $expires = date('Y-m-d H:i:s', time() + 1800);
            db()->prepare('INSERT INTO password_resets (email, token_hash, expires_at) VALUES (?, ?, ?)')->execute([$email, $tokenHash, $expires]);
            $resetLink = APP_BASE_URL . '/applicant/forgot-password.php?token=' . urlencode($rawToken);
            $mail = send_devtiq_email($email, $user['full_name'], 'DevTIQ Password Reset', "Reset your password using this link (valid 30 mins):\n{$resetLink}");
            if ($mail['sent']) {
                $msg = 'A password reset link has been emailed to your address.';
            } else {
                $err = 'Password reset token generated, but SMTP email could not be sent: ' . $mail['reason'];
            }
        } else {
            $err = 'No applicant account found with that email.';
        }
    } elseif ($action === 'reset') {
        $newPw = (string)($_POST['password'] ?? '');
        $confirm = (string)($_POST['confirm_password'] ?? '');
        if (!validate_strong_password($newPw) || $newPw !== $confirm) {
            $err = 'Passwords must match and have 8+ chars with upper, lower, and a digit.';
        } else {
            $hash = hash('sha256', $token);
            $stmt = db()->prepare('SELECT id, email FROM password_resets WHERE token_hash = ? AND used = 0 AND expires_at > NOW() ORDER BY id DESC LIMIT 1');
            $stmt->execute([$hash]);
            $resetRow = $stmt->fetch();
            if (!$resetRow) {
                $err = 'Invalid or expired password reset token.';
            } else {
                db()->prepare('UPDATE applicants SET password_hash = ? WHERE email = ?')->execute([password_hash($newPw, PASSWORD_DEFAULT), $resetRow['email']]);
                db()->prepare('UPDATE password_resets SET used = 1 WHERE id = ?')->execute([(int)$resetRow['id']]);
                $msg = 'Password updated! You may now sign in.';
                $token = '';
            }
        }
    }
}
render_header('Forgot Password');
?>
<div class="container" style="max-width:520px;">
  <div class="glass-card">
    <p class="eyebrow">Account Recovery</p>
    <h1>Reset Password</h1>
    <?php if ($msg): ?><div class="alert alert-success"><?= e($msg) ?></div><?php endif; ?>
    <?php if ($err): ?><div class="alert alert-error"><?= e($err) ?></div><?php endif; ?>
    <?php if ($token !== ''): ?>
      <form method="POST">
        <?= csrf_field() ?>
        <input type="hidden" name="action" value="reset">
        <input type="hidden" name="token" value="<?= e($token) ?>">
        <div class="form-group"><label>New Password</label><input type="password" name="password" class="form-control" required></div>
        <div class="form-group"><label>Confirm New Password</label><input type="password" name="confirm_password" class="form-control" required></div>
        <button type="submit" class="btn btn-primary">Update Password</button>
      </form>
    <?php else: ?>
      <form method="POST">
        <?= csrf_field() ?>
        <input type="hidden" name="action" value="request">
        <div class="form-group"><label>Registered Email Address</label><input type="email" name="email" class="form-control" required></div>
        <button type="submit" class="btn btn-primary">Send Reset Link</button>
      </form>
    <?php endif; ?>
  </div>
</div>
<?php render_footer(); ?>
