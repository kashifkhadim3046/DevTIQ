<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

if (current_applicant()) {
    header('Location: /applicant/dashboard.php');
    exit;
}

$err = null;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $email = strtolower(trim((string)($_POST['email'] ?? '')));
    $password = (string)($_POST['password'] ?? '');
    $remember = !empty($_POST['remember_me']);

    $rl = check_rate_limit('applicant_login_' . $email);
    if (!$rl['allowed']) {
        $err = $rl['message'];
    } else {
        $stmt = db()->prepare('SELECT id, password_hash FROM applicants WHERE email = ? LIMIT 1');
        $stmt->execute([$email]);
        $row = $stmt->fetch();
        if (!$row || !password_verify($password, $row['password_hash'])) {
            record_rate_failure('applicant_login_' . $email);
            $err = 'Invalid email address or password.';
        } else {
            clear_rate_limit('applicant_login_' . $email);
            session_regenerate_id(true);
            $_SESSION['applicant_id'] = (int)$row['id'];
            unset($_SESSION['admin_id'], $_SESSION['admin_role']);
            if ($remember) {
                set_applicant_remember_cookie((int)$row['id']);
            }
            header('Location: /applicant/dashboard.php');
            exit;
        }
    }
}
render_header('Applicant Login');
?>
<div class="container" style="max-width:520px;">
  <div class="glass-card">
    <p class="eyebrow">Applicant Portal</p>
    <h1>Applicant Sign In</h1>
    <?php if ($err): ?><div class="alert alert-error"><?= e($err) ?></div><?php endif; ?>
    <form method="POST">
      <?= csrf_field() ?>
      <div class="form-group"><label>Email Address</label><input type="email" name="email" class="form-control" required></div>
      <div class="form-group">
        <label>Password</label>
        <div class="pw-wrap">
          <input type="password" id="loginPw" name="password" class="form-control" required>
          <button type="button" class="pw-toggle" data-toggle-pw="loginPw">Show</button>
        </div>
      </div>
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;">
        <label style="font-size:13px;"><input type="checkbox" name="remember_me" value="1"> Remember me</label>
        <a href="/applicant/forgot-password.php" style="font-size:13px;color:var(--electric);">Forgot password?</a>
      </div>
      <button type="submit" class="btn btn-primary" style="width:100%;">Sign In</button>
    </form>
    <p class="muted" style="margin-top:14px;">New to DevTIQ? <a href="/applicant/register.php" style="color:var(--electric);">Create an applicant account</a></p>
  </div>
</div>
<?php render_footer(); ?>
