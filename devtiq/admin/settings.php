<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$admin = require_admin();
$msg = null;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $stmt = db()->prepare('UPDATE company_settings SET company_name=?, tagline=?, company_email=?, founder_name=?, authorized_signature=?, verification_url=?, offer_prefix=?, certificate_prefix=?, smtp_host=?, smtp_port=?, smtp_user=?, smtp_pass=?, smtp_from_name=? WHERE id=1');
    $stmt->execute([
        trim((string)$_POST['company_name']),
        trim((string)$_POST['tagline']),
        trim((string)$_POST['company_email']),
        trim((string)$_POST['founder_name']),
        trim((string)$_POST['authorized_signature']),
        trim((string)$_POST['verification_url']),
        strtoupper(trim((string)$_POST['offer_prefix'])),
        strtoupper(trim((string)$_POST['certificate_prefix'])),
        trim((string)$_POST['smtp_host']),
        (int)($_POST['smtp_port'] ?: 587),
        trim((string)$_POST['smtp_user']),
        trim((string)$_POST['smtp_pass']),
        trim((string)$_POST['smtp_from_name']),
    ]);
    $msg = 'Platform and SMTP settings saved.';
}
$s = company_settings();
render_header('Admin Settings');
?>
<div class="container" style="max-width:760px;">
  <div class="glass-card">
    <div style="display:flex;justify-content:space-between;align-items:center;">
      <h1>Admin &amp; SMTP Settings</h1>
      <a href="/admin/dashboard.php" class="btn btn-outline">Dashboard</a>
    </div>
    <?php if ($msg): ?><div class="alert alert-success" style="margin-top:12px;"><?= e($msg) ?></div><?php endif; ?>
    <form method="POST" style="margin-top:14px;">
      <?= csrf_field() ?>
      <div class="grid-2">
        <div class="form-group"><label>Company Name</label><input name="company_name" class="form-control" value="<?= e($s['company_name']) ?>"></div>
        <div class="form-group"><label>Tagline</label><input name="tagline" class="form-control" value="<?= e($s['tagline']) ?>"></div>
        <div class="form-group"><label>Founder Name</label><input name="founder_name" class="form-control" value="<?= e($s['founder_name']) ?>"></div>
        <div class="form-group"><label>Authorized Signature</label><input name="authorized_signature" class="form-control" value="<?= e($s['authorized_signature']) ?>"></div>
        <div class="form-group"><label>Admin / Company Email</label><input name="company_email" class="form-control" value="<?= e($s['company_email']) ?>"></div>
        <div class="form-group"><label>Verification URL</label><input name="verification_url" class="form-control" value="<?= e($s['verification_url']) ?>"></div>
        <div class="form-group"><label>Offer Letter Prefix</label><input name="offer_prefix" class="form-control" value="<?= e($s['offer_prefix']) ?>"></div>
        <div class="form-group"><label>Certificate Prefix</label><input name="certificate_prefix" class="form-control" value="<?= e($s['certificate_prefix']) ?>"></div>
        <div class="form-group"><label>SMTP Host</label><input name="smtp_host" class="form-control" value="<?= e((string)$s['smtp_host']) ?>"></div>
        <div class="form-group"><label>SMTP Port</label><input name="smtp_port" class="form-control" value="<?= e((string)$s['smtp_port']) ?>"></div>
        <div class="form-group"><label>SMTP Username</label><input name="smtp_user" class="form-control" value="<?= e((string)$s['smtp_user']) ?>"></div>
        <div class="form-group"><label>SMTP Password</label><input type="password" name="smtp_pass" class="form-control" value="<?= e((string)$s['smtp_pass']) ?>"></div>
      </div>
      <div class="form-group"><label>SMTP From Name</label><input name="smtp_from_name" class="form-control" value="<?= e((string)$s['smtp_from_name']) ?>"></div>
      <button type="submit" class="btn btn-primary">Save Settings</button>
    </form>
  </div>
</div>
<?php render_footer(); ?>
