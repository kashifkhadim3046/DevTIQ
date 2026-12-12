<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';
require_once __DIR__ . '/../vendor/SimplePdf.php';

$applicant = require_applicant();
$aid = (int)$applicant['id'];
$settings = company_settings();

if (!empty($_GET['download_offer'])) {
    $stmt = db()->prepare('SELECT * FROM offer_letters WHERE offer_letter_id = ? AND applicant_id = ? LIMIT 1');
    $stmt->execute([trim((string)$_GET['download_offer']), $aid]);
    $offer = $stmt->fetch();
    if (!$offer) { http_response_code(403); exit('Unauthorized document access.'); }
    SimplePdf::outputOfferLetter($offer, $settings);
}

if (!empty($_GET['download_cert'])) {
    $stmt = db()->prepare('SELECT * FROM certificates WHERE certificate_id = ? AND applicant_id = ? LIMIT 1');
    $stmt->execute([trim((string)$_GET['download_cert']), $aid]);
    $cert = $stmt->fetch();
    if (!$cert) { http_response_code(403); exit('Unauthorized document access.'); }
    SimplePdf::outputCertificate($cert, $settings);
}

$offersStmt = db()->prepare('SELECT * FROM offer_letters WHERE applicant_id = ? ORDER BY created_at DESC');
$offersStmt->execute([$aid]);
$offers = $offersStmt->fetchAll();

$certsStmt = db()->prepare('SELECT * FROM certificates WHERE applicant_id = ? ORDER BY created_at DESC');
$certsStmt->execute([$aid]);
$certs = $certsStmt->fetchAll();

render_header('My Documents');
?>
<div class="container">
  <p class="eyebrow">Official Credentials</p>
  <h1>Offer Letters &amp; Completion Certificates</h1>

  <div class="grid-2" style="margin-top:20px;">
    <?php foreach ($offers as $o): ?>
      <div class="glass-card">
        <span class="badge badge-blue">Offer Letter · <?= e($o['status']) ?></span>
        <h3 class="mono" style="margin-top:8px;"><?= e($o['offer_letter_id']) ?></h3>
        <p><?= e($o['position']) ?> · <?= e($o['department']) ?></p>
        <div style="margin:12px 0;background:#fff;display:inline-block;padding:8px;border-radius:8px;"><?= SimpleQr::svg($o['verification_url'], 130) ?></div>
        <div><a href="?download_offer=<?= urlencode($o['offer_letter_id']) ?>" class="btn btn-primary">Download Offer PDF</a></div>
      </div>
    <?php endforeach; ?>
    <?php foreach ($certs as $c): ?>
      <div class="glass-card">
        <span class="badge badge-green">Completion Certificate · <?= e($c['status']) ?></span>
        <h3 class="mono" style="margin-top:8px;"><?= e($c['certificate_id']) ?></h3>
        <p><?= e($c['position']) ?> · Completed <?= e($c['completion_date']) ?></p>
        <div style="margin:12px 0;background:#fff;display:inline-block;padding:8px;border-radius:8px;"><?= SimpleQr::svg($c['verification_url'], 130) ?></div>
        <div><a href="?download_cert=<?= urlencode($c['certificate_id']) ?>" class="btn btn-primary">Download Certificate PDF</a></div>
      </div>
    <?php endforeach; ?>
    <?php if (empty($offers) && empty($certs)): ?>
      <div class="glass-card"><p class="muted">No offer letters or completion certificates have been issued yet.</p></div>
    <?php endif; ?>
  </div>
</div>
<?php render_footer(); ?>
