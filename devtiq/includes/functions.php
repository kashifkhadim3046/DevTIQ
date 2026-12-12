<?php
declare(strict_types=1);

require_once __DIR__ . '/auth.php';

function company_settings(): array
{
    $stmt = db()->query('SELECT * FROM company_settings WHERE id = 1');
    return $stmt->fetch() ?: [
        'company_name' => 'DevTIQ',
        'tagline' => 'Develop Intelligence. Automate Tomorrow.',
        'company_email' => 'contact@devtiq.com',
        'founder_name' => 'Founder, DevTIQ',
        'authorized_signature' => 'Founder & CEO, DevTIQ',
        'verification_url' => APP_BASE_URL . '/verify.php',
        'offer_prefix' => 'DTIQ-OFFER',
        'certificate_prefix' => 'DTIQ-CERT',
        'smtp_host' => '',
        'smtp_port' => 587,
        'smtp_user' => '',
        'smtp_pass' => '',
        'smtp_from_name' => 'DevTIQ Global Internships',
    ];
}

function next_document_id(string $table, string $column, string $prefix): string
{
    $year = date('Y');
    $count = (int)db()->query("SELECT COUNT(*) FROM `{$table}`")->fetchColumn();
    $seq = $count + 1;
    do {
        $candidate = sprintf('%s-%s-%03d', $prefix, $year, $seq);
        $stmt = db()->prepare("SELECT COUNT(*) FROM `{$table}` WHERE `{$column}` = ?");
        $stmt->execute([$candidate]);
        $exists = (int)$stmt->fetchColumn() > 0;
        $seq++;
    } while ($exists);
    return $candidate;
}

function add_applicant_notification(int $applicantId, string $title, string $message): void
{
    $stmt = db()->prepare('INSERT INTO notifications (applicant_id, title, message) VALUES (?, ?, ?)');
    $stmt->execute([$applicantId, $title, $message]);
}

function send_devtiq_email(string $toEmail, string $toName, string $subject, string $bodyText): array
{
    $s = company_settings();
    if (empty($s['smtp_host']) || empty($s['smtp_user']) || empty($s['smtp_pass'])) {
        return ['sent' => false, 'reason' => 'SMTP is not configured in Admin Settings.'];
    }
    $host = (string)$s['smtp_host'];
    $port = (int)($s['smtp_port'] ?: 587);
    $user = (string)$s['smtp_user'];
    $pass = (string)$s['smtp_pass'];
    $fromName = (string)($s['smtp_from_name'] ?: 'DevTIQ');

    $transport = ($port === 465) ? "ssl://{$host}:{$port}" : "tcp://{$host}:{$port}";
    $fp = @stream_socket_client($transport, $errno, $errstr, 8);
    if (!$fp) {
        return ['sent' => false, 'reason' => "SMTP connection failed: {$errstr}"];
    }

    $read = static function () use ($fp): string {
        $out = '';
        while (($line = fgets($fp, 515)) !== false) {
            $out .= $line;
            if (strlen($line) < 4 || $line[3] === ' ') break;
        }
        return $out;
    };
    $cmd = static function (string $line) use ($fp, $read): string {
        fwrite($fp, $line . "\r\n");
        return $read();
    };

    $read();
    $cmd('EHLO ' . ($_SERVER['SERVER_NAME'] ?? 'localhost'));
    if ($port === 587) {
        $cmd('STARTTLS');
        @stream_socket_enable_crypto($fp, true, STREAM_CRYPTO_METHOD_TLS_CLIENT);
        $cmd('EHLO ' . ($_SERVER['SERVER_NAME'] ?? 'localhost'));
    }
    $cmd('AUTH LOGIN');
    $cmd(base64_encode($user));
    $authResp = $cmd(base64_encode($pass));
    if (!str_starts_with($authResp, '235')) {
        fclose($fp);
        return ['sent' => false, 'reason' => 'SMTP authentication rejected.'];
    }
    $cmd('MAIL FROM:<' . $user . '>');
    $cmd('RCPT TO:<' . $toEmail . '>');
    $cmd('DATA');
    $headers = "From: {$fromName} <{$user}>\r\n"
        . "To: {$toName} <{$toEmail}>\r\n"
        . "Subject: {$subject}\r\n"
        . "MIME-Version: 1.0\r\n"
        . "Content-Type: text/plain; charset=UTF-8\r\n\r\n";
    fwrite($fp, $headers . $bodyText . "\r\n.\r\n");
    $dataResp = $read();
    $cmd('QUIT');
    fclose($fp);

    if (!str_starts_with($dataResp, '250')) {
        return ['sent' => false, 'reason' => 'SMTP server rejected message payload.'];
    }
    return ['sent' => true, 'reason' => 'Delivered via SMTP'];
}

function render_header(string $title, string $activeNav = ''): void
{
    $s = company_settings();
    $applicant = current_applicant();
    $admin = current_admin();
    ?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><?= e($title) ?> · <?= e($s['company_name']) ?></title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;600&family=Plus+Jakarta+Sans:wght@400;500;600;700&family=Space+Grotesk:wght@600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="/assets/css/style.css">
</head>
<body>
<div class="bg-grid" aria-hidden="true"></div>
<header class="site-header">
  <div class="container nav-wrap">
    <a class="brand" href="/index.php">
      <span class="brand-mark">DT</span>
      <span>
        <strong><?= e($s['company_name']) ?></strong>
        <small><?= e($s['tagline']) ?></small>
      </span>
    </a>
    <button class="nav-toggle" id="navToggle" aria-label="Toggle Menu">&#9776;</button>
    <nav class="nav-links" id="navLinks">
      <a href="/index.php" class="<?= $activeNav === 'home' ? 'active' : '' ?>">Home</a>
      <a href="/about.php" class="<?= $activeNav === 'about' ? 'active' : '' ?>">About</a>
      <a href="/services.php" class="<?= $activeNav === 'services' ? 'active' : '' ?>">Services</a>
      <a href="/internships.php" class="<?= $activeNav === 'internships' ? 'active' : '' ?>">Internships</a>
      <a href="/verify.php" class="<?= $activeNav === 'verify' ? 'active' : '' ?>">Verify</a>
      <a href="/contact.php" class="<?= $activeNav === 'contact' ? 'active' : '' ?>">Contact</a>
      <?php if ($applicant): ?>
        <a href="/applicant/dashboard.php" class="pill-btn">Applicant Portal</a>
      <?php else: ?>
        <a href="/applicant/login.php" class="pill-btn">Applicant Portal</a>
      <?php endif; ?>
      <?php if ($admin): ?>
        <a href="/admin/dashboard.php" class="pill-btn outline">Admin</a>
      <?php else: ?>
        <a href="/admin/login.php" class="pill-btn outline">Admin</a>
      <?php endif; ?>
    </nav>
  </div>
</header>
<main class="page-main">
    <?php
}

function render_footer(): void
{
    $s = company_settings();
    ?>
</main>
<footer class="site-footer">
  <div class="container footer-grid">
    <div>
      <strong><?= e($s['company_name']) ?></strong>
      <p><?= e($s['tagline']) ?></p>
      <p class="muted">Divisions: DevTIQ Technologies · DevTIQ Global Internships</p>
    </div>
    <div class="footer-links">
      <a href="/about.php">About DevTIQ</a>
      <a href="/services.php">Our Services</a>
      <a href="/internships.php">Internship Programs</a>
      <a href="/verify.php">Document Verification</a>
      <a href="/contact.php">Contact Us</a>
    </div>
  </div>
</footer>
<script src="https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js" defer></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/gsap/3.12.5/gsap.min.js" defer></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/gsap/3.12.5/ScrollTrigger.min.js" defer></script>
<script src="/assets/js/devtiq-3d.js" defer></script>
<script src="/assets/js/app.js" defer></script>
</body>
</html>
    <?php
}
