# DevTIQ — PHP 8+ / MySQL Platform (InfinityFree Ready)

## Overview
This `/devtiq` directory contains the complete PHP 8+ & MySQL web platform for **DevTIQ** (`Develop Intelligence. Automate Tomorrow.`), designed to run directly on **InfinityFree** shared hosting without Node.js, Python, or Composer runtime dependencies.

## Features Included
- **3D Corporate Website**: `index.php`, `about.php`, `services.php`, `internships.php`, `contact.php` featuring Three.js interactive 3D digital globe & particles (with automatic 2D canvas fallback) and GSAP motion choreography.
- **Applicant Portal**: `applicant/register.php`, `login.php`, `forgot-password.php`, `dashboard.php`, `applications.php` (PDF-only resume validation), `documents.php`, `profile.php`.
- **Founder-Only Admin Portal**: `admin/install.php` (one-time setup), `login.php`, `dashboard.php`, `applicants.php`, `internships.php`, `offer-letters.php`, `certificates.php`, `documents.php`, `settings.php`.
- **Self-Contained Pure-PHP QR & PDF**: `vendor/SimpleQr.php` (ISO/IEC 18004 QR SVG/matrix generator) and `vendor/SimplePdf.php` (PDF 1.4 writer with embedded vector QR codes).
- **Public Verification**: `verify.php?id=DTIQ-OFFER-2026-001` validates live against MySQL with rate limiting and verification audit logging.

## InfinityFree Deployment Instructions
1. **Export Project**: Export/download the repository ZIP and extract the `/devtiq/` directory.
2. **Create MySQL Database**:
   - Open InfinityFree **VistaPanel** -> **MySQL Databases** and create a database (e.g., `if0_123456_devtiq`).
   - Open **phpMyAdmin**, select your database, and import `/devtiq/database.sql`.
3. **Configure `/devtiq/includes/config.php`**:
   - Set `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_PASS` using your VistaPanel MySQL details.
   - Set `APP_BASE_URL` to your live domain (e.g., `https://devtiq.epizy.com`).
   - Replace `APP_SECRET_KEY` with a random 64-character hex string.
4. **Upload Files**:
   - Upload the contents inside `/devtiq/` directly into your InfinityFree `/htdocs/` folder via FTP (FileZilla) or Online File Manager.
   - Ensure `/htdocs/uploads/resumes/` is writable (`755`).
5. **Initialize Founder Admin Account**:
   - Visit `https://yourdomain.com/admin/install.php` once in your browser to create the sole Founder Admin account (stored with `password_hash()`).
   - Once initialized, `install.php` permanently locks itself; you may also delete `admin/install.php` after setup.
6. **Optional SMTP Setup**:
   - Sign in at `/admin/login.php` -> **Settings** and configure your SMTP host, port (`587` or `465`), username, and password, plus your live Verification URL (`https://yourdomain.com/verify.php`).

## QR Verification Testing Guide
1. Sign in as an Applicant -> apply to an active internship program with a `.pdf` resume.
2. Sign in as Founder Admin -> **Applicants** -> set the application status to `Selected`.
3. Go to **Offer Letters** -> generate an offer letter (`DTIQ-OFFER-2026-001`) and download the PDF.
4. Go to **Programs** -> mark the intern **Completed**, then open **Certificates** -> generate a Completion Certificate (`DTIQ-CERT-2026-001`).
5. Scan the QR code on either PDF or open `/verify.php?id=DTIQ-CERT-2026-001` to confirm `VERIFIED BY DEVTIQ`.
6. Open **Documents** -> click **Revoke** on a test document -> reload `/verify.php?id=...` to confirm `DOCUMENT REVOKED`.
7. Query an unknown ID such as `/verify.php?id=DTIQ-FAKE-999` to confirm `DOCUMENT NOT FOUND`.
