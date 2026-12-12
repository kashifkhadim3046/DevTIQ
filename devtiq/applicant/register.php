<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

if (current_applicant()) {
    header('Location: /applicant/dashboard.php');
    exit;
}

$err = null;
$success = null;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $fullName = trim((string)($_POST['full_name'] ?? ''));
    $email = strtolower(trim((string)($_POST['email'] ?? '')));
    $mobile = trim((string)($_POST['mobile_number'] ?? ''));
    $password = (string)($_POST['password'] ?? '');
    $confirm = (string)($_POST['confirm_password'] ?? '');
    $country = trim((string)($_POST['country'] ?? ''));
    $university = trim((string)($_POST['university'] ?? ''));
    $education = trim((string)($_POST['education_level'] ?? ''));

    if ($fullName === '' || !filter_var($email, FILTER_VALIDATE_EMAIL) || $mobile === '' || $country === '' || $university === '' || $education === '') {
        $err = 'Please fill in all required registration fields.';
    } elseif (!validate_strong_password($password)) {
        $err = 'Password must be at least 8 characters with uppercase, lowercase, and a number.';
    } elseif ($password !== $confirm) {
        $err = 'Password and Confirm Password do not match.';
    } else {
        $check = db()->prepare('SELECT id FROM applicants WHERE email = ? LIMIT 1');
        $check->execute([$email]);
        if ($check->fetch()) {
            $err = 'An applicant account with this email already exists.';
        } else {
            $hash = password_hash($password, PASSWORD_DEFAULT);
            $ins = db()->prepare('INSERT INTO applicants (full_name, email, mobile_number, password_hash, country, university, education_level) VALUES (?, ?, ?, ?, ?, ?, ?)');
            $ins->execute([$fullName, $email, $mobile, $hash, $country, $university, $education]);
            $newId = (int)db()->lastInsertId();
            add_applicant_notification($newId, 'Welcome to DevTIQ Global Internships', 'Your applicant account is ready. Submit your internship application anytime.');
            send_devtiq_email($email, $fullName, 'Welcome to DevTIQ Global Internships', "Hello {$fullName},\n\nYour DevTIQ applicant account has been created.\n\nRegards,\nDevTIQ Global Internships");
            $success = 'Registration successful! You can now sign in to your Applicant Portal.';
        }
    }
}
render_header('Applicant Registration');
?>
<div class="container" style="max-width:720px;">
  <div class="glass-card">
    <p class="eyebrow">Applicant Onboarding</p>
    <h1>Welcome to DevTIQ Global Internships!</h1>
    <p class="muted">Your journey towards practical experience, professional growth, and global opportunities starts here. Create your account to explore internship opportunities and manage your applications.</p>

    <?php if ($err): ?><div class="alert alert-error"><?= e($err) ?></div><?php endif; ?>
    <?php if ($success): ?>
      <div class="alert alert-success"><?= e($success) ?> <a href="/applicant/login.php" style="color:#fff;font-weight:700;">Sign In Now &rarr;</a></div>
    <?php endif; ?>

    <form method="POST">
      <?= csrf_field() ?>
      <div class="grid-2">
        <div class="form-group"><label>Full Name</label><input type="text" name="full_name" class="form-control" required></div>
        <div class="form-group"><label>Email Address</label><input type="email" name="email" class="form-control" required></div>
        <div class="form-group"><label>Mobile Number</label><input type="text" name="mobile_number" class="form-control" required></div>
        <div class="form-group"><label>Country</label><input type="text" name="country" class="form-control" required></div>
        <div class="form-group"><label>University / Institution</label><input type="text" name="university" class="form-control" required></div>
        <div class="form-group">
          <label>Education Level</label>
          <select name="education_level" class="form-control" required>
            <option value="Undergraduate">Undergraduate</option>
            <option value="Graduate / Master's">Graduate / Master's</option>
            <option value="PhD / Research">PhD / Research</option>
            <option value="Recent Graduate">Recent Graduate</option>
          </select>
        </div>
        <div class="form-group">
          <label>Password</label>
          <div class="pw-wrap">
            <input type="password" id="regPw" name="password" class="form-control" required>
            <button type="button" class="pw-toggle" data-toggle-pw="regPw">Show</button>
          </div>
        </div>
        <div class="form-group">
          <label>Confirm Password</label>
          <div class="pw-wrap">
            <input type="password" id="regConfirmPw" name="confirm_password" class="form-control" required>
            <button type="button" class="pw-toggle" data-toggle-pw="regConfirmPw">Show</button>
          </div>
        </div>
      </div>
      <button type="submit" class="btn btn-primary">Create Applicant Account</button>
      <a href="/applicant/login.php" class="btn btn-outline">Already Registered? Sign In</a>
    </form>
  </div>
</div>
<?php render_footer(); ?>
