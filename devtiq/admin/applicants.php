<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$admin = require_admin();
$msg = null;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $appId = (int)($_POST['application_id'] ?? 0);
    $status = (string)($_POST['status'] ?? 'Submitted');
    $notes = trim((string)($_POST['admin_notes'] ?? ''));
    $allowed = ['Submitted', 'Under Review', 'Shortlisted', 'Selected', 'Rejected'];
    if (in_array($status, $allowed, true) && $appId > 0) {
        $stmt = db()->prepare('SELECT a.*, p.title AS prog_title, p.department, p.duration, p.start_date, p.end_date FROM internship_applications a JOIN internship_programs p ON a.program_id = p.id WHERE a.id = ?');
        $stmt->execute([$appId]);
        $app = $stmt->fetch();
        if ($app) {
            db()->prepare('UPDATE internship_applications SET status = ?, admin_notes = ? WHERE id = ?')->execute([$status, $notes, $appId]);
            if ($status === 'Selected') {
                $chk = db()->prepare('SELECT id FROM internship_enrollments WHERE application_id = ?');
                $chk->execute([$appId]);
                if (!$chk->fetch()) {
                    $code = next_document_id('internship_enrollments', 'internship_code', 'DTIQ-INT');
                    db()->prepare('INSERT INTO internship_enrollments (applicant_id, program_id, application_id, internship_code, student_name, position, department, duration, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
                        ->execute([$app['applicant_id'], $app['program_id'], $appId, $code, $app['full_name'], $app['prog_title'], $app['department'], $app['duration'], $app['start_date'], $app['end_date']]);
                }
            }
            add_applicant_notification((int)$app['applicant_id'], "Application Status: {$status}", "Your application for {$app['prog_title']} is now {$status}.");
            send_devtiq_email($app['email'], $app['full_name'], "DevTIQ Application Update: {$status}", "Hello {$app['full_name']},\n\nYour application for {$app['prog_title']} has been updated to: {$status}.");
            $msg = "Updated application #{$appId} to {$status}.";
        }
    }
}

$q = trim((string)($_GET['q'] ?? ''));
if ($q !== '') {
    $like = '%' . $q . '%';
    $stmt = db()->prepare('SELECT a.*, p.title AS program_title FROM internship_applications a JOIN internship_programs p ON a.program_id = p.id WHERE a.full_name LIKE ? OR a.email LIKE ? OR p.title LIKE ? ORDER BY a.created_at DESC');
    $stmt->execute([$like, $like, $like]);
    $rows = $stmt->fetchAll();
} else {
    $rows = db()->query('SELECT a.*, p.title AS program_title FROM internship_applications a JOIN internship_programs p ON a.program_id = p.id ORDER BY a.created_at DESC')->fetchAll();
}

render_header('Applicant Management');
?>
<div class="container">
  <div class="glass-card">
    <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
      <h1>Applicant &amp; Application Management</h1>
      <a href="/admin/dashboard.php" class="btn btn-outline">Dashboard</a>
    </div>
    <?php if ($msg): ?><div class="alert alert-success"><?= e($msg) ?></div><?php endif; ?>
    <form method="GET" style="display:flex;gap:10px;margin-top:12px;">
      <input type="text" name="q" class="form-control" placeholder="Search by applicant name, email, or program..." value="<?= e($q) ?>">
      <button type="submit" class="btn btn-primary">Search</button>
    </form>
  </div>

  <div style="display:grid;gap:16px;margin-top:20px;">
    <?php foreach ($rows as $r): ?>
      <div class="glass-card">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;">
          <h3><?= e($r['full_name']) ?> <span class="muted" style="font-size:14px;">(<?= e($r['email']) ?>)</span></h3>
          <span class="badge badge-blue"><?= e($r['status']) ?></span>
        </div>
        <p><strong>Program:</strong> <?= e($r['program_title']) ?> | <strong>University:</strong> <?= e($r['university']) ?> (<?= e($r['country']) ?>)</p>
        <p><strong>Skills:</strong> <?= e($r['skills']) ?> | <strong>Resume:</strong> <span class="mono"><?= e($r['resume_path']) ?></span></p>
        <p class="muted"><?= e($r['motivation']) ?></p>
        <form method="POST" style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;margin-top:12px;">
          <?= csrf_field() ?>
          <input type="hidden" name="application_id" value="<?= (int)$r['id'] ?>">
          <select name="status" class="form-control" style="max-width:200px;">
            <?php foreach (['Submitted','Under Review','Shortlisted','Selected','Rejected'] as $st): ?>
              <option value="<?= e($st) ?>" <?= $r['status'] === $st ? 'selected' : '' ?>><?= e($st) ?></option>
            <?php endforeach; ?>
          </select>
          <input type="text" name="admin_notes" class="form-control" style="flex:1;min-width:220px;" placeholder="Internal admin notes..." value="<?= e((string)$r['admin_notes']) ?>">
          <button type="submit" class="btn btn-primary">Save Review</button>
        </form>
      </div>
    <?php endforeach; ?>
  </div>
</div>
<?php render_footer(); ?>
