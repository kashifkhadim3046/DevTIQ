<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

if (current_admin()) {
    header('Location: /admin/dashboard.php');
    exit;
}

$adminCount = (int)db()->query('SELECT COUNT(*) FROM admins')->fetchColumn();
$err = null;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $email = strtolower(trim((string)($_POST['email'] ?? '')));
    $password = (string)($_POST['password'] ?? '');
    $rl = check_rate_limit('admin_login_' . $email);
    if (!$rl['allowed']) {
        $err = $rl['message'];
    } else {
        $stmt = db()->prepare("SELECT id, password_hash, role FROM admins WHERE email = ? AND role = 'FOUNDER' LIMIT 1");
        $stmt->execute([$email]);
        $row = $stmt->fetch();
        if (!$row || !password_verify($password, $row['password_hash'])) {
            record_rate_failure('admin_login_' . $email);
            $err = 'Invalid founder credentials.';
        } else {
            clear_rate_limit('admin_login_' . $email);
            session_regenerate_id(true);
            unset($_SESSION['applicant_id']);
            $_SESSION['admin_id'] = (int)$row['id'];
            $_SESSION['admin_role'] = 'FOUNDER';
            header('Location: /admin/dashboard.php');
            exit;
        }
    }
}
render_header('Founder Admin Login');
?>
<div class="container" style="max-width:500px;">
  <div class="glass-card">
    <p class="eyebrow">Restricted Access</p>
    <h1>Founder Admin Login</h1>
    <p class="muted">Public registration is disabled. Only the configured founder email and password may enter.</p>
    <?php if ($adminCount === 0): ?>
      <div class="alert alert-warn">No founder account exists yet. <a href="/admin/install.php" style="color:#fff;font-weight:700;">Run Founder Setup</a>.</div>
    <?php endif; ?>
    <?php if ($err): ?><div class="alert alert-error"><?= e($err) ?></div><?php endif; ?>
    <form method="POST">
      <?= csrf_field() ?>
      <div class="form-group"><label>Founder Email</label><input type="email" name="email" class="form-control" required></div>
      <div class="form-group">
        <label>Password</label>
        <div class="pw-wrap">
          <input type="password" id="adminPw" name="password" class="form-control" required>
          <button type="button" class="pw-toggle" data-toggle-pw="adminPw">Show</button>
        </div>
      </div>
      <button type="submit" class="btn btn-primary" style="width:100%;">Authenticate Founder</button>
    </form>
  </div>
</div>
<?php render_footer(); ?>
