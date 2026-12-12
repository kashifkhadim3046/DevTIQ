-- DevTIQ Platform MySQL Database Schema (InfinityFree / MySQL 5.7+ / MariaDB 10.4+)
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS `admins` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(120) NOT NULL,
  `email` VARCHAR(190) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `role` VARCHAR(40) NOT NULL DEFAULT 'FOUNDER',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_admin_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `applicants` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(150) NOT NULL,
  `email` VARCHAR(190) NOT NULL,
  `mobile_number` VARCHAR(40) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `country` VARCHAR(100) NOT NULL,
  `university` VARCHAR(190) NOT NULL,
  `education_level` VARCHAR(100) NOT NULL,
  `remember_token_hash` VARCHAR(255) DEFAULT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_applicant_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `internship_programs` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(40) NOT NULL,
  `title` VARCHAR(180) NOT NULL,
  `department` VARCHAR(120) NOT NULL,
  `duration` VARCHAR(60) NOT NULL,
  `location_mode` VARCHAR(80) NOT NULL DEFAULT 'Remote / Global',
  `description` TEXT NOT NULL,
  `skills_required` VARCHAR(255) NOT NULL,
  `stipend_info` VARCHAR(180) NOT NULL DEFAULT 'Merit Stipend',
  `application_deadline` DATE NOT NULL,
  `start_date` DATE NOT NULL,
  `end_date` DATE NOT NULL,
  `is_active` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_program_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `internship_applications` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `applicant_id` INT UNSIGNED NOT NULL,
  `program_id` INT UNSIGNED NOT NULL,
  `full_name` VARCHAR(150) NOT NULL,
  `email` VARCHAR(190) NOT NULL,
  `phone` VARCHAR(40) NOT NULL,
  `country` VARCHAR(100) NOT NULL,
  `university` VARCHAR(190) NOT NULL,
  `education_level` VARCHAR(100) NOT NULL,
  `skills` VARCHAR(255) NOT NULL,
  `motivation` TEXT NOT NULL,
  `resume_path` VARCHAR(255) NOT NULL,
  `status` ENUM('Submitted','Under Review','Shortlisted','Selected','Rejected') NOT NULL DEFAULT 'Submitted',
  `admin_notes` TEXT DEFAULT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_applicant_program` (`applicant_id`, `program_id`),
  KEY `idx_app_status` (`status`),
  CONSTRAINT `fk_app_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `applicants` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_app_program` FOREIGN KEY (`program_id`) REFERENCES `internship_programs` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `internship_enrollments` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `applicant_id` INT UNSIGNED NOT NULL,
  `program_id` INT UNSIGNED NOT NULL,
  `application_id` INT UNSIGNED NOT NULL,
  `internship_code` VARCHAR(50) NOT NULL,
  `student_name` VARCHAR(150) NOT NULL,
  `position` VARCHAR(180) NOT NULL,
  `department` VARCHAR(120) NOT NULL,
  `duration` VARCHAR(60) NOT NULL,
  `start_date` DATE NOT NULL,
  `end_date` DATE NOT NULL,
  `completion_date` DATE DEFAULT NULL,
  `completion_status` ENUM('Active','Completed','Withdrawn') NOT NULL DEFAULT 'Active',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_internship_code` (`internship_code`),
  UNIQUE KEY `uniq_enrollment_application` (`application_id`),
  CONSTRAINT `fk_enr_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `applicants` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_enr_program` FOREIGN KEY (`program_id`) REFERENCES `internship_programs` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_enr_application` FOREIGN KEY (`application_id`) REFERENCES `internship_applications` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `offer_letters` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `offer_letter_id` VARCHAR(60) NOT NULL,
  `applicant_id` INT UNSIGNED NOT NULL,
  `enrollment_id` INT UNSIGNED NOT NULL,
  `internship_code` VARCHAR(50) NOT NULL,
  `student_name` VARCHAR(150) NOT NULL,
  `position` VARCHAR(180) NOT NULL,
  `department` VARCHAR(120) NOT NULL,
  `duration` VARCHAR(60) NOT NULL,
  `start_date` DATE NOT NULL,
  `end_date` DATE NOT NULL,
  `issue_date` DATE NOT NULL,
  `authorized_signature` VARCHAR(160) NOT NULL,
  `verification_url` VARCHAR(255) NOT NULL,
  `status` ENUM('Active','Revoked') NOT NULL DEFAULT 'Active',
  `revoked_reason` VARCHAR(255) DEFAULT NULL,
  `reissued_from_id` VARCHAR(60) DEFAULT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_offer_letter_id` (`offer_letter_id`),
  KEY `idx_offer_student` (`student_name`),
  CONSTRAINT `fk_offer_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `applicants` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_offer_enrollment` FOREIGN KEY (`enrollment_id`) REFERENCES `internship_enrollments` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `certificates` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `certificate_id` VARCHAR(60) NOT NULL,
  `applicant_id` INT UNSIGNED NOT NULL,
  `enrollment_id` INT UNSIGNED NOT NULL,
  `student_name` VARCHAR(150) NOT NULL,
  `position` VARCHAR(180) NOT NULL,
  `department` VARCHAR(120) NOT NULL,
  `duration` VARCHAR(60) NOT NULL,
  `start_date` DATE NOT NULL,
  `completion_date` DATE NOT NULL,
  `issue_date` DATE NOT NULL,
  `authorized_signature` VARCHAR(160) NOT NULL,
  `verification_url` VARCHAR(255) NOT NULL,
  `status` ENUM('Active','Revoked') NOT NULL DEFAULT 'Active',
  `revoked_reason` VARCHAR(255) DEFAULT NULL,
  `reissued_from_id` VARCHAR(60) DEFAULT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_certificate_id` (`certificate_id`),
  KEY `idx_cert_student` (`student_name`),
  CONSTRAINT `fk_cert_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `applicants` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cert_enrollment` FOREIGN KEY (`enrollment_id`) REFERENCES `internship_enrollments` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `document_verification_logs` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `document_id` VARCHAR(60) NOT NULL,
  `document_type` VARCHAR(40) NOT NULL,
  `result_status` ENUM('VERIFIED','REVOKED','NOT_FOUND') NOT NULL,
  `ip_hash` VARCHAR(64) NOT NULL,
  `verified_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_log_doc_id` (`document_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `notifications` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `applicant_id` INT UNSIGNED NOT NULL,
  `title` VARCHAR(180) NOT NULL,
  `message` TEXT NOT NULL,
  `is_read` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_notif_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `applicants` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `password_resets` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(190) NOT NULL,
  `token_hash` VARCHAR(255) NOT NULL,
  `expires_at` DATETIME NOT NULL,
  `used` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_reset_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `company_settings` (
  `id` TINYINT UNSIGNED NOT NULL DEFAULT 1,
  `company_name` VARCHAR(120) NOT NULL DEFAULT 'DevTIQ',
  `tagline` VARCHAR(190) NOT NULL DEFAULT 'Develop Intelligence. Automate Tomorrow.',
  `company_email` VARCHAR(190) NOT NULL DEFAULT 'contact@devtiq.com',
  `founder_name` VARCHAR(120) NOT NULL DEFAULT 'Founder, DevTIQ',
  `authorized_signature` VARCHAR(160) NOT NULL DEFAULT 'Founder & CEO, DevTIQ',
  `verification_url` VARCHAR(255) NOT NULL DEFAULT 'https://yourdomain.com/verify.php',
  `offer_prefix` VARCHAR(30) NOT NULL DEFAULT 'DTIQ-OFFER',
  `certificate_prefix` VARCHAR(30) NOT NULL DEFAULT 'DTIQ-CERT',
  `smtp_host` VARCHAR(190) DEFAULT NULL,
  `smtp_port` INT UNSIGNED DEFAULT 587,
  `smtp_user` VARCHAR(190) DEFAULT NULL,
  `smtp_pass` VARCHAR(255) DEFAULT NULL,
  `smtp_from_name` VARCHAR(120) DEFAULT 'DevTIQ Global Internships',
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `contact_messages` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(150) NOT NULL,
  `email` VARCHAR(190) NOT NULL,
  `division` VARCHAR(100) NOT NULL,
  `subject` VARCHAR(190) NOT NULL,
  `message` TEXT NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `rate_limits` (
  `rate_key` VARCHAR(120) NOT NULL,
  `attempts` INT UNSIGNED NOT NULL DEFAULT 0,
  `window_start` INT UNSIGNED NOT NULL,
  `locked_until` INT UNSIGNED NOT NULL DEFAULT 0,
  PRIMARY KEY (`rate_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO `company_settings` (`id`, `company_name`, `tagline`)
VALUES (1, 'DevTIQ', 'Develop Intelligence. Automate Tomorrow.');

INSERT IGNORE INTO `internship_programs`
(`code`, `title`, `department`, `duration`, `location_mode`, `description`, `skills_required`, `stipend_info`, `application_deadline`, `start_date`, `end_date`, `is_active`)
VALUES
('DTIQ-PROG-AI', 'AI & Intelligent Systems Intern', 'Applied AI Engineering', '12 Weeks', 'Remote / Global', 'Build production LLM workflows, intelligent automation pipelines, and applied ML services.', 'Python, PHP/Kotlin, APIs, ML Fundamentals', 'Merit Stipend + Official Certificate', '2026-08-30', '2026-09-15', '2026-12-08', 1),
('DTIQ-PROG-FS', 'Full-Stack Cloud & Web Systems Intern', 'Platform Engineering', '12 Weeks', 'Remote / Global', 'Architect secure web applications, MySQL schemas, RESTful endpoints, and interactive 3D interfaces.', 'PHP 8+, MySQL, HTML5/CSS3, JavaScript', 'Merit Stipend + Global Mentorship', '2026-08-30', '2026-09-15', '2026-12-08', 1),
('DTIQ-PROG-SEC', 'Cybersecurity & Verification Systems Intern', 'Trust & Security Engineering', '10 Weeks', 'Remote / Global', 'Design cryptographic document verification, harden authentication flows, and perform OWASP audits.', 'OWASP Top 10, SQL Security, Auth Flows', 'Merit Stipend + Security Portfolio', '2026-09-10', '2026-10-01', '2026-12-10', 1);

SET FOREIGN_KEY_CHECKS = 1;
