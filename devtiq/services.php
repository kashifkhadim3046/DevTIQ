<?php
declare(strict_types=1);
require_once __DIR__ . '/includes/functions.php';
render_header('Our Services', 'services');
?>
<div class="container">
  <p class="eyebrow">DevTIQ Technologies</p>
  <h1>Our Engineering Services</h1>
  <p class="muted">Develop Intelligence. Automate Tomorrow.</p>
  <div class="grid-2" style="margin-top:20px;">
    <div class="glass-card">
      <h3>AI & Intelligent Automation</h3>
      <p class="muted">Custom AI agents, LLM workflows, document intelligence, and process automation tailored for modern operations.</p>
    </div>
    <div class="glass-card">
      <h3>Full-Stack Software Systems</h3>
      <p class="muted">High-availability PHP, Kotlin, TypeScript, and SQL platforms architected for security and scale.</p>
    </div>
    <div class="glass-card">
      <h3>Cybersecurity & Trust Portals</h3>
      <p class="muted">Cryptographic document verification, hardened authentication flows, RBAC portals, and compliance-ready auditing.</p>
    </div>
    <div class="glass-card">
      <h3>3D & Interactive Web Experiences</h3>
      <p class="muted">WebGL/Three.js digital globes, GSAP motion choreography, and responsive glassmorphism corporate portals.</p>
    </div>
  </div>
  <div style="margin-top:24px;">
    <a href="/contact.php" class="btn btn-primary">Request a Consultation</a>
  </div>
</div>
<?php render_footer(); ?>
