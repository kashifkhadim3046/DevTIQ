<?php
declare(strict_types=1);
require_once __DIR__ . '/includes/functions.php';

$docId = strtoupper(trim((string)($_GET['id'] ?? $_POST['id'] ?? '')));
$result = null;
$rateError = null;

if ($docId !== '') {
    $rl = check_rate_limit('public_verify', 30, 60);
    if (!$rl['allowed']) {
        $rateError = $rl['message'];
    } else {
        record_rate_failure('public_verify', 30, 60);
        $ipHash = client_ip_hash();

        $offerStmt = db()->prepare('SELECT offer_letter_id, student_name, position, department, issue_date, duration, status, revoked_reason FROM offer_letters WHERE UPPER(offer_letter_id) = ? LIMIT 1');
        $offerStmt->execute([$docId]);
        $offer = $offerStmt->fetch();

        if ($offer) {
            $isRevoked = ($offer['status'] === 'Revoked');
            $result = [
                'state' => $isRevoked ? 'REVOKED' : 'VERIFIED',
                'type' => 'Offer Letter',
                'id' => $offer['offer_letter_id'],
                'student_name' => $offer['student_name'],
                'position' => $offer['position'],
                'department' => $offer['department'],
                'issue_date' => $offer['issue_date'],
                'duration' => $offer['duration'],
                'revoked_reason' => $offer['revoked_reason'],
            ];
            db()->prepare('INSERT INTO document_verification_logs (document_id, document_type, result_status, ip_hash) VALUES (?, ?, ?, ?)')
                ->execute([$offer['offer_letter_id'], 'Offer Letter', $isRevoked ? 'REVOKED' : 'VERIFIED', $ipHash]);
        } else {
            $certStmt = db()->prepare('SELECT certificate_id, student_name, position, department, issue_date, duration, status, revoked_reason FROM certificates WHERE UPPER(certificate_id) = ? LIMIT 1');
            $certStmt->execute([$docId]);
            $cert = $certStmt->fetch();
            if ($cert) {
                $isRevoked = ($cert['status'] === 'Revoked');
                $result = [
                    'state' => $isRevoked ? 'REVOKED' : 'VERIFIED',
                    'type' => 'Internship Completion Certificate',
                    'id' => $cert['certificate_id'],
                    'student_name' => $cert['student_name'],
                    'position' => $cert['position'],
                    'department' => $cert['department'],
                    'issue_date' => $cert['issue_date'],
                    'duration' => $cert['duration'],
                    'revoked_reason' => $cert['revoked_reason'],
                ];
                db()->prepare('INSERT INTO document_verification_logs (document_id, document_type, result_status, ip_hash) VALUES (?, ?, ?, ?)')
                    ->execute([$cert['certificate_id'], 'Completion Certificate', $isRevoked ? 'REVOKED' : 'VERIFIED', $ipHash]);
            } else {
                $result = ['state' => 'NOT_FOUND', 'id' => $docId];
                db()->prepare('INSERT INTO document_verification_logs (document_id, document_type, result_status, ip_hash) VALUES (?, ?, ?, ?)')
                    ->execute([$docId, 'Unknown', 'NOT_FOUND', $ipHash]);
            }
        }
    }
}

render_header('Document Verification', 'verify');
?>
<div class="container" style="max-width:760px;">
  <div class="glass-card">
    <p class="eyebrow">DEVTIQ · DOCUMENT VERIFICATION</p>
    <h1>Public QR &amp; Document Verification</h1>
    <p class="muted">Enter a DevTIQ Offer Letter ID (e.g. <span class="mono">DTIQ-OFFER-2026-001</span>) or Certificate ID (e.g. <span class="mono">DTIQ-CERT-2026-001</span>).</p>
    <form method="GET" action="/verify.php" style="display:flex;gap:10px;flex-wrap:wrap;margin-top:16px;">
      <input type="text" name="id" class="form-control" style="flex:1;min-width:220px;" placeholder="DTIQ-CERT-2026-001" value="<?= e($docId) ?>" required>
      <button type="submit" class="btn btn-primary">Verify Authenticity</button>
    </form>
  </div>

  <?php if ($rateError): ?>
    <div class="alert alert-error" style="margin-top:18px;"><?= e($rateError) ?></div>
  <?php elseif ($result): ?>
    <?php if ($result['state'] === 'VERIFIED'): ?>
      <section class="glass-card" style="margin-top:20px;border-color:var(--green);">
        <p class="eyebrow" style="color:var(--green);">DEVTIQ · DOCUMENT VERIFICATION · GREEN VERIFIED STATUS</p>
        <h2 style="color:var(--green);">&#10004; VERIFIED BY DEVTIQ</h2>
        <p>This document is authentic and has been officially issued by DevTIQ.</p>
        <div class="table-wrap" style="margin-top:14px;">
          <table>
            <tr><th>Document Type</th><td><?= e($result['type']) ?></td></tr>
            <tr><th>Document ID</th><td class="mono"><?= e($result['id']) ?></td></tr>
            <tr><th>Student Name</th><td><?= e($result['student_name']) ?></td></tr>
            <tr><th>Internship Position</th><td><?= e($result['position']) ?></td></tr>
            <tr><th>Department</th><td><?= e($result['department']) ?></td></tr>
            <tr><th>Issue Date</th><td><?= e($result['issue_date']) ?></td></tr>
            <tr><th>Internship Duration</th><td><?= e($result['duration']) ?></td></tr>
            <tr><th>Verification Status</th><td><span class="badge badge-green">VERIFIED BY DEVTIQ</span></td></tr>
          </table>
        </div>
      </section>
    <?php elseif ($result['state'] === 'REVOKED'): ?>
      <section class="glass-card" style="margin-top:20px;border-color:var(--red);">
        <h2 style="color:var(--red);">&#9888; DOCUMENT REVOKED</h2>
        <p>This document is no longer valid according to DevTIQ records.</p>
        <p class="mono muted">Document ID: <?= e($result['id']) ?></p>
      </section>
    <?php else: ?>
      <section class="glass-card" style="margin-top:20px;border-color:var(--amber);">
        <h2 style="color:var(--amber);">DOCUMENT NOT FOUND</h2>
        <p>This document could not be verified in the official DevTIQ database.</p>
        <p class="mono muted">Queried ID: <?= e($result['id']) ?></p>
      </section>
    <?php endif; ?>
  <?php endif; ?>
</div>
<?php render_footer(); ?>
