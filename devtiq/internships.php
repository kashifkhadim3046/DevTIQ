<?php
declare(strict_types=1);
require_once __DIR__ . '/includes/functions.php';
$programs = db()->query('SELECT * FROM internship_programs WHERE is_active = 1 ORDER BY created_at DESC')->fetchAll();
$applicant = current_applicant();
render_header('Global Internships', 'internships');
?>
<div class="container">
  <p class="eyebrow">DevTIQ Global Internships</p>
  <h1>Open Internship Programs</h1>
  <p class="muted">Apply online with your PDF resume. Selected interns receive QR-authenticated Offer Letters and Completion Certificates.</p>

  <div class="grid-2" style="margin-top:20px;">
    <?php foreach ($programs as $prog): ?>
      <article class="glass-card">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
          <span class="mono" style="color:var(--electric);font-size:12px;"><?= e($prog['code']) ?></span>
          <span class="badge badge-green">Open</span>
        </div>
        <h3 style="margin-top:8px;"><?= e($prog['title']) ?></h3>
        <p class="muted"><?= e($prog['description']) ?></p>
        <p><strong>Department:</strong> <?= e($prog['department']) ?></p>
        <p><strong>Duration:</strong> <?= e($prog['duration']) ?> (<?= e($prog['location_mode']) ?>)</p>
        <p><strong>Skills:</strong> <?= e($prog['skills_required']) ?></p>
        <p><strong>Deadline:</strong> <?= e($prog['application_deadline']) ?> | <strong>Dates:</strong> <?= e($prog['start_date']) ?> to <?= e($prog['end_date']) ?></p>
        <?php if ($applicant): ?>
          <a href="/applicant/applications.php?program_id=<?= (int)$prog['id'] ?>" class="btn btn-primary">Apply Now</a>
        <?php else: ?>
          <a href="/applicant/register.php" class="btn btn-primary">Register &amp; Apply</a>
        <?php endif; ?>
      </article>
    <?php endforeach; ?>
    <?php if (empty($programs)): ?>
      <div class="glass-card"><p class="muted">No active internship cohorts are open right now. Please check back soon.</p></div>
    <?php endif; ?>
  </div>
</div>
<?php render_footer(); ?>
