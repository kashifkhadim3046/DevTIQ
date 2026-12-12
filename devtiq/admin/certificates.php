<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';
require_once __DIR__ . '/../vendor/SimplePdf.php';

$admin = require_admin();
$settings = company_settings();
$msg = null;
$err = null;

if (!empty($_GET['pdf'])) {
    $stmt = db()->prepare('SELECT * FROM certificates WHERE certificate_id = ? LIMIT 1');
    $stmt->execute([trim((string)$_GET['pdf'])]);
    $cert = $stmt->fetch();
    if ($cert) SimplePdf::outputCertificate($cert, $settings);
    exit('Certificate not found.');
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $enrId = (int)($_POST['enrollment_id'] ?? 0);
    $stmt = db()->prepare('SELECT e.*, ap.email FROM internship_enrollments e JOIN applicants ap ON e.applicant_id = ap.id WHERE e.id = ?');
    $stmt->execute([$enrId]);
    $enr = $stmt->fetch();

    if (!$enr) {
        $err = 'Enrollment record not found.';
    } elseif ($enr['completion_status'] !== 'Completed') {
        $err = 'Certificates can only be issued to interns marked Completed.';
    } else {
        $dup = db()->prepare("SELECT id FROM certificates WHERE enrollment_id = ? AND status = 'Active' LIMIT 1");
        $dup->execute([$enrId]);
        if ($dup->fetch()) {
            $err = 'An active completion certificate already exists for this intern.';
        } else {
            $docId = next_document_id('certificates', 'certificate_id', $settings['certificate_prefix']);
            $verifyUrl = rtrim($settings['verification_url'], '/') . '?id=' . urlencode($docId);
            $compDate = $enr['completion_date'] ?: date('Y-m-d');
            $ins = db()->prepare('INSERT INTO certificates (certificate_id, applicant_id, enrollment_id, student_name, position, department, duration, start_date, completion_date, issue_date, authorized_signature, verification_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)');
            $ins->execute([
                $docId, $enr['applicant_id'], $enrId, $enr['student_name'], $enr['position'],
                $enr['department'], $enr['duration'], $enr['start_date'], $compDate,
                date('Y-m-d'), $settings['authorized_signature'], $verifyUrl
            ]);
            add_applicant_notification((int)$enr['applicant_id'], "Certificate Issued ({$docId})", "Your DevTIQ Completion Certificate is now ready.");
            send_devtiq_email($enr['email'], $enr['student_name'], "DevTIQ Completion Certificate ({$docId})", "Congratulations {$enr['student_name']},\n\nYour Completion Certificate {$docId} is ready. Verify: {$verifyUrl}");
            $msg = "Completion Certificate {$docId} issued with QR code.";
        }
    }
}

$completed = db()->query("SELECT * FROM internship_enrollments WHERE completion_status = 'Completed' ORDER BY created_at DESC")->fetchAll();
$certs = db()->query('SELECT * FROM certificates ORDER BY created_at DESC')->fetchAll();

render_header('Completion Certificate Management');
?>
<div class="container">
  <div class="glass-card" style="display:flex;justify-content:space-between;align-items:center;">
    <h1>Completion Certificate Management</h1>
    <a href="/admin/dashboard.php" class="btn btn-outline">Dashboard</a>
  </div>
  <?php if ($msg): ?><div class="alert alert-success" style="margin-top:14px;"><?= e($msg) ?></div><?php endif; ?>
  <?php if ($err): ?><div class="alert alert-error" style="margin-top:14px;"><?= e($err) ?></div><?php endif; ?>

  <div class="glass-card" style="margin-top:20px;">
    <h3>Issue Certificate (Completed Interns Only)</h3>
    <form method="POST" style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;">
      <?= csrf_field() ?>
      <select name="enrollment_id" class="form-control" style="flex:1;min-width:260px;" required>
        <option value="">-- Select Completed Intern --</option>
        <?php foreach ($completed as $cRow): ?>
          <option value="<?= (int)$cRow['id'] ?>"><?= e($cRow['student_name']) ?> · <?= e($cRow['position']) ?> (Completed <?= e((string)$cRow['completion_date']) ?>)</option>
        <?php endforeach; ?>
      </select>
      <button type="submit" class="btn btn-primary">Generate Certificate + QR</button>
    </form>
  </div>

  <div class="grid-2" style="margin-top:20px;">
    <?php foreach ($certs as $c): ?>
      <div class="glass-card">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong class="mono" style="color:var(--electric);"><?= e($c['certificate_id']) ?></strong>
          <span class="badge <?= $c['status'] === 'Active' ? 'badge-green' : 'badge-red' ?>"><?= e($c['status']) ?></span>
        </div>
        <h3 style="margin-top:6px;"><?= e($c['student_name']) ?></h3>
        <p class="muted"><?= e($c['position']) ?> · Completed <?= e($c['completion_date']) ?></p>
        <div style="margin:10px 0;background:#fff;display:inline-block;padding:8px;border-radius:8px;"><?= SimpleQr::svg($c['verification_url'], 120) ?></div>
        <div><a href="?pdf=<?= urlencode($c['certificate_id']) ?>" class="btn btn-primary">Download Certificate PDF</a></div>
      </div>
    <?php endforeach; ?>
  </div>
</div>
<?php render_footer(); ?>
