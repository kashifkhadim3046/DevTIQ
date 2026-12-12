<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$applicant = require_applicant();
$aid = (int)$applicant['id'];
$msg = null;
$err = null;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $name = trim((string)($_POST['full_name'] ?? ''));
    $mobile = trim((string)($_POST['mobile_number'] ?? ''));
    $country = trim((string)($_POST['country'] ?? ''));
    $university = trim((string)($_POST['university'] ?? ''));
    $edu = trim((string)($_POST['education_level'] ?? ''));
    if ($name === '' || $mobile === '' || $country === '' || $university === '') {
        $err = 'All profile fields are required.';
    } else {
        db()->prepare('UPDATE applicants SET full_name = ?, mobile_number = ?, country = ?, university = ?, education_level = ? WHERE id = ?')
            ->execute([$name, $mobile, $country, $university, $edu, $aid]);
        $applicant = require_applicant();
        $msg = 'Profile updated.';
    }
}
render_header('Profile Settings');
?>
<div class="container" style="max-width:640px;">
  <div class="glass-card">
    <p class="eyebrow">Profile Settings</p>
    <h1>Update Account Details</h1>
    <?php if ($msg): ?><div class="alert alert-success"><?= e($msg) ?></div><?php endif; ?>
    <?php if ($err): ?><div class="alert alert-error"><?= e($err) ?></div><?php endif; ?>
    <form method="POST">
      <?= csrf_field() ?>
      <div class="form-group"><label>Full Name</label><input type="text" name="full_name" class="form-control" value="<?= e($applicant['full_name']) ?>" required></div>
      <div class="form-group"><label>Email (Locked)</label><input type="email" class="form-control" value="<?= e($applicant['email']) ?>" disabled></div>
      <div class="form-group"><label>Mobile Number</label><input type="text" name="mobile_number" class="form-control" value="<?= e($applicant['mobile_number']) ?>" required></div>
      <div class="form-group"><label>Country</label><input type="text" name="country" class="form-control" value="<?= e($applicant['country']) ?>" required></div>
      <div class="form-group"><label>University / Institution</label><input type="text" name="university" class="form-control" value="<?= e($applicant['university']) ?>" required></div>
      <div class="form-group"><label>Education Level</label><input type="text" name="education_level" class="form-control" value="<?= e($applicant['education_level']) ?>" required></div>
      <button type="submit" class="btn btn-primary">Save Profile</button>
    </form>
  </div>
</div>
<?php render_footer(); ?>
