<?php
declare(strict_types=1);
require_once __DIR__ . '/../includes/functions.php';

$admin = require_admin();
$msg = null;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf();
    $action = $_POST['action'] ?? '';
    if ($action === 'save_program') {
        $id = (int)($_POST['program_id'] ?? 0);
        $code = strtoupper(trim((string)($_POST['code'] ?? '')));
        $title = trim((string)($_POST['title'] ?? ''));
        $dept = trim((string)($_POST['department'] ?? ''));
        $duration = trim((string)($_POST['duration'] ?? ''));
        $mode = trim((string)($_POST['location_mode'] ?? 'Remote / Global'));
        $desc = trim((string)($_POST['description'] ?? ''));
        $skills = trim((string)($_POST['skills_required'] ?? ''));
        $deadline = trim((string)($_POST['application_deadline'] ?? ''));
        $start = trim((string)($_POST['start_date'] ?? ''));
        $end = trim((string)($_POST['end_date'] ?? ''));
        $active = !empty($_POST['is_active']) ? 1 : 0;

        if ($id > 0) {
            db()->prepare('UPDATE internship_programs SET code=?, title=?, department=?, duration=?, location_mode=?, description=?, skills_required=?, application_deadline=?, start_date=?, end_date=?, is_active=? WHERE id=?')
                ->execute([$code, $title, $dept, $duration, $mode, $desc, $skills, $deadline, $start, $end, $active, $id]);
            $msg = 'Program updated.';
        } else {
            db()->prepare('INSERT INTO internship_programs (code, title, department, duration, location_mode, description, skills_required, application_deadline, start_date, end_date, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
                ->execute([$code, $title, $dept, $duration, $mode, $desc, $skills, $deadline, $start, $end, $active]);
            $msg = 'Program created.';
        }
    } elseif ($action === 'complete_enrollment') {
        $enrId = (int)($_POST['enrollment_id'] ?? 0);
        $cDate = trim((string)($_POST['completion_date'] ?? date('Y-m-d')));
        $stmt = db()->prepare("UPDATE internship_enrollments SET completion_status = 'Completed', completion_date = ? WHERE id = ?");
        $stmt->execute([$cDate, $enrId]);
        $enr = db()->prepare('SELECT applicant_id, internship_code FROM internship_enrollments WHERE id = ?');
        $enr->execute([$enrId]);
        if ($row = $enr->fetch()) {
            add_applicant_notification((int)$row['applicant_id'], 'Internship Completed', "Your internship ({$row['internship_code']}) is marked Completed.");
        }
        $msg = 'Enrollment marked Completed. You may now issue a Completion Certificate.';
    }
}

$programs = db()->query('SELECT * FROM internship_programs ORDER BY created_at DESC')->fetchAll();
$enrollments = db()->query('SELECT * FROM internship_enrollments ORDER BY created_at DESC')->fetchAll();

render_header('Internship Management');
?>
<div class="container">
  <div class="glass-card" style="display:flex;justify-content:space-between;align-items:center;">
    <h1>Internship Programs &amp; Enrolled Interns</h1>
    <a href="/admin/dashboard.php" class="btn btn-outline">Dashboard</a>
  </div>
  <?php if ($msg): ?><div class="alert alert-success" style="margin-top:14px;"><?= e($msg) ?></div><?php endif; ?>

  <div class="glass-card" style="margin-top:20px;">
    <h3>Create Internship Program</h3>
    <form method="POST">
      <?= csrf_field() ?>
      <input type="hidden" name="action" value="save_program">
      <div class="grid-2">
        <div class="form-group"><label>Program Code</label><input name="code" class="form-control" placeholder="DTIQ-PROG-CLOUD" required></div>
        <div class="form-group"><label>Position Title</label><input name="title" class="form-control" required></div>
        <div class="form-group"><label>Department</label><input name="department" class="form-control" required></div>
        <div class="form-group"><label>Duration</label><input name="duration" class="form-control" value="12 Weeks" required></div>
        <div class="form-group"><label>Application Deadline</label><input type="date" name="application_deadline" class="form-control" required></div>
        <div class="form-group"><label>Start Date</label><input type="date" name="start_date" class="form-control" required></div>
        <div class="form-group"><label>End Date</label><input type="date" name="end_date" class="form-control" required></div>
        <div class="form-group"><label>Skills Required</label><input name="skills_required" class="form-control" required></div>
      </div>
      <div class="form-group"><label>Description</label><textarea name="description" rows="2" class="form-control" required></textarea></div>
      <label><input type="checkbox" name="is_active" value="1" checked> Active Program</label><br><br>
      <button type="submit" class="btn btn-primary">Create Program</button>
    </form>
  </div>

  <div class="glass-card" style="margin-top:20px;">
    <h3>All Programs</h3>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Code</th><th>Title</th><th>Department</th><th>Deadline</th><th>Dates</th><th>Status</th></tr></thead>
        <tbody>
          <?php foreach ($programs as $p): ?>
            <tr>
              <td class="mono"><?= e($p['code']) ?></td>
              <td><?= e($p['title']) ?></td>
              <td><?= e($p['department']) ?></td>
              <td><?= e($p['application_deadline']) ?></td>
              <td><?= e($p['start_date']) ?> &rarr; <?= e($p['end_date']) ?></td>
              <td><?= $p['is_active'] ? '<span class="badge badge-green">Active</span>' : '<span class="badge badge-red">Inactive</span>' ?></td>
            </tr>
          <?php endforeach; ?>
        </tbody>
      </table>
    </div>
  </div>

  <div class="glass-card" style="margin-top:20px;">
    <h3>Enrolled Interns</h3>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Internship ID</th><th>Student</th><th>Position</th><th>Status</th><th>Action</th></tr></thead>
        <tbody>
          <?php foreach ($enrollments as $enr): ?>
            <tr>
              <td class="mono"><?= e($enr['internship_code']) ?></td>
              <td><?= e($enr['student_name']) ?></td>
              <td><?= e($enr['position']) ?></td>
              <td><span class="badge badge-blue"><?= e($enr['completion_status']) ?></span></td>
              <td>
                <?php if ($enr['completion_status'] !== 'Completed'): ?>
                  <form method="POST" style="display:flex;gap:6px;align-items:center;">
                    <?= csrf_field() ?>
                    <input type="hidden" name="action" value="complete_enrollment">
                    <input type="hidden" name="enrollment_id" value="<?= (int)$enr['id'] ?>">
                    <input type="date" name="completion_date" value="<?= date('Y-m-d') ?>" class="form-control" style="max-width:150px;">
                    <button type="submit" class="btn btn-primary">Mark Completed</button>
                  </form>
                <?php else: ?>
                  <span class="muted">Completed <?= e((string)$enr['completion_date']) ?></span>
                <?php endif; ?>
              </td>
            </tr>
          <?php endforeach; ?>
        </tbody>
      </table>
    </div>
  </div>
</div>
<?php render_footer(); ?>
