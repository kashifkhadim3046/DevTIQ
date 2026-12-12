<?php
declare(strict_types=1);
require_once __DIR__ . '/includes/functions.php';

$msg = null;
$err = null;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $name = trim((string)($_POST['full_name'] ?? ''));
    $email = trim((string)($_POST['email'] ?? ''));
    $division = trim((string)($_POST['division'] ?? 'DevTIQ Technologies'));
    $subject = trim((string)($_POST['subject'] ?? ''));
    $body = trim((string)($_POST['message'] ?? ''));

    if ($name === '' || !filter_var($email, FILTER_VALIDATE_EMAIL) || $subject === '' || strlen($body) < 10) {
        $err = 'Please complete all fields with a valid email and message (10+ characters).';
    } else {
        $stmt = db()->prepare('INSERT INTO contact_messages (full_name, email, division, subject, message) VALUES (?, ?, ?, ?, ?)');
        $stmt->execute([$name, $email, $division, $subject, $body]);
        $msg = 'Thank you. Your inquiry has been stored for the DevTIQ team.';
    }
}
render_header('Contact Us', 'contact');
?>
<div class="container" style="max-width:720px;">
  <div class="glass-card">
    <p class="eyebrow">Contact Us</p>
    <h1>Connect With DevTIQ</h1>
    <?php if ($msg): ?><div class="alert alert-success"><?= e($msg) ?></div><?php endif; ?>
    <?php if ($err): ?><div class="alert alert-error"><?= e($err) ?></div><?php endif; ?>
    <form method="POST">
      <?= csrf_field() ?>
      <div class="form-group">
        <label>Division</label>
        <select name="division" class="form-control">
          <option value="DevTIQ Technologies">DevTIQ Technologies</option>
          <option value="DevTIQ Global Internships">DevTIQ Global Internships</option>
        </select>
      </div>
      <div class="form-group"><label>Full Name</label><input type="text" name="full_name" class="form-control" required></div>
      <div class="form-group"><label>Email Address</label><input type="email" name="email" class="form-control" required></div>
      <div class="form-group"><label>Subject</label><input type="text" name="subject" class="form-control" required></div>
      <div class="form-group"><label>Message</label><textarea name="message" rows="4" class="form-control" required></textarea></div>
      <button type="submit" class="btn btn-primary">Send Message</button>
    </form>
  </div>
</div>
<?php render_footer(); ?>
