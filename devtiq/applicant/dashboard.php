<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$applicant = require_applicant();
$aid = (int)$applicant['id'];

$apps = db()->prepare('SELECT a.*, p.title AS program_title, p.department FROM internship_applications a JOIN internship_programs p ON a.program_id = p.id WHERE a.applicant_id = ? ORDER BY a.created_at DESC');
$apps->execute([$aid]);
$applications = $apps->fetchAll();

$enr = db()->prepare('SELECT * FROM internship_enrollments WHERE applicant_id = ? ORDER BY created_at DESC');
$enr->execute([$aid]);
$enrollments = $enr->fetchAll();

$offers = db()->prepare('SELECT * FROM offer_letters WHERE applicant_id = ? ORDER BY created_at DESC');
$offers->execute([$aid]);
$offerRows = $offers->fetchAll();

$certs = db()->prepare('SELECT * FROM certificates WHERE applicant_id = ? ORDER BY created_at DESC');
$certs->execute([$aid]);
$certRows = $certs->fetchAll();

$notifs = db()->prepare('SELECT * FROM notifications WHERE applicant_id = ? ORDER BY created_at DESC LIMIT 10');
$notifs->execute([$aid]);
$notifications = $notifs->fetchAll();

render_header('Applicant Dashboard');
?>
<div class="container">
  <div class="glass-card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:14px;">
    <div>
      <p class="eyebrow">Applicant Dashboard</p>
      <h1>Welcome, <?= e($applicant['full_name']) ?></h1>
      <p class="muted"><?= e($applicant['university']) ?> · <?= e($applicant['country']) ?></p>
    </div>
    <div style="display:flex;gap:10px;flex-wrap:wrap;">
      <a href="/applicant/applications.php" class="btn btn-primary">New Application</a>
      <a href="/applicant/documents.php" class="btn btn-outline">Offer Letters &amp; Certs</a>
      <a href="/applicant/profile.php" class="btn btn-outline">Profile</a>
      <a href="/logout.php" class="btn btn-danger">Logout</a>
    </div>
  </div>

  <div class="grid-3" style="margin-top:20px;">
    <div class="glass-card"><p class="muted">Submitted Applications</p><h2><?= count($applications) ?></h2></div>
    <div class="glass-card"><p class="muted">Offer Letters</p><h2><?= count($offerRows) ?></h2></div>
    <div class="glass-card"><p class="muted">Completion Certificates</p><h2><?= count($certRows) ?></h2></div>
  </div>

  <div class="glass-card" style="margin-top:20px;">
    <h3>My Applications</h3>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Program</th><th>Department</th><th>Status</th><th>Submitted</th></tr></thead>
        <tbody>
          <?php foreach ($applications as $app): ?>
            <tr>
              <td><?= e($app['program_title']) ?></td>
              <td><?= e($app['department']) ?></td>
              <td><span class="badge badge-blue"><?= e($app['status']) ?></span></td>
              <td><?= e($app['created_at']) ?></td>
            </tr>
          <?php endforeach; ?>
          <?php if (empty($applications)): ?><tr><td colspan="4" class="muted">No applications submitted yet.</td></tr><?php endif; ?>
        </tbody>
      </table>
    </div>
  </div>

  <?php if (!empty($enrollments)): ?>
    <div class="glass-card" style="margin-top:20px;">
      <h3>Internship Details</h3>
      <?php foreach ($enrollments as $eRow): ?>
        <p><strong><?= e($eRow['internship_code']) ?></strong> — <?= e($eRow['position']) ?> (<?= e($eRow['start_date']) ?> to <?= e($eRow['end_date']) ?>) · <span class="badge badge-green"><?= e($eRow['completion_status']) ?></span></p>
      <?php endforeach; ?>
    </div>
  <?php endif; ?>

  <div class="glass-card" style="margin-top:20px;">
    <h3>Notifications</h3>
    <?php foreach ($notifications as $n): ?>
      <p><strong><?= e($n['title']) ?>:</strong> <span class="muted"><?= e($n['message']) ?></span></p>
    <?php endforeach; ?>
  </div>
</div>
<?php render_footer(); ?>
