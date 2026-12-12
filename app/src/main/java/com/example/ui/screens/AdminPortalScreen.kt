package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AdminEntity
import com.example.data.ApplicantEntity
import com.example.data.ApplicationStatus
import com.example.data.CertificateEntity
import com.example.data.CompanySettingsEntity
import com.example.data.DocumentVerificationLogEntity
import com.example.data.InternshipApplicationEntity
import com.example.data.InternshipEnrollmentEntity
import com.example.data.InternshipProgramEntity
import com.example.data.OfferLetterEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.KeyValueLine
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WarningAmber

private enum class AdminSection(val label: String) {
    DASHBOARD("Dashboard"),
    APPLICANTS("Applicants"),
    PROGRAMS("Programs"),
    DOCUMENTS("Docs & QR"),
    SETTINGS("Settings")
}

@Composable
fun AdminPortalScreen(
    adminCount: Int,
    currentAdmin: AdminEntity?,
    applicants: List<ApplicantEntity>,
    programs: List<InternshipProgramEntity>,
    applications: List<InternshipApplicationEntity>,
    enrollments: List<InternshipEnrollmentEntity>,
    offerLetters: List<OfferLetterEntity>,
    certificates: List<CertificateEntity>,
    verificationLogs: List<DocumentVerificationLogEntity>,
    settings: CompanySettingsEntity,
    onInitializeFounder: (String, String, String, String) -> Unit,
    onLoginAdmin: (String, String) -> Unit,
    onLogoutAdmin: () -> Unit,
    onUpdateApplicationStatus: (Long, String, String) -> Unit,
    onSaveProgram: (Long?, String, String, String, String, String, String, String, String, String, String, String, Boolean, () -> Unit) -> Unit,
    onToggleProgramActive: (InternshipProgramEntity) -> Unit,
    onMarkEnrollmentCompleted: (Long, String) -> Unit,
    onIssueOfferLetter: (Long) -> Unit,
    onIssueCertificate: (Long) -> Unit,
    onRevokeOffer: (String, String) -> Unit,
    onRevokeCert: (String, String) -> Unit,
    onReissueOffer: (String) -> Unit,
    onReissueCert: (String) -> Unit,
    onExportOfferPdf: (OfferLetterEntity) -> Unit,
    onExportCertPdf: (CertificateEntity) -> Unit,
    onSaveSettings: (CompanySettingsEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentAdmin == null) {
        AdminAuthGate(
            needsSetup = adminCount == 0,
            onInitializeFounder = onInitializeFounder,
            onLoginAdmin = onLoginAdmin,
            modifier = modifier
        )
    } else {
        var section by rememberSaveable { mutableStateOf(AdminSection.DASHBOARD) }
        var searchQuery by rememberSaveable { mutableStateOf("") }
        var editingProgram by remember { mutableStateOf<InternshipProgramEntity?>(null) }
        var showCreateProgram by remember { mutableStateOf(false) }

        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("FOUNDER ADMIN CONSOLE", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                            Text(currentAdmin.fullName, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                            Text(currentAdmin.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        IconButton(onClick = onLogoutAdmin, modifier = Modifier.testTag("admin_logout_btn")) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Lock Admin Session", tint = ElectricBlue)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminSection.entries.forEach { tab ->
                            FilterChip(
                                selected = section == tab,
                                onClick = { section = tab },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            when (section) {
                AdminSection.DASHBOARD -> {
                    item {
                        Column(
                            modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                MetricTile("Registered Applicants", applicants.size.toString(), ElectricBlue, Modifier.weight(1f))
                                MetricTile("Applications", applications.size.toString(), NeonCyan, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                val selectedCount = applications.count { it.status == ApplicationStatus.SELECTED }
                                val pendingCount = applications.count { it.status == ApplicationStatus.SUBMITTED || it.status == ApplicationStatus.UNDER_REVIEW }
                                MetricTile("Selected", selectedCount.toString(), VerifiedGreen, Modifier.weight(1f))
                                MetricTile("Pending Review", pendingCount.toString(), WarningAmber, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                MetricTile("Offer Letters", offerLetters.size.toString(), ElectricBlue, Modifier.weight(1f))
                                MetricTile("Certificates", certificates.size.toString(), VerifiedGreen, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                val verifiedCount = verificationLogs.count { it.resultStatus == "VERIFIED" }
                                MetricTile("Verified Checks", verifiedCount.toString(), NeonCyan, Modifier.weight(1f))
                                MetricTile("Active Programs", programs.count { it.isActive }.toString(), ElectricBlue, Modifier.weight(1f))
                            }
                        }
                    }
                }

                AdminSection.APPLICANTS -> {
                    item {
                        GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                            SectionHeader(
                                eyebrow = "Applicant Management",
                                title = "Review Applications & Interns",
                                subtitle = "Search applicants, update review statuses, and enroll selected interns."
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                label = { Text("Search by student name, email, or program") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("admin_search_applicants")
                            )
                        }
                    }
                    val filteredApps = applications.filter {
                        searchQuery.isBlank() ||
                            it.fullName.contains(searchQuery, ignoreCase = true) ||
                            it.email.contains(searchQuery, ignoreCase = true) ||
                            it.programTitle.contains(searchQuery, ignoreCase = true)
                    }
                    if (filteredApps.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                                Text("No matching applications found.", color = TextSecondary)
                            }
                        }
                    } else {
                        items(filteredApps, key = { it.id }) { app ->
                            var noteInput by remember(app.id, app.adminNotes) { mutableStateOf(app.adminNotes) }
                            GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(app.fullName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                    StatusPill(app.status)
                                }
                                Spacer(Modifier.height(4.dp))
                                KeyValueLine("Email", app.email)
                                KeyValueLine("University", "${app.university} (${app.country})")
                                KeyValueLine("Program", app.programTitle)
                                KeyValueLine("Skills", app.skills)
                                KeyValueLine("Resume", app.resumeFileName)
                                KeyValueLine("Motivation", app.motivation)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = noteInput,
                                    onValueChange = { noteInput = it },
                                    label = { Text("Internal Admin Notes") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ApplicationStatus.all.forEach { st ->
                                        FilterChip(
                                            selected = app.status == st,
                                            onClick = { onUpdateApplicationStatus(app.id, st, noteInput) },
                                            label = { Text(st) },
                                            modifier = Modifier.testTag("status_${app.id}_$st")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.PROGRAMS -> {
                    item {
                        GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                SectionHeader(
                                    eyebrow = "Internship Catalog",
                                    title = "Manage Programs",
                                    modifier = Modifier.weight(1f)
                                )
                                GradientPrimaryButton(
                                    text = "New",
                                    icon = Icons.Default.Add,
                                    onClick = { showCreateProgram = true },
                                    testTag = "admin_new_program_btn"
                                )
                            }
                        }
                    }
                    items(programs, key = { it.id }) { prog ->
                        GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(prog.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary, modifier = Modifier.weight(1f))
                                StatusPill(if (prog.isActive) "Active" else "Inactive")
                            }
                            Spacer(Modifier.height(4.dp))
                            KeyValueLine("Code", prog.code)
                            KeyValueLine("Department", prog.department)
                            KeyValueLine("Deadline", prog.applicationDeadline)
                            KeyValueLine("Dates", "${prog.startDate} → ${prog.endDate}")
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { editingProgram = prog }, modifier = Modifier.weight(1f)) {
                                    Text("Edit")
                                }
                                GlassOutlinedButton(
                                    text = if (prog.isActive) "Deactivate" else "Activate",
                                    onClick = { onToggleProgramActive(prog) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                AdminSection.DOCUMENTS -> {
                    AdminDocumentsSectionItems(
                        enrollments = enrollments,
                        offerLetters = offerLetters,
                        certificates = certificates,
                        verificationLogs = verificationLogs,
                        onMarkCompleted = onMarkEnrollmentCompleted,
                        onIssueOffer = onIssueOfferLetter,
                        onIssueCert = onIssueCertificate,
                        onRevokeOffer = onRevokeOffer,
                        onRevokeCert = onRevokeCert,
                        onReissueOffer = onReissueOffer,
                        onReissueCert = onReissueCert,
                        onExportOfferPdf = onExportOfferPdf,
                        onExportCertPdf = onExportCertPdf
                    )
                }

                AdminSection.SETTINGS -> {
                    item {
                        AdminSettingsCard(settings = settings, onSaveSettings = onSaveSettings)
                    }
                }
            }
        }

        if (showCreateProgram || editingProgram != null) {
            ProgramEditorDialog(
                existing = editingProgram,
                onDismiss = {
                    showCreateProgram = false
                    editingProgram = null
                },
                onSave = { code, title, dept, dur, mode, desc, skills, stipend, deadline, start, end, active ->
                    onSaveProgram(
                        editingProgram?.id, code, title, dept, dur, mode, desc, skills, stipend,
                        deadline, start, end, active
                    ) {
                        showCreateProgram = false
                        editingProgram = null
                    }
                }
            )
        }
    }
}

@Composable
private fun AdminAuthGate(
    needsSetup: Boolean,
    onInitializeFounder: (String, String, String, String) -> Unit,
    onLoginAdmin: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var founderName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            GlassCard(modifier = Modifier.widthIn(max = 560.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (needsSetup) Icons.Default.AdminPanelSettings else Icons.Default.Lock,
                        contentDescription = null,
                        tint = ElectricBlue
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (needsSetup) "FOUNDER INITIALIZATION" else "FOUNDER-ONLY ADMIN PORTAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlue
                    )
                }
                Spacer(Modifier.height(8.dp))
                SectionHeader(
                    eyebrow = if (needsSetup) "First-Time Security Setup" else "Restricted Access",
                    title = if (needsSetup) "Configure Founder Admin Account" else "Founder Sign In",
                    subtitle = if (needsSetup) {
                        "Public admin registration is disabled. Initialize the sole founder credentials securely."
                    } else {
                        "Only the configured founder email and password may access DevTIQ administration."
                    }
                )
                Spacer(Modifier.height(12.dp))
                if (needsSetup) {
                    OutlinedTextField(
                        value = founderName,
                        onValueChange = { founderName = it },
                        label = { Text("Founder Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_setup_name")
                    )
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Founder Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_email_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = "Toggle password")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("admin_password_input")
                )
                if (needsSetup) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_setup_confirm")
                    )
                }
                Spacer(Modifier.height(14.dp))
                GradientPrimaryButton(
                    text = if (needsSetup) "Initialize Founder Account" else "Authenticate Founder",
                    onClick = {
                        if (needsSetup) {
                            onInitializeFounder(founderName, email, password, confirmPassword)
                        } else {
                            onLoginAdmin(email, password)
                        }
                    },
                    testTag = "admin_auth_submit_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ProgramEditorDialog(
    existing: InternshipProgramEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String, String, String, Boolean) -> Unit
) {
    var code by remember { mutableStateOf(existing?.code ?: "") }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var dept by remember { mutableStateOf(existing?.department ?: "") }
    var duration by remember { mutableStateOf(existing?.duration ?: "12 Weeks") }
    var mode by remember { mutableStateOf(existing?.locationMode ?: "Remote / Global") }
    var desc by remember { mutableStateOf(existing?.description ?: "") }
    var skills by remember { mutableStateOf(existing?.skillsRequired ?: "") }
    var stipend by remember { mutableStateOf(existing?.stipendInfo ?: "Merit Stipend") }
    var deadline by remember { mutableStateOf(existing?.applicationDeadline ?: "2026-09-30") }
    var start by remember { mutableStateOf(existing?.startDate ?: "2026-10-15") }
    var end by remember { mutableStateOf(existing?.endDate ?: "2027-01-10") }
    var active by remember { mutableStateOf(existing?.isActive ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Create Internship Program" else "Edit Program") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(380.dp)) {
                item {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Program Code") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Position Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mode, onValueChange = { mode = it }, label = { Text("Mode") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Required Skills") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = stipend, onValueChange = { stipend = it }, label = { Text("Stipend Info") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Application Deadline (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = active, onCheckedChange = { active = it })
                        Text("Active Program")
                    }
                }
            }
        },
        confirmButton = {
            GradientPrimaryButton(
                text = "Save Program",
                onClick = { onSave(code, title, dept, duration, mode, desc, skills, stipend, deadline, start, end, active) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
