<?php
declare(strict_types=1);

require_once __DIR__ . '/SimpleQr.php';

/**
 * Pure PHP PDF 1.4 Generator for DevTIQ Offer Letters & Completion Certificates.
 * Renders crisp vector graphics, standard PDF fonts, and vector QR matrices directly.
 */
class SimplePdf
{
    private const W = 595.28;
    private const H = 841.89;

    public static function outputOfferLetter(array $offer, array $settings): void
    {
        $ops = [];
        self::addCorporateHeader($ops, $settings, 'OFFICIAL INTERNSHIP OFFER LETTER', $offer['offer_letter_id']);

        self::text($ops, 48, 675, 10, 'F2', '#475569', 'Issue Date: ' . $offer['issue_date']);
        self::text($ops, 365, 675, 11, 'F2', '#0F172A', 'Offer ID: ' . $offer['offer_letter_id']);

        self::text($ops, 48, 640, 12, 'F2', '#0F172A', 'Dear ' . $offer['student_name'] . ',');
        self::text($ops, 48, 618, 10.5, 'F1', '#1E293B', 'We are pleased to offer you an internship appointment with ' . $settings['company_name'] . '.');
        self::text($ops, 48, 602, 10.5, 'F1', '#1E293B', 'Following review of your application, you have been selected for the position below:');

        self::filledRect($ops, 48, 405, 499, 175, '#F1F5F9', '#1D4ED8', 1.2);
        $rows = [
            ['Student Full Name', $offer['student_name']],
            ['Internship ID', $offer['internship_code']],
            ['Offer Letter ID', $offer['offer_letter_id']],
            ['Internship Position', $offer['position']],
            ['Department', $offer['department']],
            ['Internship Duration', $offer['duration']],
            ['Start Date', $offer['start_date']],
            ['End Date', $offer['end_date']],
        ];
        $y = 556;
        foreach ($rows as [$k, $v]) {
            self::text($ops, 66, $y, 10, 'F2', '#475569', $k);
            self::text($ops, 225, $y, 10.5, 'F2', '#0F172A', $v);
            $y -= 20;
        }

        self::text($ops, 48, 372, 10.5, 'F1', '#1E293B', 'Authenticity of this offer letter may be verified anytime by scanning the QR code below.');
        self::addFooterAndQr($ops, $settings, $offer['authorized_signature'], $offer['verification_url'], $offer['offer_letter_id']);

        self::streamPdf($ops, $offer['offer_letter_id'] . '.pdf');
    }

    public static function outputCertificate(array $cert, array $settings): void
    {
        $ops = [];
        self::addCorporateHeader($ops, $settings, 'CERTIFICATE OF INTERNSHIP COMPLETION', $cert['certificate_id']);

        self::text($ops, 210, 650, 11, 'F1', '#334155', 'THIS IS TO CERTIFY THAT');
        self::text($ops, 110, 605, 22, 'F2', '#0B1E4A', $cert['student_name']);
        self::text($ops, 125, 575, 11, 'F1', '#334155', 'has successfully completed the global internship program as');
        self::text($ops, 125, 548, 14, 'F2', '#1D4ED8', $cert['position']);
        self::text($ops, 145, 526, 11, 'F1', '#334155', 'Department of ' . $cert['department'] . ' at ' . $settings['company_name']);

        self::filledRect($ops, 56, 370, 483, 132, '#F8FAFC', '#0EA5E9', 1.2);
        $rows = [
            ['Certificate ID', $cert['certificate_id']],
            ['Internship Duration', $cert['duration']],
            ['Start Date', $cert['start_date']],
            ['Completion Date', $cert['completion_date']],
            ['Certificate Issue Date', $cert['issue_date']],
        ];
        $y = 480;
        foreach ($rows as [$k, $v]) {
            self::text($ops, 76, $y, 10, 'F2', '#475569', $k);
            self::text($ops, 240, $y, 10.5, 'F2', '#0F172A', $v);
            $y -= 22;
        }

        self::addFooterAndQr($ops, $settings, $cert['authorized_signature'], $cert['verification_url'], $cert['certificate_id']);
        self::streamPdf($ops, $cert['certificate_id'] . '.pdf');
    }

    private static function addCorporateHeader(array &$ops, array $settings, string $docTitle, string $docId): void
    {
        self::filledRect($ops, 0, self::H - 120, self::W, 120, '#081533');
        self::filledRect($ops, 0, self::H - 125, self::W, 5, '#0EA5E9');
        self::strokeRect($ops, 18, 18, self::W - 36, self::H - 36, '#1E3A8A', 1.5);
        self::text($ops, 42, self::H - 58, 22, 'F2', '#FFFFFF', strtoupper($settings['company_name']));
        self::text($ops, 42, self::H - 80, 10, 'F1', '#7DD3FC', $settings['tagline']);
        self::text($ops, 390, self::H - 62, 10.5, 'F3', '#38BDF8', $docId);
        self::text($ops, 48, self::H - 152, 13.5, 'F2', '#0B1E4A', $docTitle);
    }

    private static function addFooterAndQr(array &$ops, array $settings, string $sigTitle, string $verifyUrl, string $docId): void
    {
        self::text($ops, 48, 175, 13, 'F2', '#0B1E4A', $settings['founder_name']);
        self::filledRect($ops, 48, 162, 190, 1, '#334155');
        self::text($ops, 48, 146, 9.5, 'F1', '#475569', $sigTitle);
        self::text($ops, 48, 132, 9.5, 'F1', '#475569', 'DevTIQ Authorized Signature');

        $matrix = SimpleQr::matrix($verifyUrl);
        $n = count($matrix);
        $qrSize = 116.0;
        $cell = $qrSize / $n;
        $qrX = self::W - 170.0;
        $qrY = 112.0;

        self::filledRect($ops, $qrX - 6, $qrY - 6, $qrSize + 12, $qrSize + 12, '#FFFFFF', '#CBD5E1', 0.8);
        $ops[] = self::rgbFill('#07142E');
        for ($r = 0; $r < $n; $r++) {
            for ($c = 0; $c < $n; $c++) {
                if ($matrix[$r][$c] === 1) {
                    $rx = $qrX + ($c * $cell);
                    $ry = $qrY + $qrSize - (($r + 1) * $cell);
                    $ops[] = sprintf('%.2F %.2F %.2F %.2F re f', $rx, $ry, $cell, $cell);
                }
            }
        }
        self::text($ops, $qrX - 2, 94, 8.5, 'F2', '#0284C7', 'Scan to Verify Authenticity');
        self::text($ops, $qrX + 10, 81, 8, 'F3', '#475569', $docId);
    }

    private static function filledRect(array &$ops, float $x, float $y, float $w, float $h, string $fillHex, ?string $strokeHex = null, float $lw = 1.0): void
    {
        $ops[] = self::rgbFill($fillHex);
        $ops[] = sprintf('%.2F %.2F %.2F %.2F re f', $x, $y, $w, $h);
        if ($strokeHex !== null) {
            self::strokeRect($ops, $x, $y, $w, $h, $strokeHex, $lw);
        }
    }

    private static function strokeRect(array &$ops, float $x, float $y, float $w, float $h, string $strokeHex, float $lw): void
    {
        $ops[] = self::rgbStroke($strokeHex);
        $ops[] = sprintf('%.2F w %.2F %.2F %.2F %.2F re S', $lw, $x, $y, $w, $h);
    }

    private static function text(array &$ops, float $x, float $y, float $size, string $font, string $hex, string $text): void
    {
        $safe = str_replace(['\\', '(', ')'], ['\\\\', '\\(', '\\)'], preg_replace('/[^\x20-\x7E]/', '?', $text));
        $ops[] = 'BT';
        $ops[] = "/{$font} {$size} Tf";
        $ops[] = self::rgbFill($hex);
        $ops[] = sprintf('1 0 0 1 %.2F %.2F Tm', $x, $y);
        $ops[] = "({$safe}) Tj";
        $ops[] = 'ET';
    }

    private static function rgbFill(string $hex): string
    {
        [$r, $g, $b] = self::hexToRgb($hex);
        return sprintf('%.3F %.3F %.3F rg', $r, $g, $b);
    }

    private static function rgbStroke(string $hex): string
    {
        [$r, $g, $b] = self::hexToRgb($hex);
        return sprintf('%.3F %.3F %.3F RG', $r, $g, $b);
    }

    private static function hexToRgb(string $hex): array
    {
        $h = ltrim($hex, '#');
        return [
            hexdec(substr($h, 0, 2)) / 255.0,
            hexdec(substr($h, 2, 2)) / 255.0,
            hexdec(substr($h, 4, 2)) / 255.0,
        ];
    }

    private static function streamPdf(array $ops, string $filename): void
    {
        $content = implode("\n", $ops);
        $objects = [
            1 => "<< /Type /Catalog /Pages 2 0 R >>",
            2 => "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            3 => sprintf("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.2F %.2F] /Resources << /Font << /F1 4 0 R /F2 5 0 R /F3 6 0 R >> >> /Contents 7 0 R >>", self::W, self::H),
            4 => "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
            5 => "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>",
            6 => "<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold >>",
            7 => "<< /Length " . strlen($content) . " >>\nstream\n{$content}\nendstream",
        ];

        $pdf = "%PDF-1.4\n";
        $offsets = [0];
        foreach ($objects as $num => $body) {
            $offsets[$num] = strlen($pdf);
            $pdf .= "{$num} 0 obj\n{$body}\nendobj\n";
        }
        $xrefPos = strlen($pdf);
        $pdf .= "xref\n0 " . (count($objects) + 1) . "\n0000000000 65535 f \n";
        foreach ($objects as $num => $_) {
            $pdf .= sprintf("%010d 00000 n \n", $offsets[$num]);
        }
        $pdf .= "trailer\n<< /Size " . (count($objects) + 1) . " /Root 1 0 R >>\nstartxref\n{$xrefPos}\n%%EOF";

        header('Content-Type: application/pdf');
        header('Content-Disposition: attachment; filename="' . $filename . '"');
        header('Content-Length: ' . strlen($pdf));
        echo $pdf;
        exit;
    }
}
