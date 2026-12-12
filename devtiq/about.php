<?php
declare(strict_types=1);
require_once __DIR__ . '/includes/functions.php';
render_header('About DevTIQ', 'about');
?>
<div class="container">
  <p class="eyebrow">About DevTIQ</p>
  <h1>Engineering Intelligence & Global Opportunity</h1>
  <div class="grid-2" style="margin-top:20px;">
    <div class="glass-card">
      <h3>Our Mission</h3>
      <p>Empower businesses with intelligent technology and create opportunities for future technology professionals.</p>
    </div>
    <div class="glass-card">
      <h3>Our Vision</h3>
      <p>Become a globally recognized technology company known for innovation and software excellence.</p>
    </div>
  </div>
  <div class="glass-card" style="margin-top:20px;">
    <h3>Two Integrated Divisions</h3>
    <p class="muted">DevTIQ Technologies delivers intelligent enterprise software and automation, while DevTIQ Global Internships mentors emerging engineers across continents with verified, production-grade project credentials.</p>
    <a href="/internships.php" class="btn btn-primary">Join Global Internships</a>
  </div>
</div>
<?php render_footer(); ?>
