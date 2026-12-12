<?php
declare(strict_types=1);
require_once __DIR__ . '/includes/functions.php';
render_header('Home', 'home');
?>
<div class="container">
  <section class="hero-grid">
    <div>
      <p class="eyebrow">DEVTIQ · DEVELOP INTELLIGENCE. AUTOMATE TOMORROW.</p>
      <h1 class="hero-title">Building Intelligent Solutions. Empowering Future Innovators.</h1>
      <p class="hero-sub">We develop intelligent technology solutions and connect future professionals with real-world global opportunities.</p>
      <div class="cta-row">
        <a href="/services.php" class="btn btn-primary">Explore Our Services</a>
        <a href="/internships.php" class="btn btn-outline">Join Global Internships</a>
      </div>
    </div>
    <div class="canvas-stage">
      <canvas id="three-globe-canvas" aria-label="Interactive 3D Digital Globe"></canvas>
    </div>
  </section>

  <section style="margin-top:42px;">
    <p class="eyebrow">Business Divisions</p>
    <div class="grid-2">
      <article class="glass-card">
        <h3>DevTIQ Technologies</h3>
        <p class="muted">Enterprise AI automation, full-stack software engineering, resilient cloud systems, and cryptographic verification architectures.</p>
        <a href="/services.php" class="btn btn-outline">View Services</a>
      </article>
      <article class="glass-card">
        <h3>DevTIQ Global Internships</h3>
        <p class="muted">Mentored global cohorts bridging university talent and real production engineering—complete with QR-verified offer letters and completion certificates.</p>
        <a href="/internships.php" class="btn btn-primary">Explore Programs</a>
      </article>
    </div>
  </section>

  <section style="margin-top:32px;">
    <div class="glass-card">
      <p class="eyebrow">Trust & Authenticity</p>
      <h2>Real-Time QR Document Verification</h2>
      <p class="muted">Verify any DevTIQ Offer Letter (<span class="mono">DTIQ-OFFER-YYYY-NNN</span>) or Completion Certificate (<span class="mono">DTIQ-CERT-YYYY-NNN</span>) directly against our live MySQL registry.</p>
      <a href="/verify.php" class="btn btn-primary">Open Document Verifier</a>
    </div>
  </section>
</div>
<?php render_footer(); ?>
