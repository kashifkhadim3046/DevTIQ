package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.security.InputValidator
import com.example.security.PasswordHasher
import com.example.security.RateLimiter
import com.example.util.DocumentIdGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.SecureRandom

private val Context.sessionDataStore by preferencesDataStore(name = "devtiq_session")

sealed interface VerificationOutcome {
    data class Verified(
        val documentType: String,
        val documentId: String,
        val studentName: String,
        val position: String,
        val department: String,
        val issueDate: String,
        val duration: String,
        val verificationStatus: String
    ) : VerificationOutcome

    data class Revoked(
        val documentType: String,
        val documentId: String,
        val revokedReason: String
    ) : VerificationOutcome

    data class NotFound(val documentId: String) : VerificationOutcome
}

class DevTiqRepository(
    private val context: Context,
    private val db: DevTiqDatabase
) {
    private val adminDao = db.adminDao()
    private val applicantDao = db.applicantDao()
    private val programDao = db.programDao()
    private val applicationDao = db.applicationDao()
    private val enrollmentDao = db.enrollmentDao()
    private val offerLetterDao = db.offerLetterDao()
    private val certificateDao = db.certificateDao()
    private val verificationLogDao = db.verificationLogDao()
    private val notificationDao = db.notificationDao()
    private val passwordResetDao = db.passwordResetDao()
    private val settingsDao = db.settingsDao()
    private val contactDao = db.contactMessageDao()

    private val applicantLimiter = RateLimiter(maxAttempts = 5, windowMillis = 5 * 60 * 1000L)
    private val adminLimiter = RateLimiter(maxAttempts = 5, windowMillis = 5 * 60 * 1000L)
    private val verificationLimiter = RateLimiter(maxAttempts = 30, windowMillis = 60 * 1000L)

    companion object {
        private val KEY_APPLICANT_ID = longPreferencesKey("remembered_applicant_id")
        private val KEY_REMEMBER_APPLICANT = booleanPreferencesKey("remember_applicant")
    }

    val adminCount: Flow<Int> = adminDao.observeAdminCount()
    val primaryAdmin: Flow<AdminEntity?> = adminDao.observePrimaryAdmin()
    val allApplicants: Flow<List<ApplicantEntity>> = applicantDao.observeAll()
    val allPrograms: Flow<List<InternshipProgramEntity>> = programDao.observeAll()
    val activePrograms: Flow<List<InternshipProgramEntity>> = programDao.observeActive()
    val allApplications: Flow<List<InternshipApplicationEntity>> = applicationDao.observeAll()
    val allEnrollments: Flow<List<InternshipEnrollmentEntity>> = enrollmentDao.observeAll()
    val allOfferLetters: Flow<List<OfferLetterEntity>> = offerLetterDao.observeAll()
    val allCertificates: Flow<List<CertificateEntity>> = certificateDao.observeAll()
    val verificationLogs: Flow<List<DocumentVerificationLogEntity>> = verificationLogDao.observeAll()
    val contactMessages: Flow<List<ContactMessageEntity>> = contactDao.observeAll()
    val settings: Flow<CompanySettingsEntity> = settingsDao.observeSettings().map { it ?: CompanySettingsEntity() }

    suspend fun ensureInitialCatalogAndSettings() {
        if (settingsDao.getSettings() == null) {
            settingsDao.upsert(CompanySettingsEntity())
        }
        if (programDao.count() == 0) {
            val catalog = listOf(
                InternshipProgramEntity(
                    code = "DTIQ-PROG-AI",
                    title = "AI & Intelligent Systems Intern",
                    department = "Applied AI Engineering",
                    duration = "12 Weeks",
                    locationMode = "Remote / Global",
                    description = "Build production LLM pipelines, intelligent automation workflows, and applied ML microservices with DevTIQ Technologies engineers.",
                    skillsRequired = "Python, Kotlin/TypeScript, REST APIs, ML Fundamentals",
                    stipendInfo = "Performance Stipend + Official Completion Credential",
                    applicationDeadline = "2026-08-30",
                    startDate = "2026-09-15",
                    endDate = "2026-12-08",
                    isActive = true
                ),
                InternshipProgramEntity(
                    code = "DTIQ-PROG-FS",
                    title = "Full-Stack Cloud & Web Systems Intern",
                    department = "Platform Engineering",
                    duration = "12 Weeks",
                    locationMode = "Remote / Global",
                    description = "Architect secure web platforms, relational schemas, RESTful APIs, and responsive 3D/interactive interfaces.",
                    skillsRequired = "PHP 8 / Kotlin, SQL, HTML5/CSS3, JavaScript",
                    stipendInfo = "Merit Stipend + Global Mentorship",
                    applicationDeadline = "2026-08-30",
                    startDate = "2026-09-15",
                    endDate = "2026-12-08",
                    isActive = true
                ),
                InternshipProgramEntity(
                    code = "DTIQ-PROG-SEC",
                    title = "Cybersecurity & Verification Systems Intern",
                    department = "Trust & Security Engineering",
                    duration = "10 Weeks",
                    locationMode = "Remote / Global",
                    description = "Design cryptographic verification workflows, audit authentication layers, and harden enterprise web & mobile portals.",
                    skillsRequired = "OWASP Top 10, SQL Security, Auth Flows, Linux",
                    stipendInfo = "Merit Stipend + Security Audit Portfolio",
                    applicationDeadline = "2026-09-10",
                    startDate = "2026-10-01",
                    endDate = "2026-12-10",
                    isActive = true
                ),
                InternshipProgramEntity(
                    code = "DTIQ-PROG-MOB",
                    title = "Mobile & Embedded Experience Intern",
                    department = "Client Platforms",
                    duration = "12 Weeks",
                    locationMode = "Remote / Hybrid",
                    description = "Craft high-frame-rate Jetpack Compose and cross-platform experiences with offline-first persistence and clean architecture.",
                    skillsRequired = "Kotlin, Jetpack Compose, Material 3, Room/SQLite",
                    stipendInfo = "Performance Stipend + Official Completion Credential",
                    applicationDeadline = "2026-09-20",
                    startDate = "2026-10-05",
                    endDate = "2026-12-28",
                    isActive = true
                )
            )
            catalog.forEach { programDao.insert(it) }
        }
    }

    suspend fun getRememberedApplicantId(): Long? {
        val prefs = context.sessionDataStore.data.first()
        val remember = prefs[KEY_REMEMBER_APPLICANT] ?: false
        return if (remember) prefs[KEY_APPLICANT_ID]?.takeIf { it > 0L } else null
    }

    suspend fun saveRememberedApplicant(applicantId: Long?, remember: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_REMEMBER_APPLICANT] = remember
            if (remember && applicantId != null) {
                prefs[KEY_APPLICANT_ID] = applicantId
            } else {
                prefs.remove(KEY_APPLICANT_ID)
            }
        }
    }

    // --- Applicant Auth & Portal ---
    fun observeApplicant(applicantId: Long): Flow<ApplicantEntity?> = applicantDao.observeById(applicantId)
    fun observeApplicantApplications(applicantId: Long): Flow<List<InternshipApplicationEntity>> =
        applicationDao.observeForApplicant(applicantId)
    fun observeApplicantEnrollments(applicantId: Long): Flow<List<InternshipEnrollmentEntity>> =
        enrollmentDao.observeForApplicant(applicantId)
    fun observeApplicantOffers(applicantId: Long): Flow<List<OfferLetterEntity>> =
        offerLetterDao.observeForApplicant(applicantId)
    fun observeApplicantCertificates(applicantId: Long): Flow<List<CertificateEntity>> =
        certificateDao.observeForApplicant(applicantId)
    fun observeApplicantNotifications(applicantId: Long): Flow<List<NotificationEntity>> =
        notificationDao.observeForApplicant(applicantId)

    suspend fun registerApplicant(
        fullName: String,
        email: String,
        mobileNumber: String,
        password: String,
        confirmPassword: String,
        country: String,
        university: String,
        educationLevel: String
    ): Result<ApplicantEntity> {
        val cleanName = InputValidator.sanitizeInput(fullName)
        val cleanEmail = InputValidator.sanitizeInput(email).lowercase()
        val cleanMobile = InputValidator.sanitizeInput(mobileNumber)
        val cleanCountry = InputValidator.sanitizeInput(country)
        val cleanUni = InputValidator.sanitizeInput(university)
        val cleanEdu = InputValidator.sanitizeInput(educationLevel)

        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Full name is required."))
        if (!InputValidator.isValidEmail(cleanEmail)) return Result.failure(IllegalArgumentException("Enter a valid email address."))
        if (cleanMobile.length < 7) return Result.failure(IllegalArgumentException("Enter a valid mobile number."))
        if (!InputValidator.isStrongPassword(password)) {
            return Result.failure(IllegalArgumentException("Password must be 8+ characters with uppercase, lowercase, and a number."))
        }
        if (password != confirmPassword) return Result.failure(IllegalArgumentException("Passwords do not match."))
        if (cleanCountry.isBlank() || cleanUni.isBlank() || cleanEdu.isBlank()) {
            return Result.failure(IllegalArgumentException("Country, university, and education level are required."))
        }
        if (applicantDao.findByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val entity = ApplicantEntity(
            fullName = cleanName,
            email = cleanEmail,
            mobileNumber = cleanMobile,
            passwordHash = PasswordHasher.hash(password),
            country = cleanCountry,
            university = cleanUni,
            educationLevel = cleanEdu
        )
        val newId = applicantDao.insert(entity)
        val created = entity.copy(id = newId)
        notificationDao.insert(
            NotificationEntity(
                applicantId = newId,
                title = "Welcome to DevTIQ Global Internships",
                message = "Your applicant account is active. Explore open tracks and submit your application."
            )
        )
        return Result.success(created)
    }

    suspend fun loginApplicant(email: String, password: String, rememberMe: Boolean): Result<ApplicantEntity> {
        val cleanEmail = InputValidator.sanitizeInput(email).lowercase()
        applicantLimiter.checkAllowed(cleanEmail).onFailure { return Result.failure(it) }

        val applicant = applicantDao.findByEmail(cleanEmail)
        if (applicant == null || !PasswordHasher.verify(password, applicant.passwordHash)) {
            applicantLimiter.recordFailure(cleanEmail)
            return Result.failure(IllegalArgumentException("Invalid email or password."))
        }
        applicantLimiter.recordSuccess(cleanEmail)
        saveRememberedApplicant(applicant.id, rememberMe)
        return Result.success(applicant)
    }

    suspend fun requestPasswordReset(email: String): Result<String> {
        val cleanEmail = InputValidator.sanitizeInput(email).lowercase()
        if (!InputValidator.isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        val applicant = applicantDao.findByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No applicant account found for that email."))
        val code = (100000 + SecureRandom().nextInt(900000)).toString()
        passwordResetDao.insert(
            PasswordResetEntity(
                email = applicant.email,
                resetCode = code,
                expiresAt = System.currentTimeMillis() + 15 * 60 * 1000L
            )
        )
        notificationDao.insert(
            NotificationEntity(
                applicantId = applicant.id,
                title = "Password Reset Code Issued",
                message = "Use verification code $code within 15 minutes to reset your password."
            )
        )
        return Result.success(code)
    }

    suspend fun completePasswordReset(email: String, code: String, newPassword: String, confirmPassword: String): Result<Unit> {
        val cleanEmail = InputValidator.sanitizeInput(email).lowercase()
        if (!InputValidator.isStrongPassword(newPassword)) {
            return Result.failure(IllegalArgumentException("Password must be 8+ characters with upper, lower, and a digit."))
        }
        if (newPassword != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match."))
        }
        val token = passwordResetDao.findValidToken(cleanEmail, code.trim())
            ?: return Result.failure(IllegalArgumentException("Invalid or expired reset code."))
        if (token.expiresAt < System.currentTimeMillis()) {
            return Result.failure(IllegalArgumentException("Reset code has expired."))
        }
        val applicant = applicantDao.findByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Account not found."))

        applicantDao.update(applicant.copy(passwordHash = PasswordHasher.hash(newPassword), updatedAt = System.currentTimeMillis()))
        passwordResetDao.update(token.copy(used = true))
        return Result.success(Unit)
    }

    suspend fun updateApplicantProfile(
        applicantId: Long,
        fullName: String,
        mobileNumber: String,
        country: String,
        university: String,
        educationLevel: String
    ): Result<Unit> {
        val existing = applicantDao.findById(applicantId)
            ?: return Result.failure(IllegalStateException("Applicant profile not found."))
        if (fullName.isBlank() || mobileNumber.isBlank() || country.isBlank() || university.isBlank()) {
            return Result.failure(IllegalArgumentException("All profile fields are required."))
        }
        applicantDao.update(
            existing.copy(
                fullName = InputValidator.sanitizeInput(fullName),
                mobileNumber = InputValidator.sanitizeInput(mobileNumber),
                country = InputValidator.sanitizeInput(country),
                university = InputValidator.sanitizeInput(university),
                educationLevel = InputValidator.sanitizeInput(educationLevel),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun submitApplication(
        applicantId: Long,
        programId: Long,
        fullName: String,
        email: String,
        phone: String,
        country: String,
        university: String,
        educationLevel: String,
        skills: String,
        motivation: String,
        resumeFileName: String,
        resumeUri: String
    ): Result<Long> {
        val program = programDao.findById(programId)
            ?: return Result.failure(IllegalArgumentException("Selected internship program not found."))
        if (!program.isActive) {
            return Result.failure(IllegalStateException("This program is currently closed for applications."))
        }
        if (applicationDao.findExisting(applicantId, programId) != null) {
            return Result.failure(IllegalStateException("You have already applied to ${program.title}."))
        }
        if (skills.isBlank() || motivation.trim().length < 20) {
            return Result.failure(IllegalArgumentException("Please enter your skills and a motivation statement (20+ chars)."))
        }
        if (resumeFileName.isBlank() || !resumeFileName.lowercase().endsWith(".pdf")) {
            return Result.failure(IllegalArgumentException("Please attach a valid PDF resume."))
        }

        val id = applicationDao.insert(
            InternshipApplicationEntity(
                applicantId = applicantId,
                programId = programId,
                fullName = InputValidator.sanitizeInput(fullName),
                email = InputValidator.sanitizeInput(email),
                phone = InputValidator.sanitizeInput(phone),
                country = InputValidator.sanitizeInput(country),
                university = InputValidator.sanitizeInput(university),
                educationLevel = InputValidator.sanitizeInput(educationLevel),
                programTitle = program.title,
                skills = InputValidator.sanitizeInput(skills),
                motivation = InputValidator.sanitizeInput(motivation),
                resumeFileName = InputValidator.sanitizeInput(resumeFileName),
                resumeUri = resumeUri
            )
        )
        notificationDao.insert(
            NotificationEntity(
                applicantId = applicantId,
                title = "Application Submitted",
                message = "Your application for ${program.title} has been received."
            )
        )
        return Result.success(id)
    }

    suspend fun markNotificationsRead(applicantId: Long) {
        notificationDao.markAllRead(applicantId)
    }

    // --- Founder-Only Admin Setup & Auth ---
    suspend fun initializeFounderAdmin(
        founderName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Result<AdminEntity> {
        if (adminDao.getAdminCount() > 0) {
            return Result.failure(IllegalStateException("Founder account is already configured. Public admin registration is disabled."))
        }
        val cleanName = InputValidator.sanitizeInput(founderName)
        val cleanEmail = InputValidator.sanitizeInput(email).lowercase()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Founder name is required."))
        if (!InputValidator.isValidEmail(cleanEmail)) return Result.failure(IllegalArgumentException("Valid founder email is required."))
        if (!InputValidator.isStrongPassword(password)) {
            return Result.failure(IllegalArgumentException("Password must be 8+ characters with upper, lower, and a digit."))
        }
        if (password != confirmPassword) return Result.failure(IllegalArgumentException("Passwords do not match."))

        val admin = AdminEntity(
            fullName = cleanName,
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(password)
        )
        val id = adminDao.insert(admin)
        val currentSettings = settingsDao.getSettings() ?: CompanySettingsEntity()
        settingsDao.upsert(
            currentSettings.copy(
                founderName = cleanName,
                companyEmail = cleanEmail,
                authorizedSignature = "$cleanName — Founder, DevTIQ",
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(admin.copy(id = id))
    }

    suspend fun loginAdmin(email: String, password: String): Result<AdminEntity> {
        val cleanEmail = InputValidator.sanitizeInput(email).lowercase()
        adminLimiter.checkAllowed(cleanEmail).onFailure { return Result.failure(it) }

        val admin = adminDao.findByEmail(cleanEmail)
        if (admin == null || !PasswordHasher.verify(password, admin.passwordHash)) {
            adminLimiter.recordFailure(cleanEmail)
            return Result.failure(IllegalArgumentException("Invalid founder credentials."))
        }
        adminLimiter.recordSuccess(cleanEmail)
        return Result.success(admin)
    }

    // --- Admin Actions (guarded by Admin session in ViewModel + server-style validation here) ---
    suspend fun updateApplicationStatus(
        adminId: Long,
        applicationId: Long,
        newStatus: String,
        adminNotes: String
    ): Result<Unit> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        val app = applicationDao.findById(applicationId)
            ?: return Result.failure(IllegalArgumentException("Application not found."))
        val program = programDao.findById(app.programId)
            ?: return Result.failure(IllegalArgumentException("Program not found."))

        applicationDao.update(
            app.copy(
                status = newStatus,
                adminNotes = InputValidator.sanitizeInput(adminNotes),
                updatedAt = System.currentTimeMillis()
            )
        )

        if (newStatus == ApplicationStatus.SELECTED && enrollmentDao.findByApplicationId(app.id) == null) {
            val nextSeq = enrollmentDao.count() + 1
            val code = DocumentIdGenerator.formatInternshipCode(DocumentIdGenerator.currentYear(), nextSeq)
            enrollmentDao.insert(
                InternshipEnrollmentEntity(
                    applicantId = app.applicantId,
                    programId = app.programId,
                    applicationId = app.id,
                    internshipCode = code,
                    studentName = app.fullName,
                    position = program.title,
                    department = program.department,
                    duration = program.duration,
                    startDate = program.startDate,
                    endDate = program.endDate,
                    completionStatus = EnrollmentStatus.ACTIVE
                )
            )
        }

        notificationDao.insert(
            NotificationEntity(
                applicantId = app.applicantId,
                title = "Application Status: $newStatus",
                message = "Your application for ${app.programTitle} is now $newStatus."
            )
        )
        return Result.success(Unit)
    }

    suspend fun saveProgram(
        adminId: Long,
        existingId: Long?,
        code: String,
        title: String,
        department: String,
        duration: String,
        locationMode: String,
        description: String,
        skillsRequired: String,
        stipendInfo: String,
        applicationDeadline: String,
        startDate: String,
        endDate: String,
        isActive: Boolean
    ): Result<Unit> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        if (title.isBlank() || department.isBlank() || duration.isBlank()) {
            return Result.failure(IllegalArgumentException("Title, department, and duration are required."))
        }
        val cleanCode = if (code.isBlank()) "DTIQ-PROG-${System.currentTimeMillis() % 10000}" else code.trim().uppercase()
        val entity = InternshipProgramEntity(
            id = existingId ?: 0L,
            code = cleanCode,
            title = InputValidator.sanitizeInput(title),
            department = InputValidator.sanitizeInput(department),
            duration = InputValidator.sanitizeInput(duration),
            locationMode = InputValidator.sanitizeInput(locationMode.ifBlank { "Remote / Global" }),
            description = InputValidator.sanitizeInput(description),
            skillsRequired = InputValidator.sanitizeInput(skillsRequired),
            stipendInfo = InputValidator.sanitizeInput(stipendInfo),
            applicationDeadline = InputValidator.sanitizeInput(applicationDeadline),
            startDate = InputValidator.sanitizeInput(startDate),
            endDate = InputValidator.sanitizeInput(endDate),
            isActive = isActive,
            updatedAt = System.currentTimeMillis()
        )
        if (existingId != null && existingId > 0L) {
            programDao.update(entity)
        } else {
            programDao.insert(entity)
        }
        return Result.success(Unit)
    }

    suspend fun toggleProgramActive(adminId: Long, program: InternshipProgramEntity): Result<Unit> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        programDao.update(program.copy(isActive = !program.isActive, updatedAt = System.currentTimeMillis()))
        return Result.success(Unit)
    }

    suspend fun markEnrollmentCompleted(adminId: Long, enrollmentId: Long, completionDate: String): Result<Unit> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        val enrollment = enrollmentDao.findById(enrollmentId)
            ?: return Result.failure(IllegalArgumentException("Enrollment not found."))
        val resolvedDate = completionDate.ifBlank { DocumentIdGenerator.todayFormatted() }
        enrollmentDao.update(
            enrollment.copy(
                completionStatus = EnrollmentStatus.COMPLETED,
                completionDate = resolvedDate,
                updatedAt = System.currentTimeMillis()
            )
        )
        notificationDao.insert(
            NotificationEntity(
                applicantId = enrollment.applicantId,
                title = "Internship Completed",
                message = "Your internship (${enrollment.internshipCode}) has been marked completed."
            )
        )
        return Result.success(Unit)
    }

    suspend fun issueOfferLetter(adminId: Long, enrollmentId: Long, reissuedFromId: String? = null): Result<OfferLetterEntity> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        val enrollment = enrollmentDao.findById(enrollmentId)
            ?: return Result.failure(IllegalArgumentException("Selected enrollment record not found."))
        if (reissuedFromId == null && offerLetterDao.findActiveByEnrollment(enrollmentId) != null) {
            return Result.failure(IllegalStateException("An active offer letter already exists for ${enrollment.studentName}. Revoke or reissue instead."))
        }

        val currentSettings = settingsDao.getSettings() ?: CompanySettingsEntity()
        val year = DocumentIdGenerator.currentYear()
        var seq = offerLetterDao.count() + 1
        var docId = DocumentIdGenerator.formatDocumentId(currentSettings.offerPrefix, year, seq)
        while (offerLetterDao.findByDocumentId(docId) != null) {
            seq++
            docId = DocumentIdGenerator.formatDocumentId(currentSettings.offerPrefix, year, seq)
        }

        val verifyUrl = "${currentSettings.verificationBaseUrl.trimEnd('/')}?id=$docId"
        val offer = OfferLetterEntity(
            offerLetterId = docId,
            applicantId = enrollment.applicantId,
            enrollmentId = enrollment.id,
            internshipCode = enrollment.internshipCode,
            studentName = enrollment.studentName,
            position = enrollment.position,
            department = enrollment.department,
            duration = enrollment.duration,
            startDate = enrollment.startDate,
            endDate = enrollment.endDate,
            issueDate = DocumentIdGenerator.todayFormatted(),
            authorizedSignature = currentSettings.authorizedSignature,
            verificationUrl = verifyUrl,
            status = DocumentStatus.ACTIVE,
            reissuedFromId = reissuedFromId
        )
        val newId = offerLetterDao.insert(offer)
        notificationDao.insert(
            NotificationEntity(
                applicantId = enrollment.applicantId,
                title = "Offer Letter Issued ($docId)",
                message = "Your official DevTIQ offer letter for ${enrollment.position} is ready in your portal."
            )
        )
        return Result.success(offer.copy(id = newId))
    }

    suspend fun issueCertificate(adminId: Long, enrollmentId: Long, reissuedFromId: String? = null): Result<CertificateEntity> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        val enrollment = enrollmentDao.findById(enrollmentId)
            ?: return Result.failure(IllegalArgumentException("Enrollment record not found."))
        if (enrollment.completionStatus != EnrollmentStatus.COMPLETED) {
            return Result.failure(IllegalStateException("Certificates can only be issued after the intern is marked Completed."))
        }
        if (reissuedFromId == null && certificateDao.findActiveByEnrollment(enrollmentId) != null) {
            return Result.failure(IllegalStateException("An active certificate already exists for ${enrollment.studentName}."))
        }

        val currentSettings = settingsDao.getSettings() ?: CompanySettingsEntity()
        val year = DocumentIdGenerator.currentYear()
        var seq = certificateDao.count() + 1
        var docId = DocumentIdGenerator.formatDocumentId(currentSettings.certificatePrefix, year, seq)
        while (certificateDao.findByDocumentId(docId) != null) {
            seq++
            docId = DocumentIdGenerator.formatDocumentId(currentSettings.certificatePrefix, year, seq)
        }

        val verifyUrl = "${currentSettings.verificationBaseUrl.trimEnd('/')}?id=$docId"
        val cert = CertificateEntity(
            certificateId = docId,
            applicantId = enrollment.applicantId,
            enrollmentId = enrollment.id,
            studentName = enrollment.studentName,
            position = enrollment.position,
            department = enrollment.department,
            duration = enrollment.duration,
            startDate = enrollment.startDate,
            completionDate = enrollment.completionDate.ifBlank { DocumentIdGenerator.todayFormatted() },
            issueDate = DocumentIdGenerator.todayFormatted(),
            authorizedSignature = currentSettings.authorizedSignature,
            verificationUrl = verifyUrl,
            status = DocumentStatus.ACTIVE,
            reissuedFromId = reissuedFromId
        )
        val newId = certificateDao.insert(cert)
        notificationDao.insert(
            NotificationEntity(
                applicantId = enrollment.applicantId,
                title = "Completion Certificate Issued ($docId)",
                message = "Congratulations! Your verified DevTIQ Completion Certificate is ready."
            )
        )
        return Result.success(cert.copy(id = newId))
    }

    suspend fun revokeOfferLetter(adminId: Long, offerLetterId: String, reason: String): Result<Unit> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        val existing = offerLetterDao.findByDocumentId(offerLetterId)
            ?: return Result.failure(IllegalArgumentException("Offer letter not found."))
        offerLetterDao.update(
            existing.copy(
                status = DocumentStatus.REVOKED,
                revokedReason = InputValidator.sanitizeInput(reason.ifBlank { "Revoked by DevTIQ Administration" }),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun revokeCertificate(adminId: Long, certificateId: String, reason: String): Result<Unit> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        val existing = certificateDao.findByDocumentId(certificateId)
            ?: return Result.failure(IllegalArgumentException("Certificate not found."))
        certificateDao.update(
            existing.copy(
                status = DocumentStatus.REVOKED,
                revokedReason = InputValidator.sanitizeInput(reason.ifBlank { "Revoked by DevTIQ Administration" }),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun reissueOfferLetter(adminId: Long, oldOfferLetterId: String): Result<OfferLetterEntity> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        val old = offerLetterDao.findByDocumentId(oldOfferLetterId)
            ?: return Result.failure(IllegalArgumentException("Original offer letter not found."))
        if (old.status == DocumentStatus.ACTIVE) {
            revokeOfferLetter(adminId, old.offerLetterId, "Superseded by reissued offer letter")
        }
        return issueOfferLetter(adminId, old.enrollmentId, reissuedFromId = old.offerLetterId)
    }

    suspend fun reissueCertificate(adminId: Long, oldCertId: String): Result<CertificateEntity> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        val old = certificateDao.findByDocumentId(oldCertId)
            ?: return Result.failure(IllegalArgumentException("Original certificate not found."))
        if (old.status == DocumentStatus.ACTIVE) {
            revokeCertificate(adminId, old.certificateId, "Superseded by reissued certificate")
        }
        return issueCertificate(adminId, old.enrollmentId, reissuedFromId = old.certificateId)
    }

    suspend fun updateSettings(adminId: Long, updated: CompanySettingsEntity): Result<Unit> {
        if (adminId <= 0L) return Result.failure(SecurityException("Founder authorization required."))
        settingsDao.upsert(updated.copy(id = 1, updatedAt = System.currentTimeMillis()))
        return Result.success(Unit)
    }

    // --- Public Document Verification ---
    suspend fun verifyDocument(rawQuery: String): Result<VerificationOutcome> {
        verificationLimiter.checkAllowed("public_verify").onFailure {
            verificationLimiter.recordFailure("public_verify")
            return Result.failure(it)
        }
        val cleanId = extractDocumentId(rawQuery)
        if (cleanId.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter a Document ID (e.g. DTIQ-OFFER-2026-001) or verification URL."))
        }

        val offer = offerLetterDao.findByDocumentId(cleanId)
        if (offer != null) {
            val outcome = if (offer.status == DocumentStatus.REVOKED) {
                VerificationOutcome.Revoked("Offer Letter", offer.offerLetterId, offer.revokedReason)
            } else {
                VerificationOutcome.Verified(
                    documentType = "Offer Letter",
                    documentId = offer.offerLetterId,
                    studentName = offer.studentName,
                    position = offer.position,
                    department = offer.department,
                    issueDate = offer.issueDate,
                    duration = offer.duration,
                    verificationStatus = "VERIFIED BY DEVTIQ"
                )
            }
            verificationLogDao.insert(
                DocumentVerificationLogEntity(
                    documentId = offer.offerLetterId,
                    documentType = "Offer Letter",
                    resultStatus = if (offer.status == DocumentStatus.REVOKED) "REVOKED" else "VERIFIED"
                )
            )
            return Result.success(outcome)
        }

        val cert = certificateDao.findByDocumentId(cleanId)
        if (cert != null) {
            val outcome = if (cert.status == DocumentStatus.REVOKED) {
                VerificationOutcome.Revoked("Completion Certificate", cert.certificateId, cert.revokedReason)
            } else {
                VerificationOutcome.Verified(
                    documentType = "Completion Certificate",
                    documentId = cert.certificateId,
                    studentName = cert.studentName,
                    position = cert.position,
                    department = cert.department,
                    issueDate = cert.issueDate,
                    duration = cert.duration,
                    verificationStatus = "VERIFIED BY DEVTIQ"
                )
            }
            verificationLogDao.insert(
                DocumentVerificationLogEntity(
                    documentId = cert.certificateId,
                    documentType = "Completion Certificate",
                    resultStatus = if (cert.status == DocumentStatus.REVOKED) "REVOKED" else "VERIFIED"
                )
            )
            return Result.success(outcome)
        }

        verificationLogDao.insert(
            DocumentVerificationLogEntity(
                documentId = cleanId,
                documentType = "Unknown",
                resultStatus = "NOT_FOUND"
            )
        )
        return Result.success(VerificationOutcome.NotFound(cleanId))
    }

    fun extractDocumentId(input: String): String {
        val trimmed = input.trim()
        val idParamIndex = trimmed.indexOf("id=", ignoreCase = true)
        return if (idParamIndex >= 0) {
            trimmed.substring(idParamIndex + 3).substringBefore("&").trim().uppercase()
        } else {
            trimmed.uppercase()
        }
    }

    // --- Contact Us ---
    suspend fun submitContactMessage(
        fullName: String,
        email: String,
        subject: String,
        division: String,
        message: String
    ): Result<Unit> {
        if (fullName.isBlank() || !InputValidator.isValidEmail(email) || subject.isBlank() || message.trim().length < 10) {
            return Result.failure(IllegalArgumentException("Please fill out your name, valid email, subject, and message (10+ characters)."))
        }
        contactDao.insert(
            ContactMessageEntity(
                fullName = InputValidator.sanitizeInput(fullName),
                email = InputValidator.sanitizeInput(email),
                subject = InputValidator.sanitizeInput(subject),
                division = InputValidator.sanitizeInput(division),
                message = InputValidator.sanitizeInput(message)
            )
        )
        return Result.success(Unit)
    }
}
