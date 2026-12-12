package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.ApplicantEntity
import com.example.data.CertificateEntity
import com.example.data.InternshipApplicationEntity
import com.example.data.InternshipEnrollmentEntity
import com.example.data.NotificationEntity
import com.example.data.OfferLetterEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.KeyValueLine
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.QrCodeGenerator

private enum class ApplicantAuthMode { LOGIN, REGISTER, FORGOT }
private enum class ApplicantTab(val label: String) {
    OVERVIEW("Overview"),
    DOCUMENTS("Offer & Certs"),
    NOTIFICATIONS("Alerts"),
    PROFILE("Profile")
}

@Composable
fun ApplicantPortalScreen(
    currentApplicant: ApplicantEntity?,
    applications: List<InternshipApplicationEntity>,
    enrollments: List<InternshipEnrollmentEntity>,
    offers: List<OfferLetterEntity>,
    certificates: List<CertificateEntity>,
    notifications: List<NotificationEntity>,
    pendingResetCode: String?,
    onRegister: (String, String, String, String, String, String, String, String, () -> Unit) -> Unit,
    onLogin: (String, String, Boolean) -> Unit,
    onLogout: () -> Unit,
    onRequestPasswordReset: (String) -> Unit,
    onCompletePasswordReset: (String, String, String, String, () -> Unit) -> Unit,
    onUpdateProfile: (String, String, String, String, String) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onExportOfferPdf: (OfferLetterEntity) -> Unit,
    onExportCertPdf: (CertificateEntity) -> Unit,
    onExplorePrograms: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentApplicant == null) {
        ApplicantAuthContent(
            pendingResetCode = pendingResetCode,
            onRegister = onRegister,
            onLogin = onLogin,
            onRequestPasswordReset = onRequestPasswordReset,
            onCompletePasswordReset = onCompletePasswordReset,
            modifier = modifier
        )
    } else {
        ApplicantDashboardContent(
            applicant = currentApplicant,
            applications = applications,
            enrollments = enrollments,
            offers = offers,
            certificates = certificates,
            notifications = notifications,
            onLogout = onLogout,
            onUpdateProfile = onUpdateProfile,
            onMarkNotificationsRead = onMarkNotificationsRead,
            onExportOfferPdf = onExportOfferPdf,
            onExportCertPdf = onExportCertPdf,
            onExplorePrograms = onExplorePrograms,
            modifier = modifier
        )
    }
}

@Composable
private fun ApplicantAuthContent(
    pendingResetCode: String?,
    onRegister: (String, String, String, String, String, String, String, String, () -> Unit) -> Unit,
    onLogin: (String, String, Boolean) -> Unit,
    onRequestPasswordReset: (String) -> Unit,
    onCompletePasswordReset: (String, String, String, String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by rememberSaveable { mutableStateOf(ApplicantAuthMode.LOGIN) }
    var loginEmail by rememberSaveable { mutableStateOf("") }
    var loginPassword by rememberSaveable { mutableStateOf("") }
    var showLoginPassword by rememberSaveable { mutableStateOf(false) }
    var rememberMe by rememberSaveable { mutableStateOf(true) }

    var fullName by rememberSaveable { mutableStateOf("") }
    var regEmail by rememberSaveable { mutableStateOf("") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var regPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showRegPassword by rememberSaveable { mutableStateOf(false) }
    var country by rememberSaveable { mutableStateOf("") }
    var university by rememberSaveable { mutableStateOf("") }
    var education by rememberSaveable { mutableStateOf("Undergraduate") }

    var resetEmail by rememberSaveable { mutableStateOf("") }
    var resetCode by rememberSaveable { mutableStateOf("") }
    var resetPass by rememberSaveable { mutableStateOf("") }
    var resetConfirm by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = mode == ApplicantAuthMode.LOGIN,
                    onClick = { mode = ApplicantAuthMode.LOGIN },
                    label = { Text("Applicant Sign In") },
                    modifier = Modifier.testTag("applicant_mode_login")
                )
                FilterChip(
                    selected = mode == ApplicantAuthMode.REGISTER,
                    onClick = { mode = ApplicantAuthMode.REGISTER },
                    label = { Text("Register") },
                    modifier = Modifier.testTag("applicant_mode_register")
                )
                FilterChip(
                    selected = mode == ApplicantAuthMode.FORGOT,
                    onClick = { mode = ApplicantAuthMode.FORGOT },
                    label = { Text("Reset Password") },
                    modifier = Modifier.testTag("applicant_mode_forgot")
                )
            }
        }

        item {
            when (mode) {
                ApplicantAuthMode.LOGIN -> {
                    GlassCard(modifier = Modifier.widthIn(max = 720.dp)) {
                        SectionHeader(
                            eyebrow = "Applicant Portal",
                            title = "Sign In to DevTIQ",
                            subtitle = "Track applications, view offer letters, and download completion certificates."
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = loginEmail,
                            onValueChange = { loginEmail = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("applicant_login_email")
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                                    Icon(
                                        imageVector = if (showLoginPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showLoginPassword) "Hide password" else "Show password"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("applicant_login_password")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it })
                                Text("Remember me", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            TextButton(onClick = { mode = ApplicantAuthMode.FORGOT }) {
                                Text("Forgot password?")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        GradientPrimaryButton(
                            text = "Sign In",
                            onClick = { onLogin(loginEmail, loginPassword, rememberMe) },
                            testTag = "applicant_login_btn",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                ApplicantAuthMode.REGISTER -> {
                    GlassCard(modifier = Modifier.widthIn(max = 720.dp)) {
                        SectionHeader(
                            eyebrow = "New Applicant Onboarding",
                            title = "Welcome to DevTIQ Global Internships!",
                            subtitle = "Your journey towards practical experience, professional growth, and global opportunities starts here. Create your account to explore internship opportunities and manage your applications."
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_name"))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = regEmail, onValueChange = { regEmail = it }, label = { Text("Email Address") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_email"))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_mobile"))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = { regPassword = it },
                            label = { Text("Password (8+ chars, upper/lower/digit)") },
                            singleLine = true,
                            visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showRegPassword = !showRegPassword }) {
                                    Icon(if (showRegPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = "Toggle password")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("reg_password")
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm Password") },
                            singleLine = true,
                            visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().testTag("reg_confirm_password")
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_country"))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = university, onValueChange = { university = it }, label = { Text("University / Institution") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_university"))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = education, onValueChange = { education = it }, label = { Text("Education Level") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_education"))
                        Spacer(Modifier.height(14.dp))
                        GradientPrimaryButton(
                            text = "Create Applicant Account",
                            onClick = {
                                onRegister(fullName, regEmail, mobile, regPassword, confirmPassword, country, university, education) {
                                    loginEmail = regEmail
                                    mode = ApplicantAuthMode.LOGIN
                                }
                            },
                            testTag = "reg_submit_btn",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                ApplicantAuthMode.FORGOT -> {
                    GlassCard(modifier = Modifier.widthIn(max = 720.dp)) {
                        SectionHeader(
                            eyebrow = "Account Recovery",
                            title = "Reset Applicant Password"
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = resetEmail, onValueChange = { resetEmail = it }, label = { Text("Registered Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        GlassOutlinedButton(
                            text = "Request 6-Digit Reset Code",
                            onClick = { onRequestPasswordReset(resetEmail) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!pendingResetCode.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text("Issued Reset Code: $pendingResetCode", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = resetCode, onValueChange = { resetCode = it }, label = { Text("6-Digit Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = resetPass, onValueChange = { resetPass = it }, label = { Text("New Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = resetConfirm, onValueChange = { resetConfirm = it }, label = { Text("Confirm New Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                        GradientPrimaryButton(
                            text = "Update Password",
                            onClick = {
                                onCompletePasswordReset(resetEmail, resetCode, resetPass, resetConfirm) {
                                    mode = ApplicantAuthMode.LOGIN
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicantDashboardContent(
    applicant: ApplicantEntity,
    applications: List<InternshipApplicationEntity>,
    enrollments: List<InternshipEnrollmentEntity>,
    offers: List<OfferLetterEntity>,
    certificates: List<CertificateEntity>,
    notifications: List<NotificationEntity>,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String, String, String, String) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onExportOfferPdf: (OfferLetterEntity) -> Unit,
    onExportCertPdf: (CertificateEntity) -> Unit,
    onExplorePrograms: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableStateOf(ApplicantTab.OVERVIEW) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("APPLICANT DASHBOARD", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        Text("Welcome, ${applicant.fullName}", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        Text("${applicant.university} · ${applicant.country}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("applicant_logout_btn")) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = ElectricBlue)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ApplicantTab.entries.forEach { tab ->
                        val unreadCount = if (tab == ApplicantTab.NOTIFICATIONS) notifications.count { !it.isRead } else 0
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = {
                                activeTab = tab
                                if (tab == ApplicantTab.NOTIFICATIONS) onMarkNotificationsRead()
                            },
                            label = {
                                Text(if (unreadCount > 0) "${tab.label} ($unreadCount)" else tab.label)
                            }
                        )
                    }
                }
            }
        }

        when (activeTab) {
            ApplicantTab.OVERVIEW -> {
                item {
                    GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                        SectionHeader(
                            eyebrow = "Applications",
                            title = "Submitted Applications (${applications.size})"
                        )
                        Spacer(Modifier.height(8.dp))
                        if (applications.isEmpty()) {
                            Text("You have not submitted an internship application yet.", color = TextSecondary)
                            Spacer(Modifier.height(10.dp))
                            GradientPrimaryButton(text = "Browse Open Programs", onClick = onExplorePrograms)
                        }
                    }
                }
                items(applications, key = { it.id }) { app ->
                    GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(app.programTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                            StatusPill(app.status)
                        }
                        Spacer(Modifier.height(6.dp))
                        KeyValueLine("Resume", app.resumeFileName)
                        KeyValueLine("Skills", app.skills)
                        if (app.adminNotes.isNotBlank()) {
                            KeyValueLine("Review Note", app.adminNotes)
                        }
                    }
                }
                if (enrollments.isNotEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                            SectionHeader(eyebrow = "Active Cohorts", title = "My Internship Details")
                            Spacer(Modifier.height(8.dp))
                            enrollments.forEach { enr ->
                                KeyValueLine("Internship ID", enr.internshipCode)
                                KeyValueLine("Position", enr.position)
                                KeyValueLine("Schedule", "${enr.startDate} → ${enr.endDate}")
                                KeyValueLine("Status", enr.completionStatus)
                            }
                        }
                    }
                }
            }

            ApplicantTab.DOCUMENTS -> {
                if (offers.isEmpty() && certificates.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                            Text("No offer letters or certificates have been issued to your account yet.", color = TextSecondary)
                        }
                    }
                }
                items(offers, key = { "offer_${it.id}" }) { offer ->
                    val qr: Bitmap = remember(offer.verificationUrl) {
                        QrCodeGenerator.generateQrBitmap(offer.verificationUrl, 220)
                    }
                    GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("OFFER LETTER", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                            StatusPill(offer.status)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(offer.offerLetterId, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        KeyValueLine("Position", offer.position)
                        KeyValueLine("Department", offer.department)
                        KeyValueLine("Duration", offer.duration)
                        KeyValueLine("Issue Date", offer.issueDate)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(bitmap = qr.asImageBitmap(), contentDescription = "Offer QR Code", modifier = Modifier.size(92.dp))
                            GradientPrimaryButton(
                                text = "Download PDF",
                                icon = Icons.Default.Download,
                                onClick = { onExportOfferPdf(offer) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                items(certificates, key = { "cert_${it.id}" }) { cert ->
                    val qr: Bitmap = remember(cert.verificationUrl) {
                        QrCodeGenerator.generateQrBitmap(cert.verificationUrl, 220)
                    }
                    GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("COMPLETION CERTIFICATE", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                            StatusPill(cert.status)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(cert.certificateId, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        KeyValueLine("Position", cert.position)
                        KeyValueLine("Completion Date", cert.completionDate)
                        KeyValueLine("Issue Date", cert.issueDate)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(bitmap = qr.asImageBitmap(), contentDescription = "Certificate QR Code", modifier = Modifier.size(92.dp))
                            GradientPrimaryButton(
                                text = "Download PDF",
                                icon = Icons.Default.Download,
                                onClick = { onExportCertPdf(cert) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            ApplicantTab.NOTIFICATIONS -> {
                items(notifications, key = { it.id }) { note ->
                    GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = ElectricBlue)
                            Spacer(Modifier.width(8.dp))
                            Text(note.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(note.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }

            ApplicantTab.PROFILE -> {
                item {
                    var pName by remember(applicant.id) { mutableStateOf(applicant.fullName) }
                    var pPhone by remember(applicant.id) { mutableStateOf(applicant.mobileNumber) }
                    var pCountry by remember(applicant.id) { mutableStateOf(applicant.country) }
                    var pUni by remember(applicant.id) { mutableStateOf(applicant.university) }
                    var pEdu by remember(applicant.id) { mutableStateOf(applicant.educationLevel) }

                    GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = ElectricBlue)
                            Spacer(Modifier.width(8.dp))
                            Text("Profile Settings", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = pPhone, onValueChange = { pPhone = it }, label = { Text("Mobile Number") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = pCountry, onValueChange = { pCountry = it }, label = { Text("Country") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = pUni, onValueChange = { pUni = it }, label = { Text("University") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = pEdu, onValueChange = { pEdu = it }, label = { Text("Education Level") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                        GradientPrimaryButton(
                            text = "Save Profile",
                            onClick = { onUpdateProfile(pName, pPhone, pCountry, pUni, pEdu) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
