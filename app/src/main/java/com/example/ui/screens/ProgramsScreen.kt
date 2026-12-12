package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ApplicantEntity
import com.example.data.InternshipProgramEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.KeyValueLine
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProgramsScreen(
    programs: List<InternshipProgramEntity>,
    currentApplicant: ApplicantEntity?,
    onNavigateToApplicantLogin: () -> Unit,
    onSubmitApplication: (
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
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedProgram by remember { mutableStateOf<InternshipProgramEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                SectionHeader(
                    eyebrow = "DevTIQ Global Internships",
                    title = "Global Internship Programs",
                    subtitle = "Gain hands-on engineering experience, receive official mentorship, and earn QR-verified DevTIQ credentials."
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = ElectricBlue)
                        Spacer(Modifier.width(6.dp))
                        Text("Remote Global Cohorts", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = ElectricBlue)
                        Spacer(Modifier.width(6.dp))
                        Text("${programs.size} Open Tracks", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }

        if (programs.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                    Icon(Icons.Default.WorkOutline, contentDescription = null, tint = ElectricBlue)
                    Spacer(Modifier.height(8.dp))
                    Text("No active internship programs at the moment. Please check back soon.", color = TextSecondary)
                }
            }
        } else {
            items(programs, key = { it.id }) { program ->
                GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = program.code,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlue
                        )
                        StatusPill(if (program.isActive) "Open" else "Closed")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(program.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(program.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    KeyValueLine("Department", program.department)
                    KeyValueLine("Duration", program.duration)
                    KeyValueLine("Mode", program.locationMode)
                    KeyValueLine("Skills", program.skillsRequired)
                    KeyValueLine("Deadline", program.applicationDeadline)
                    KeyValueLine("Schedule", "${program.startDate} to ${program.endDate}")
                    Spacer(Modifier.height(12.dp))
                    GradientPrimaryButton(
                        text = if (currentApplicant != null) "Apply for Program" else "Sign In to Apply",
                        onClick = {
                            if (currentApplicant != null) {
                                selectedProgram = program
                            } else {
                                onNavigateToApplicantLogin()
                            }
                        },
                        testTag = "apply_program_${program.id}",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    val programToApply = selectedProgram
    if (programToApply != null && currentApplicant != null) {
        ApplicationDialog(
            program = programToApply,
            applicant = currentApplicant,
            onDismiss = { selectedProgram = null },
            onSubmit = { fullName, email, phone, country, university, edu, skills, motivation, fileName, uri ->
                onSubmitApplication(
                    programToApply.id, fullName, email, phone, country, university, edu,
                    skills, motivation, fileName, uri
                ) {
                    selectedProgram = null
                }
            }
        )
    }
}

@Composable
private fun ApplicationDialog(
    program: InternshipProgramEntity,
    applicant: ApplicantEntity,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf(applicant.fullName) }
    var email by remember { mutableStateOf(applicant.email) }
    var phone by remember { mutableStateOf(applicant.mobileNumber) }
    var country by remember { mutableStateOf(applicant.country) }
    var university by remember { mutableStateOf(applicant.university) }
    var education by remember { mutableStateOf(applicant.educationLevel) }
    var skills by remember { mutableStateOf("") }
    var motivation by remember { mutableStateOf("") }
    var resumeFileName by remember { mutableStateOf("") }
    var resumeUri by remember { mutableStateOf("") }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            resumeUri = uri.toString()
            var resolvedName = "resume.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    resolvedName = cursor.getString(idx) ?: "resume.pdf"
                }
            }
            resumeFileName = resolvedName
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apply: ${program.title}") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(400.dp)
            ) {
                item {
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = university, onValueChange = { university = it }, label = { Text("University / Institution") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = education, onValueChange = { education = it }, label = { Text("Education Level") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = skills,
                        onValueChange = { skills = it },
                        label = { Text("Skills (e.g. Kotlin, PHP, SQL)") },
                        modifier = Modifier.fillMaxWidth().testTag("apply_skills_input")
                    )
                    OutlinedTextField(
                        value = motivation,
                        onValueChange = { motivation = it },
                        label = { Text("Motivation / Cover Letter") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("apply_motivation_input")
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth().testTag("apply_pick_pdf_btn")
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (resumeFileName.isBlank()) "Upload Resume (PDF Only)" else "PDF: $resumeFileName")
                    }
                }
            }
        },
        confirmButton = {
            GradientPrimaryButton(
                text = "Submit Application",
                onClick = {
                    onSubmit(fullName, email, phone, country, university, education, skills, motivation, resumeFileName, resumeUri)
                },
                testTag = "apply_submit_btn"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
