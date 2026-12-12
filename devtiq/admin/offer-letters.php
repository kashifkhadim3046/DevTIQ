<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';
require_once __DIR__ . '/../vendor/SimplePdf.php';

$admin = require_admin();
$settings = company_settings();
$msg = null;
$err = null;

if (!empty($_GET['pdf'])) {
    $stmt = db()->prepare('SELECT * FROM offer_letters WHERE offer_letter_id = ? LIMIT 1');
    $stmt->execute([trim((string)$_GET['pdf'])]);
    $offer = $stmt->fetch();
    if ($offer) SimplePdf::outputOfferLetter($offer, $settings);
    exit('Offer letter not found.');
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $enrId = (int)($_POST['enrollment_id'] ?? 0);
    $stmt = db()->prepare('SELECT e.*, ap.email FROM internship_enrollments e JOIN applicants ap ON e.applicant_id = ap.id WHERE e.id = ?');
    $stmt->execute([$enrId]);
    $enr = $stmt->fetch();

    if (!$enr) {
        $err = 'Selected enrollment record not found.';
    } else {
        $dup = db()->prepare("SELECT id FROM offer_letters WHERE enrollment_id = ? AND status = 'Active' LIMIT 1");
        $dup->execute([$enrId]);
        if ($dup->fetch()) {
            $err = 'An active offer letter already exists for this intern. Use Document Management to reissue.';
        } else {
            $docId = next_document_id('offer_letters', 'offer_letter_id', $settings['offer_prefix']);
            $verifyUrl = rtrim($settings['verification_url'], '/') . '?id=' . urlencode($docId);
            $ins = db()->prepare('INSERT INTO offer_letters (offer_letter_id, applicant_id, enrollment_id, internship_code, student_name, position, department, duration, start_date, end_date, issue_date, authorized_signature, verification_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)');
            $ins->execute([
                $docId, $enr['applicant_id'], $enrId, $enr['internship_code'], $enr['student_name'],
                $enr['position'], $enr['department'], $enr['duration'], $enr['start_date'], $enr['end_date'],
                date('Y-m-d'), $settings['authorized_signature'], $verifyUrl
            ]);
            add_applicant_notification((int)$enr['applicant_id'], "Offer Letter Issued ({$docId})", "Your DevTIQ offer letter is ready in your Applicant Portal.");
            send_devtiq_email($enr['email'], $enr['student_name'], "DevTIQ Offer Letter ({$docId})", "Congratulations {$enr['student_name']},\n\nYour offer letter {$docId} has been issued. Verify: {$verifyUrl}");
            $msg = "Offer letter {$docId} generated with QR code.";
        }
    }
}

$enrollments = db()->query('SELECT * FROM internship_enrollments ORDER BY created_at DESC')->fetchAll();
$offers = db()->query('SELECT * FROM offer_letters ORDER BY created_at DESC')->fetchAll();

render_header('Offer Letter Management');
?>
<div class="container">
  <div class="glass-card" style="display:flex;justify-content:space-between;align-items:center;">
    <h1>Offer Letter Management</h1>
    <a href="/admin/dashboard.php" class="btn btn-outline">Dashboard</a>
  </div>
  <?php if ($msg): ?><div class="alert alert-success" style="margin-top:14px;"><?= e($msg) ?></div><?php endif; ?>
  <?php if ($err): ?><div class="alert alert-error" style="margin-top:14px;"><?= e($err) ?></div><?php endif; ?>

  <div class="glass-card" style="margin-top:20px;">
    <h3>Generate Offer Letter</h3>
    <form method="POST" style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;">
      <?= csrf_field() ?>
      <select name="enrollment_id" class="form-control" style="flex:1;min-width:260px;" required>
        <option value="">-- Select Selected / Enrolled Intern --</option>
        <?php foreach ($enrollments as $eRow): ?>
          <option value="<?= (int)$eRow['id'] ?>"><?= e($eRow['student_name']) ?> · <?= e($eRow['position']) ?> (<?= e($eRow['internship_code']) ?>)</option>
        <?php endforeach; ?>
      </select>
      <button type="submit" class="btn btn-primary">Generate Offer Letter + QR</button>
    </form>
  </div>

  <div class="grid-2" style="margin-top:20px;">
    <?php foreach ($offers as $o): ?>
      <div class="glass-card">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong class="mono" style="color:var(--electric);"><?= e($o['offer_letter_id']) ?></strong>
          <span class="badge <?= $o['status'] === 'Active' ? 'badge-green' : 'badge-red' ?>"><?= e($o['status']) ?></span>
        </div>
        <h3 style="margin-top:6px;"><?= e($o['student_name']) ?></h3>
        <p class="muted"><?= e($o['position']) ?> · <?= e($o['department']) ?></p>
        <div style="margin:10px 0;background:#fff;display:inline-block;padding:8px;border-radius:8px;"><?= SimpleQr::svg($o['verification_url'], 120) ?></div>
        <div><a href="?pdf=<?= urlencode($o['offer_letter_id']) ?>" class="btn btn-primary">Download Offer PDF</a></div>
      </div>
    <?php endforeach; ?>
  </div>
</div>
<?php render_footer(); ?>
