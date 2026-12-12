<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$applicant = require_applicant();
$aid = (int)$applicant['id'];
$programs = db()->query('SELECT * FROM internship_programs WHERE is_active = 1 ORDER BY created_at DESC')->fetchAll();
$selectedProgramId = (int)($_GET['program_id'] ?? $_POST['program_id'] ?? 0);

$err = null;
$msg = null;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $programId = (int)($_POST['program_id'] ?? 0);
    $skills = trim((string)($_POST['skills'] ?? ''));
    $motivation = trim((string)($_POST['motivation'] ?? ''));

    $dup = db()->prepare('SELECT id FROM internship_applications WHERE applicant_id = ? AND program_id = ?');
    $dup->execute([$aid, $programId]);
    if ($dup->fetch()) {
        $err = 'You have already applied to this internship program.';
    } elseif ($programId <= 0 || $skills === '' || strlen($motivation) < 20) {
        $err = 'Select a program, list your skills, and write a motivation statement (20+ chars).';
    } else {
        $upload = validate_and_store_pdf_resume($_FILES['resume'] ?? []);
        if (!$upload['ok']) {
            $err = $upload['error'];
        } else {
            $ins = db()->prepare('INSERT INTO internship_applications (applicant_id, program_id, full_name, email, phone, country, university, education_level, skills, motivation, resume_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)');
            $ins->execute([
                $aid, $programId, $applicant['full_name'], $applicant['email'], $applicant['mobile_number'],
                $applicant['country'], $applicant['university'], $applicant['education_level'],
                $skills, $motivation, $upload['filename']
            ]);
            add_applicant_notification($aid, 'Application Submitted', 'Your internship application has been received and queued for review.');
            send_devtiq_email($applicant['email'], $applicant['full_name'], 'DevTIQ Application Received', 'Your internship application has been submitted.');
            $msg = 'Your internship application has been submitted successfully!';
        }
    }
}
render_header('Apply for Internship');
?>
<div class="container" style="max-width:760px;">
  <div class="glass-card">
    <p class="eyebrow">Internship Application</p>
    <h1>Submit Application</h1>
    <?php if ($err): ?><div class="alert alert-error"><?= e($err) ?></div><?php endif; ?>
    <?php if ($msg): ?><div class="alert alert-success"><?= e($msg) ?> <a href="/applicant/dashboard.php" style="color:#fff;">Back to Dashboard</a></div><?php endif; ?>

    <form method="POST" enctype="multipart/form-data">
      <?= csrf_field() ?>
      <div class="form-group">
        <label>Selected Internship Program</label>
        <select name="program_id" class="form-control" required>
          <option value="">-- Choose Program --</option>
          <?php foreach ($programs as $p): ?>
            <option value="<?= (int)$p['id'] ?>" <?= $selectedProgramId === (int)$p['id'] ? 'selected' : '' ?>><?= e($p['title']) ?> (<?= e($p['department']) ?>)</option>
          <?php endforeach; ?>
        </select>
      </div>
      <div class="grid-2">
        <div class="form-group"><label>Full Name</label><input class="form-control" value="<?= e($applicant['full_name']) ?>" disabled></div>
        <div class="form-group"><label>Email</label><input class="form-control" value="<?= e($applicant['email']) ?>" disabled></div>
        <div class="form-group"><label>Phone</label><input class="form-control" value="<?= e($applicant['mobile_number']) ?>" disabled></div>
        <div class="form-group"><label>Country / University</label><input class="form-control" value="<?= e($applicant['country'] . ' · ' . $applicant['university']) ?>" disabled></div>
      </div>
      <div class="form-group"><label>Technical Skills</label><input type="text" name="skills" class="form-control" placeholder="PHP, MySQL, Three.js, Python..." required></div>
      <div class="form-group"><label>Motivation / Cover Letter</label><textarea name="motivation" rows="4" class="form-control" required></textarea></div>
      <div class="form-group"><label>Resume Upload (PDF Only, Max 5 MB)</label><input type="file" name="resume" accept="application/pdf" class="form-control" required></div>
      <button type="submit" class="btn btn-primary">Submit Application</button>
    </form>
  </div>
</div>
<?php render_footer(); ?>
