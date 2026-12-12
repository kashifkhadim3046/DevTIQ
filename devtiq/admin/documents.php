<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';
require_once __DIR__ . '/../vendor/SimpleQr.php';

$admin = require_admin();
$settings = company_settings();
$msg = null;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $action = $_POST['action'] ?? '';
    $type = $_POST['doc_type'] ?? '';
    $docId = trim((string)($_POST['doc_id'] ?? ''));

    if ($action === 'revoke' && $docId !== '') {
        $reason = trim((string)($_POST['reason'] ?? 'Revoked by DevTIQ Administration'));
        if ($type === 'offer') {
            db()->prepare("UPDATE offer_letters SET status = 'Revoked', revoked_reason = ? WHERE offer_letter_id = ?")->execute([$reason, $docId]);
        } elseif ($type === 'cert') {
            db()->prepare("UPDATE certificates SET status = 'Revoked', revoked_reason = ? WHERE certificate_id = ?")->execute([$reason, $docId]);
        }
        $msg = "Document {$docId} revoked.";
    } elseif ($action === 'reissue' && $docId !== '') {
        if ($type === 'offer') {
            $oldStmt = db()->prepare('SELECT * FROM offer_letters WHERE offer_letter_id = ? LIMIT 1');
            $oldStmt->execute([$docId]);
            $old = $oldStmt->fetch();
            if ($old) {
                db()->prepare("UPDATE offer_letters SET status = 'Revoked', revoked_reason = 'Superseded by reissued offer letter' WHERE offer_letter_id = ?")->execute([$docId]);
                $newId = next_document_id('offer_letters', 'offer_letter_id', $settings['offer_prefix']);
                $verifyUrl = rtrim($settings['verification_url'], '/') . '?id=' . urlencode($newId);
                db()->prepare('INSERT INTO offer_letters (offer_letter_id, applicant_id, enrollment_id, internship_code, student_name, position, department, duration, start_date, end_date, issue_date, authorized_signature, verification_url, reissued_from_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
                    ->execute([$newId, $old['applicant_id'], $old['enrollment_id'], $old['internship_code'], $old['student_name'], $old['position'], $old['department'], $old['duration'], $old['start_date'], $old['end_date'], date('Y-m-d'), $settings['authorized_signature'], $verifyUrl, $docId]);
                $msg = "Offer letter {$docId} revoked and reissued as {$newId}.";
            }
        } elseif ($type === 'cert') {
            $oldStmt = db()->prepare('SELECT * FROM certificates WHERE certificate_id = ? LIMIT 1');
            $oldStmt->execute([$docId]);
            $old = $oldStmt->fetch();
            if ($old) {
                db()->prepare("UPDATE certificates SET status = 'Revoked', revoked_reason = 'Superseded by reissued certificate' WHERE certificate_id = ?")->execute([$docId]);
                $newId = next_document_id('certificates', 'certificate_id', $settings['certificate_prefix']);
                $verifyUrl = rtrim($settings['verification_url'], '/') . '?id=' . urlencode($newId);
                db()->prepare('INSERT INTO certificates (certificate_id, applicant_id, enrollment_id, student_name, position, department, duration, start_date, completion_date, issue_date, authorized_signature, verification_url, reissued_from_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
                    ->execute([$newId, $old['applicant_id'], $old['enrollment_id'], $old['student_name'], $old['position'], $old['department'], $old['duration'], $old['start_date'], $old['completion_date'], date('Y-m-d'), $settings['authorized_signature'], $verifyUrl, $docId]);
                $msg = "Certificate {$docId} revoked and reissued as {$newId}.";
            }
        }
    }
}

$q = trim((string)($_GET['q'] ?? ''));
if ($q !== '') {
    $like = '%' . $q . '%';
    $oStmt = db()->prepare('SELECT * FROM offer_letters WHERE offer_letter_id LIKE ? OR student_name LIKE ? ORDER BY created_at DESC');
    $oStmt->execute([$like, $like]);
    $offers = $oStmt->fetchAll();

    $cStmt = db()->prepare('SELECT * FROM certificates WHERE certificate_id LIKE ? OR student_name LIKE ? ORDER BY created_at DESC');
    $cStmt->execute([$like, $like]);
    $certs = $cStmt->fetchAll();
} else {
    $offers = db()->query('SELECT * FROM offer_letters ORDER BY created_at DESC')->fetchAll();
    $certs = db()->query('SELECT * FROM certificates ORDER BY created_at DESC')->fetchAll();
}
$logs = db()->query('SELECT * FROM document_verification_logs ORDER BY verified_at DESC LIMIT 50')->fetchAll();

render_header('Document Management');
?>
<div class="container">
  <div class="glass-card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
    <h1>Document Management &amp; Audit Logs</h1>
    <a href="/admin/dashboard.php" class="btn btn-outline">Dashboard</a>
  </div>
  <?php if ($msg): ?><div class="alert alert-success" style="margin-top:14px;"><?= e($msg) ?></div><?php endif; ?>

  <form method="GET" class="glass-card" style="display:flex;gap:10px;margin-top:18px;">
    <input type="text" name="q" class="form-control" placeholder="Search by Document ID or Student Name..." value="<?= e($q) ?>">
    <button type="submit" class="btn btn-primary">Search</button>
  </form>

  <div class="glass-card" style="margin-top:20px;">
    <h3>Offer Letters &amp; Certificates Registry</h3>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Document ID</th><th>Type</th><th>Student</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          <?php foreach ($offers as $o): ?>
            <tr>
              <td class="mono"><?= e($o['offer_letter_id']) ?></td>
              <td>Offer Letter</td>
              <td><?= e($o['student_name']) ?></td>
              <td><span class="badge <?= $o['status'] === 'Active' ? 'badge-green' : 'badge-red' ?>"><?= e($o['status']) ?></span></td>
              <td style="display:flex;gap:6px;flex-wrap:wrap;">
                <a href="/admin/offer-letters.php?pdf=<?= urlencode($o['offer_letter_id']) ?>" class="btn btn-outline">PDF</a>
                <form method="POST" style="display:inline;">
                  <?= csrf_field() ?>
                  <input type="hidden" name="doc_type" value="offer">
                  <input type="hidden" name="doc_id" value="<?= e($o['offer_letter_id']) ?>">
                  <?php if ($o['status'] === 'Active'): ?>
                    <button type="submit" name="action" value="revoke" class="btn btn-danger">Revoke</button>
                  <?php endif; ?>
                  <button type="submit" name="action" value="reissue" class="btn btn-primary">Reissue</button>
                </form>
              </td>
            </tr>
          <?php endforeach; ?>
          <?php foreach ($certs as $c): ?>
            <tr>
              <td class="mono"><?= e($c['certificate_id']) ?></td>
              <td>Certificate</td>
              <td><?= e($c['student_name']) ?></td>
              <td><span class="badge <?= $c['status'] === 'Active' ? 'badge-green' : 'badge-red' ?>"><?= e($c['status']) ?></span></td>
              <td style="display:flex;gap:6px;flex-wrap:wrap;">
                <a href="/admin/certificates.php?pdf=<?= urlencode($c['certificate_id']) ?>" class="btn btn-outline">PDF</a>
                <form method="POST" style="display:inline;">
                  <?= csrf_field() ?>
                  <input type="hidden" name="doc_type" value="cert">
                  <input type="hidden" name="doc_id" value="<?= e($c['certificate_id']) ?>">
                  <?php if ($c['status'] === 'Active'): ?>
                    <button type="submit" name="action" value="revoke" class="btn btn-danger">Revoke</button>
                  <?php endif; ?>
                  <button type="submit" name="action" value="reissue" class="btn btn-primary">Reissue</button>
                </form>
              </td>
            </tr>
          <?php endforeach; ?>
        </tbody>
      </table>
    </div>
  </div>

  <div class="glass-card" style="margin-top:20px;">
    <h3>Recent Public Verification Logs</h3>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Document ID</th><th>Type</th><th>Result</th><th>Timestamp</th></tr></thead>
        <tbody>
          <?php foreach ($logs as $l): ?>
            <tr>
              <td class="mono"><?= e($l['document_id']) ?></td>
              <td><?= e($l['document_type']) ?></td>
              <td><?= e($l['result_status']) ?></td>
              <td><?= e($l['verified_at']) ?></td>
            </tr>
          <?php endforeach; ?>
        </tbody>
      </table>
    </div>
  </div>
</div>
<?php render_footer(); ?>
