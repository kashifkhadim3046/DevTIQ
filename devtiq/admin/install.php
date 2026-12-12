<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$existingCount = (int)db()->query('SELECT COUNT(*) FROM admins')->fetchColumn();
$err = null;
$msg = null;

if ($existingCount === 0 && $_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $name = trim((string)($_POST['full_name'] ?? ''));
    $email = strtolower(trim((string)($_POST['email'] ?? '')));
    $pw = (string)($_POST['password'] ?? '');
    $confirm = (string)($_POST['confirm_password'] ?? '');

    if ($name === '' || !filter_var($email, FILTER_VALIDATE_EMAIL)) {
        $err = 'Enter a valid founder name and email address.';
    } elseif (!validate_strong_password($pw) || $pw !== $confirm) {
        $err = 'Password must be 8+ characters with upper, lower, and a digit, and match confirmation.';
    } else {
        $hash = password_hash($pw, PASSWORD_DEFAULT);
        db()->prepare("INSERT INTO admins (full_name, email, password_hash, role) VALUES (?, ?, ?, 'FOUNDER')")
            ->execute([$name, $email, $hash]);
        db()->prepare('UPDATE company_settings SET founder_name = ?, company_email = ?, authorized_signature = ? WHERE id = 1')
            ->execute([$name, $email, $name . ' — Founder, DevTIQ']);
        $msg = 'Founder Admin account initialized! Delete /admin/install.php or leave it locked.';
        $existingCount = 1;
    }
}
render_header('Founder Admin Setup');
?>
<div class="container" style="max-width:560px;">
  <div class="glass-card">
    <p class="eyebrow">One-Time Security Initialization</p>
    <h1>Configure Founder Admin</h1>
    <?php if ($msg): ?><div class="alert alert-success"><?= e($msg) ?> <a href="/admin/login.php" style="color:#fff;">Go to Admin Login</a></div><?php endif; ?>
    <?php if ($err): ?><div class="alert alert-error"><?= e($err) ?></div><?php endif; ?>

    <?php if ($existingCount > 0): ?>
      <div class="alert alert-warn">Founder account is already initialized. Public admin registration is permanently disabled.</div>
      <a href="/admin/login.php" class="btn btn-primary">Proceed to Founder Login</a>
    <?php else: ?>
      <form method="POST">
        <?= csrf_field() ?>
        <div class="form-group"><label>Founder Full Name</label><input type="text" name="full_name" class="form-control" required></div>
        <div class="form-group"><label>Founder Email</label><input type="email" name="email" class="form-control" required></div>
        <div class="form-group"><label>Password (8+ chars, upper/lower/digit)</label><input type="password" name="password" class="form-control" required></div>
        <div class="form-group"><label>Confirm Password</label><input type="password" name="confirm_password" class="form-control" required></div>
        <button type="submit" class="btn btn-primary">Initialize Founder Account</button>
      </form>
    <?php endif; ?>
  </div>
</div>
<?php render_footer(); ?>
