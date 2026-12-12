<?php
declare(strict_types=1);

/**
 * Pure PHP ISO/IEC 18004 QR Code Matrix & SVG Generator (Byte Mode, Version 1-6, ECC-L).
 * Self-contained for InfinityFree PHP 8+ hosting with zero external extensions required.
 */
class SimpleQr
{
    private const CAP_L = [1 => 17, 2 => 32, 3 => 53, 4 => 78, 5 => 106, 6 => 134];
    private const TOTAL_CW = [1 => 26, 2 => 44, 3 => 70, 4 => 100, 5 => 134, 6 => 172];
    private const ECC_CW = [1 => 7, 2 => 10, 3 => 15, 4 => 20, 5 => 26, 6 => 36]; // single block for v1..v4; v5-6 split below
    private const BLOCKS = [
        1 => [[1, 19, 7]],
        2 => [[1, 34, 10]],
        3 => [[1, 55, 15]],
        4 => [[1, 80, 20]],
        5 => [[1, 108, 26]],
        6 => [[2, 68, 18]],
    ];
    private const ALIGN_POS = [
        1 => [],
        2 => [6, 18],
        3 => [6, 22],
        4 => [6, 26],
        5 => [6, 30],
        6 => [6, 34],
    ];

    public static function matrix(string $data): array
    {
        $len = strlen($data);
        $ver = 1;
        foreach (self::CAP_L as $v => $cap) {
            if ($len <= $cap) {
                $ver = $v;
                break;
            }
            $ver = $v;
        }
        if ($len > self::CAP_L[6]) {
            $data = substr($data, 0, self::CAP_L[6]);
            $len = strlen($data);
        }

        $size = 17 + 4 * $ver;
        $codewords = self::encodeData($data, $ver);
        $finalStream = self::buildErrorCorrectionStream($codewords, $ver);

        $grid = array_fill(0, $size, array_fill(0, $size, -1));
        $reserved = array_fill(0, $size, array_fill(0, $size, false));

        self::placeFinder($grid, $reserved, 0, 0);
        self::placeFinder($grid, $reserved, $size - 7, 0);
        self::placeFinder($grid, $reserved, 0, $size - 7);
        self::placeSeparators($grid, $reserved, $size);
        self::placeAlignment($grid, $reserved, $ver);
        self::placeTiming($grid, $reserved, $size);

        $grid[$size - 8][8] = 1;
        $reserved[$size - 8][8] = true;
        self::reserveFormatInfo($reserved, $size);
        self::placeDataBits($grid, $reserved, $size, $finalStream);

        // Apply mask 0: (r + c) % 2 == 0
        for ($r = 0; $r < $size; $r++) {
            for ($c = 0; $c < $size; $c++) {
                if (!$reserved[$r][$c] && (($r + $c) % 2 === 0)) {
                    $grid[$r][$c] ^= 1;
                }
            }
        }
        self::writeFormatInfo($grid, $size, 0);
        return $grid;
    }

    public static function svg(string $data, int $px = 180): string
    {
        $m = self::matrix($data);
        $n = count($m);
        $quiet = 2;
        $total = $n + $quiet * 2;
        $rects = '';
        for ($r = 0; $r < $n; $r++) {
            for ($c = 0; $c < $n; $c++) {
                if ($m[$r][$c] === 1) {
                    $x = $c + $quiet;
                    $y = $r + $quiet;
                    $rects .= "<rect x=\"{$x}\" y=\"{$y}\" width=\"1\" height=\"1\"/>";
                }
            }
        }
        return "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 {$total} {$total}\" width=\"{$px}\" height=\"{$px}\" shape-rendering=\"crispEdges\">"
            . "<rect width=\"100%\" height=\"100%\" fill=\"#ffffff\"/>"
            . "<g fill=\"#07142e\">{$rects}</g></svg>";
    }

    private static function encodeData(string $data, int $ver): array
    {
        $bits = '0100'; // Byte mode
        $bits .= str_pad(decbin(strlen($data)), 8, '0', STR_PAD_LEFT);
        for ($i = 0, $n = strlen($data); $i < $n; $i++) {
            $bits .= str_pad(decbin(ord($data[$i])), 8, '0', STR_PAD_LEFT);
        }
        $dataCwCount = 0;
        foreach (self::BLOCKS[$ver] as $blk) {
            $dataCwCount += $blk[0] * $blk[1];
        }
        $maxBits = $dataCwCount * 8;
        $bits .= str_repeat('0', min(4, max(0, $maxBits - strlen($bits))));
        while (strlen($bits) % 8 !== 0) {
            $bits .= '0';
        }
        $cw = [];
        for ($i = 0; $i < strlen($bits); $i += 8) {
            $cw[] = bindec(substr($bits, $i, 8));
        }
        $pads = [0xEC, 0x11];
        $idx = 0;
        while (count($cw) < $dataCwCount) {
            $cw[] = $pads[$idx % 2];
            $idx++;
        }
        return $cw;
    }

    private static function buildErrorCorrectionStream(array $dataCw, int $ver): array
    {
        $dataBlocks = [];
        $eccBlocks = [];
        $offset = 0;
        foreach (self::BLOCKS[$ver] as [$count, $dataLen, $eccLen]) {
            for ($b = 0; $b < $count; $b++) {
                $slice = array_slice($dataCw, $offset, $dataLen);
                $offset += $dataLen;
                $dataBlocks[] = $slice;
                $eccBlocks[] = self::rsEncode($slice, $eccLen);
            }
        }
        $out = [];
        $maxData = max(array_map('count', $dataBlocks));
        for ($i = 0; $i < $maxData; $i++) {
            foreach ($dataBlocks as $blk) {
                if (isset($blk[$i])) $out[] = $blk[$i];
            }
        }
        $maxEcc = max(array_map('count', $eccBlocks));
        for ($i = 0; $i < $maxEcc; $i++) {
            foreach ($eccBlocks as $blk) {
                if (isset($blk[$i])) $out[] = $blk[$i];
            }
        }
        return $out;
    }

    private static function rsEncode(array $data, int $eccCount): array
    {
        [$exp, $log] = self::gfTables();
        $gen = [1];
        for ($i = 0; $i < $eccCount; $i++) {
            $next = array_fill(0, count($gen) + 1, 0);
            $factor = $exp[$i];
            for ($j = 0; $j < count($gen); $j++) {
                $next[$j] ^= $gen[$j];
                $next[$j + 1] ^= ($gen[$j] === 0) ? 0 : $exp[($log[$gen[$j]] + $log[$factor]) % 255];
            }
            $gen = $next;
        }
        $buf = array_merge($data, array_fill(0, $eccCount, 0));
        for ($i = 0; $i < count($data); $i++) {
            $coef = $buf[$i];
            if ($coef !== 0) {
                $logCoef = $log[$coef];
                for ($j = 0; $j < count($gen); $j++) {
                    if ($gen[$j] !== 0) {
                        $buf[$i + $j] ^= $exp[($logCoef + $log[$gen[$j]]) % 255];
                    }
                }
            }
        }
        return array_slice($buf, count($data));
    }

    private static function gfTables(): array
    {
        static $tables = null;
        if ($tables !== null) return $tables;
        $exp = array_fill(0, 512, 0);
        $log = array_fill(0, 256, 0);
        $x = 1;
        for ($i = 0; $i < 255; $i++) {
            $exp[$i] = $x;
            $log[$x] = $i;
            $x <<= 1;
            if ($x & 0x100) $x ^= 0x11D;
        }
        for ($i = 255; $i < 512; $i++) {
            $exp[$i] = $exp[$i - 255];
        }
        $tables = [$exp, $log];
        return $tables;
    }

    private static function placeFinder(array &$grid, array &$res, int $r0, int $c0): void
    {
        for ($r = 0; $r < 7; $r++) {
            for ($c = 0; $c < 7; $c++) {
                $v = ($r === 0 || $r === 6 || $c === 0 || $c === 6 || ($r >= 2 && $r <= 4 && $c >= 2 && $c <= 4)) ? 1 : 0;
                $grid[$r0 + $r][$c0 + $c] = $v;
                $res[$r0 + $r][$c0 + $c] = true;
            }
        }
    }

    private static function placeSeparators(array &$grid, array &$res, int $size): void
    {
        for ($i = 0; $i < 8; $i++) {
            $coords = [[$i, 7], [7, $i], [$size - 8, $i], [$size - 1 - $i, 7], [$i, $size - 8], [7, $size - 1 - $i]];
            foreach ($coords as [$r, $c]) {
                $grid[$r][$c] = 0;
                $res[$r][$c] = true;
            }
        }
    }

    private static function placeAlignment(array &$grid, array &$res, int $ver): void
    {
        $pos = self::ALIGN_POS[$ver];
        foreach ($pos as $rCenter) {
            foreach ($pos as $cCenter) {
                if ($res[$rCenter][$cCenter]) continue;
                for ($dr = -2; $dr <= 2; $dr++) {
                    for ($dc = -2; $dc <= 2; $dc++) {
                        $v = (max(abs($dr), abs($dc)) === 2 || ($dr === 0 && $dc === 0)) ? 1 : 0;
                        $grid[$rCenter + $dr][$cCenter + $dc] = $v;
                        $res[$rCenter + $dr][$cCenter + $dc] = true;
                    }
                }
            }
        }
    }

    private static function placeTiming(array &$grid, array &$res, int $size): void
    {
        for ($i = 8; $i < $size - 8; $i++) {
            $v = ($i % 2 === 0) ? 1 : 0;
            if (!$res[6][$i]) {
                $grid[6][$i] = $v;
                $res[6][$i] = true;
            }
            if (!$res[$i][6]) {
                $grid[$i][6] = $v;
                $res[$i][6] = true;
            }
        }
    }

    private static function reserveFormatInfo(array &$res, int $size): void
    {
        for ($i = 0; $i < 9; $i++) {
            $res[8][$i] = true;
            $res[$i][8] = true;
        }
        for ($i = $size - 8; $i < $size; $i++) {
            $res[8][$i] = true;
            $res[$i][8] = true;
        }
    }

    private static function placeDataBits(array &$grid, array $res, int $size, array $stream): void
    {
        $bits = '';
        foreach ($stream as $byte) {
            $bits .= str_pad(decbin($byte), 8, '0', STR_PAD_LEFT);
        }
        $bitIdx = 0;
        $bitLen = strlen($bits);
        $up = true;
        for ($col = $size - 1; $col > 0; $col -= 2) {
            if ($col === 6) $col--;
            for ($step = 0; $step < $size; $step++) {
                $r = $up ? ($size - 1 - $step) : $step;
                foreach ([$col, $col - 1] as $c) {
                    if (!$res[$r][$c]) {
                        $grid[$r][$c] = ($bitIdx < $bitLen && $bits[$bitIdx] === '1') ? 1 : 0;
                        $bitIdx++;
                    }
                }
            }
            $up = !$up;
        }
    }

    private static function writeFormatInfo(array &$grid, int $size, int $maskId): void
    {
        // ECC-L (01) + Mask 0 (000) => BCH format 15-bit value = 0x77C4 (111011111000100)
        $formatBits = 0x77C4;
        for ($i = 0; $i < 15; $i++) {
            $bit = ($formatBits >> $i) & 1;
            if ($i < 6) $grid[$i][8] = $bit;
            elseif ($i < 8) $grid[$i + 1][8] = $bit;
            else $grid[$size - 15 + $i][8] = $bit;

            if ($i < 8) $grid[8][$size - 1 - $i] = $bit;
            elseif ($i < 9) $grid[8][15 - $i] = $bit;
            else $grid[8][15 - $i - 1] = $bit;
        }
    }
}
