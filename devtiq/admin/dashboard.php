<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$admin = require_admin();
$stats = [
    'applicants' => (int)db()->query('SELECT COUNT(*) FROM applicants')->fetchColumn(),
    'applications' => (int)db()->query('SELECT COUNT(*) FROM internship_applications')->fetchColumn(),
    'selected' => (int)db()->query("SELECT COUNT(*) FROM internship_applications WHERE status = 'Selected'")->fetchColumn(),
    'pending' => (int)db()->query("SELECT COUNT(*) FROM internship_applications WHERE status IN ('Submitted','Under Review')")->fetchColumn(),
    'offers' => (int)db()->query('SELECT COUNT(*) FROM offer_letters')->fetchColumn(),
    'certs' => (int)db()->query('SELECT COUNT(*) FROM certificates')->fetchColumn(),
    'verified' => (int)db()->query("SELECT COUNT(*) FROM document_verification_logs WHERE result_status = 'VERIFIED'")->fetchColumn(),
    'programs' => (int)db()->query('SELECT COUNT(*) FROM internship_programs WHERE is_active = 1')->fetchColumn(),
];

render_header('Admin Dashboard');
?>
<div class="container">
  <div class="glass-card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
    <div>
      <p class="eyebrow">Founder Admin Console</p>
      <h1><?= e($admin['full_name']) ?></h1>
      <p class="muted"><?= e($admin['email']) ?></p>
    </div>
    <div style="display:flex;gap:8px;flex-wrap:wrap;">
      <a href="/admin/applicants.php" class="btn btn-primary">Applicants</a>
      <a href="/admin/internships.php" class="btn btn-outline">Programs</a>
      <a href="/admin/offer-letters.php" class="btn btn-outline">Offer Letters</a>
      <a href="/admin/certificates.php" class="btn btn-outline">Certificates</a>
      <a href="/admin/documents.php" class="btn btn-outline">Documents</a>
      <a href="/admin/settings.php" class="btn btn-outline">Settings</a>
      <a href="/logout.php" class="btn btn-danger">Logout</a>
    </div>
  </div>

  <div class="grid-4" style="margin-top:20px;">
    <div class="glass-card"><p class="muted">Registered Users</p><h2><?= $stats['applicants'] ?></h2></div>
    <div class="glass-card"><p class="muted">Total Applications</p><h2><?= $stats['applications'] ?></h2></div>
    <div class="glass-card"><p class="muted">Selected Applicants</p><h2><?= $stats['selected'] ?></h2></div>
    <div class="glass-card"><p class="muted">Pending Review</p><h2><?= $stats['pending'] ?></h2></div>
    <div class="glass-card"><p class="muted">Offer Letters Issued</p><h2><?= $stats['offers'] ?></h2></div>
    <div class="glass-card"><p class="muted">Certificates Issued</p><h2><?= $stats['certs'] ?></h2></div>
    <div class="glass-card"><p class="muted">Verified Checks</p><h2><?= $stats['verified'] ?></h2></div>
    <div class="glass-card"><p class="muted">Active Programs</p><h2><?= $stats['programs'] ?></h2></div>
  </div>
</div>
<?php render_footer(); ?>
