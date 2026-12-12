package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminEntity
import com.example.data.ApplicantEntity
import com.example.data.CertificateEntity
import com.example.data.CompanySettingsEntity
import com.example.data.ContactMessageEntity
import com.example.data.DevTiqDatabase
import com.example.data.DevTiqRepository
import com.example.data.DocumentVerificationLogEntity
import com.example.data.InternshipApplicationEntity
import com.example.data.InternshipEnrollmentEntity
import com.example.data.InternshipProgramEntity
import com.example.data.NotificationEntity
import com.example.data.OfferLetterEntity
import com.example.data.VerificationOutcome
import com.example.util.PdfDocumentGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class UiBanner(
    val message: String,
    val isError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class DevTiqViewModel(application: Application) : AndroidViewModel(application) {
    private val db = DevTiqDatabase.getInstance(application)
    private val repo = DevTiqRepository(application, db)

    private val _currentApplicantId = MutableStateFlow<Long?>(null)
    val currentApplicantId: StateFlow<Long?> = _currentApplicantId.asStateFlow()

    private val _currentAdmin = MutableStateFlow<AdminEntity?>(null)
    val currentAdmin: StateFlow<AdminEntity?> = _currentAdmin.asStateFlow()

    private val _banner = MutableStateFlow<UiBanner?>(null)
    val banner: StateFlow<UiBanner?> = _banner.asStateFlow()

    private val _verificationQuery = MutableStateFlow("")
    val verificationQuery: StateFlow<String> = _verificationQuery.asStateFlow()

    private val _verificationResult = MutableStateFlow<VerificationOutcome?>(null)
    val verificationResult: StateFlow<VerificationOutcome?> = _verificationResult.asStateFlow()

    private val _pendingResetCodePreview = MutableStateFlow<String?>(null)
    val pendingResetCodePreview: StateFlow<String?> = _pendingResetCodePreview.asStateFlow()

    val adminCount: StateFlow<Int> = repo.adminCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val settings: StateFlow<CompanySettingsEntity> = repo.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CompanySettingsEntity())

    val activePrograms: StateFlow<List<InternshipProgramEntity>> = repo.activePrograms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPrograms: StateFlow<List<InternshipProgramEntity>> = repo.allPrograms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allApplicants: StateFlow<List<ApplicantEntity>> = repo.allApplicants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allApplications: StateFlow<List<InternshipApplicationEntity>> = repo.allApplications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEnrollments: StateFlow<List<InternshipEnrollmentEntity>> = repo.allEnrollments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOfferLetters: StateFlow<List<OfferLetterEntity>> = repo.allOfferLetters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCertificates: StateFlow<List<CertificateEntity>> = repo.allCertificates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val verificationLogs: StateFlow<List<DocumentVerificationLogEntity>> = repo.verificationLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contactMessages: StateFlow<List<ContactMessageEntity>> = repo.contactMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentApplicant: StateFlow<ApplicantEntity?> = _currentApplicantId
        .flatMapLatest { id -> if (id != null) repo.observeApplicant(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val applicantApplications: StateFlow<List<InternshipApplicationEntity>> = _currentApplicantId
        .flatMapLatest { id -> if (id != null) repo.observeApplicantApplications(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applicantEnrollments: StateFlow<List<InternshipEnrollmentEntity>> = _currentApplicantId
        .flatMapLatest { id -> if (id != null) repo.observeApplicantEnrollments(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applicantOffers: StateFlow<List<OfferLetterEntity>> = _currentApplicantId
        .flatMapLatest { id -> if (id != null) repo.observeApplicantOffers(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applicantCertificates: StateFlow<List<CertificateEntity>> = _currentApplicantId
        .flatMapLatest { id -> if (id != null) repo.observeApplicantCertificates(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applicantNotifications: StateFlow<List<NotificationEntity>> = _currentApplicantId
        .flatMapLatest { id -> if (id != null) repo.observeApplicantNotifications(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repo.ensureInitialCatalogAndSettings()
            val rememberedId = repo.getRememberedApplicantId()
            if (rememberedId != null) {
                _currentApplicantId.value = rememberedId
            }
        }
    }

    fun clearBanner() {
        _banner.value = null
    }

    private fun showBanner(message: String, isError: Boolean = false) {
        _banner.value = UiBanner(message, isError)
    }

    // --- Applicant Auth & Portal ---
    fun registerApplicant(
        fullName: String,
        email: String,
        mobileNumber: String,
        password: String,
        confirmPassword: String,
        country: String,
        university: String,
        educationLevel: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repo.registerApplicant(
                fullName, email, mobileNumber, password, confirmPassword, country, university, educationLevel
            ).onSuccess {
                showBanner("Account created for ${it.fullName}. Please sign in.")
                onSuccess()
            }.onFailure {
                showBanner(it.message ?: "Registration failed.", isError = true)
            }
        }
    }

    fun loginApplicant(email: String, password: String, rememberMe: Boolean) {
        viewModelScope.launch {
            repo.loginApplicant(email, password, rememberMe).onSuccess { applicant ->
                _currentApplicantId.value = applicant.id
                showBanner("Welcome back, ${applicant.fullName}.")
            }.onFailure {
                showBanner(it.message ?: "Sign-in failed.", isError = true)
            }
        }
    }

    fun logoutApplicant() {
        viewModelScope.launch {
            repo.saveRememberedApplicant(null, false)
            _currentApplicantId.value = null
            showBanner("Signed out from Applicant Portal.")
        }
    }

    fun requestPasswordReset(email: String) {
        viewModelScope.launch {
            repo.requestPasswordReset(email).onSuccess { code ->
                _pendingResetCodePreview.value = code
                showBanner("Reset code issued (in-app demo code: $code). Valid for 15 minutes.")
            }.onFailure {
                showBanner(it.message ?: "Could not issue reset code.", isError = true)
            }
        }
    }

    fun completePasswordReset(email: String, code: String, newPassword: String, confirmPassword: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.completePasswordReset(email, code, newPassword, confirmPassword).onSuccess {
                _pendingResetCodePreview.value = null
                showBanner("Password updated successfully. You may now sign in.")
                onDone()
            }.onFailure {
                showBanner(it.message ?: "Reset failed.", isError = true)
            }
        }
    }

    fun updateApplicantProfile(
        fullName: String,
        mobileNumber: String,
        country: String,
        university: String,
        educationLevel: String
    ) {
        val id = _currentApplicantId.value ?: return
        viewModelScope.launch {
            repo.updateApplicantProfile(id, fullName, mobileNumber, country, university, educationLevel)
                .onSuccess { showBanner("Profile updated.") }
                .onFailure { showBanner(it.message ?: "Update failed.", isError = true) }
        }
    }

    fun submitApplication(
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
        resumeUri: String,
        onSubmitted: () -> Unit
    ) {
        val applicantId = _currentApplicantId.value
        if (applicantId == null) {
            showBanner("Please sign in as an applicant before applying.", isError = true)
            return
        }
        viewModelScope.launch {
            repo.submitApplication(
                applicantId, programId, fullName, email, phone, country, university, educationLevel,
                skills, motivation, resumeFileName, resumeUri
            ).onSuccess {
                showBanner("Application submitted successfully!")
                onSubmitted()
            }.onFailure {
                showBanner(it.message ?: "Application failed.", isError = true)
            }
        }
    }

    fun markNotificationsRead() {
        val id = _currentApplicantId.value ?: return
        viewModelScope.launch { repo.markNotificationsRead(id) }
    }

    // --- Founder Admin Setup & Actions ---
    fun initializeFounderAdmin(founderName: String, email: String, password: String, confirmPassword: String) {
        viewModelScope.launch {
            repo.initializeFounderAdmin(founderName, email, password, confirmPassword)
                .onSuccess { admin ->
                    _currentAdmin.value = admin
                    showBanner("Founder admin account initialized.")
                }
                .onFailure { showBanner(it.message ?: "Setup failed.", isError = true) }
        }
    }

    fun loginAdmin(email: String, password: String) {
        viewModelScope.launch {
            repo.loginAdmin(email, password)
                .onSuccess { admin ->
                    _currentAdmin.value = admin
                    showBanner("Founder session authenticated.")
                }
                .onFailure { showBanner(it.message ?: "Admin authentication failed.", isError = true) }
        }
    }

    fun logoutAdmin() {
        _currentAdmin.value = null
        showBanner("Admin session locked.")
    }

    fun updateApplicationStatus(applicationId: Long, newStatus: String, notes: String) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.updateApplicationStatus(adminId, applicationId, newStatus, notes)
                .onSuccess { showBanner("Application updated to $newStatus.") }
                .onFailure { showBanner(it.message ?: "Status update failed.", isError = true) }
        }
    }

    fun saveProgram(
        existingId: Long?,
        code: String,
        title: String,
        department: String,
        duration: String,
        locationMode: String,
        description: String,
        skillsRequired: String,
        stipendInfo: String,
        deadline: String,
        startDate: String,
        endDate: String,
        isActive: Boolean,
        onDone: () -> Unit
    ) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.saveProgram(
                adminId, existingId, code, title, department, duration, locationMode,
                description, skillsRequired, stipendInfo, deadline, startDate, endDate, isActive
            ).onSuccess {
                showBanner("Program saved.")
                onDone()
            }.onFailure { showBanner(it.message ?: "Save failed.", isError = true) }
        }
    }

    fun toggleProgramActive(program: InternshipProgramEntity) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.toggleProgramActive(adminId, program)
                .onSuccess { showBanner("${program.title} status updated.") }
                .onFailure { showBanner(it.message ?: "Failed.", isError = true) }
        }
    }

    fun markEnrollmentCompleted(enrollmentId: Long, completionDate: String) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.markEnrollmentCompleted(adminId, enrollmentId, completionDate)
                .onSuccess { showBanner("Intern marked as Completed.") }
                .onFailure { showBanner(it.message ?: "Update failed.", isError = true) }
        }
    }

    fun issueOfferLetter(enrollmentId: Long) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.issueOfferLetter(adminId, enrollmentId)
                .onSuccess { showBanner("Offer letter ${it.offerLetterId} generated with QR code.") }
                .onFailure { showBanner(it.message ?: "Could not generate offer letter.", isError = true) }
        }
    }

    fun issueCertificate(enrollmentId: Long) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.issueCertificate(adminId, enrollmentId)
                .onSuccess { showBanner("Certificate ${it.certificateId} generated with QR code.") }
                .onFailure { showBanner(it.message ?: "Could not generate certificate.", isError = true) }
        }
    }

    fun revokeOfferLetter(docId: String, reason: String) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.revokeOfferLetter(adminId, docId, reason)
                .onSuccess { showBanner("Offer letter $docId revoked.") }
                .onFailure { showBanner(it.message ?: "Revoke failed.", isError = true) }
        }
    }

    fun revokeCertificate(docId: String, reason: String) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.revokeCertificate(adminId, docId, reason)
                .onSuccess { showBanner("Certificate $docId revoked.") }
                .onFailure { showBanner(it.message ?: "Revoke failed.", isError = true) }
        }
    }

    fun reissueOfferLetter(oldDocId: String) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.reissueOfferLetter(adminId, oldDocId)
                .onSuccess { showBanner("Reissued as ${it.offerLetterId}.") }
                .onFailure { showBanner(it.message ?: "Reissue failed.", isError = true) }
        }
    }

    fun reissueCertificate(oldDocId: String) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.reissueCertificate(adminId, oldDocId)
                .onSuccess { showBanner("Reissued as ${it.certificateId}.") }
                .onFailure { showBanner(it.message ?: "Reissue failed.", isError = true) }
        }
    }

    fun saveSettings(updated: CompanySettingsEntity) {
        val adminId = _currentAdmin.value?.id ?: return
        viewModelScope.launch {
            repo.updateSettings(adminId, updated)
                .onSuccess { showBanner("Admin settings saved.") }
                .onFailure { showBanner(it.message ?: "Settings update failed.", isError = true) }
        }
    }

    // --- PDF Export ---
    fun exportOfferLetterPdf(offer: OfferLetterEntity) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val currentSettings = settings.value
            val fileResult = withContext(Dispatchers.IO) {
                runCatching { PdfDocumentGenerator.generateOfferLetterPdf(ctx, offer, currentSettings) }
            }
            fileResult.onSuccess { file ->
                shareOrOpenPdf(file, "DevTIQ Offer Letter ${offer.offerLetterId}")
            }.onFailure {
                showBanner("PDF generation failed: ${it.message}", isError = true)
            }
        }
    }

    fun exportCertificatePdf(cert: CertificateEntity) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val currentSettings = settings.value
            val fileResult = withContext(Dispatchers.IO) {
                runCatching { PdfDocumentGenerator.generateCertificatePdf(ctx, cert, currentSettings) }
            }
            fileResult.onSuccess { file ->
                shareOrOpenPdf(file, "DevTIQ Certificate ${cert.certificateId}")
            }.onFailure {
                showBanner("PDF generation failed: ${it.message}", isError = true)
            }
        }
    }

    private fun shareOrOpenPdf(file: File, title: String) {
        val ctx = getApplication<Application>()
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(viewIntent, title).apply {
            putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(shareIntent))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            ctx.startActivity(chooser)
            showBanner("PDF generated: ${file.name}")
        }.onFailure {
            showBanner("PDF saved at ${file.name}.", isError = false)
        }
    }

    // --- Public Verification ---
    fun updateVerificationQuery(query: String) {
        _verificationQuery.value = query
    }

    fun verifyDocument(query: String = _verificationQuery.value) {
        _verificationQuery.value = query
        viewModelScope.launch {
            repo.verifyDocument(query)
                .onSuccess { _verificationResult.value = it }
                .onFailure { showBanner(it.message ?: "Verification error.", isError = true) }
        }
    }

    // --- Contact Us ---
    fun submitContactMessage(fullName: String, email: String, subject: String, division: String, message: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.submitContactMessage(fullName, email, subject, division, message)
                .onSuccess {
                    showBanner("Message received by DevTIQ. Thank you!")
                    onDone()
                }
                .onFailure { showBanner(it.message ?: "Could not send message.", isError = true) }
        }
    }
}
