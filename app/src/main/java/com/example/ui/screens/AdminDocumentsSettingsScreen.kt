package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CertificateEntity
import com.example.data.CompanySettingsEntity
import com.example.data.DocumentStatus
import com.example.data.DocumentVerificationLogEntity
import com.example.data.EnrollmentStatus
import com.example.data.InternshipEnrollmentEntity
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
import com.example.util.DocumentIdGenerator
import com.example.util.QrCodeGenerator

fun LazyListScope.AdminDocumentsSectionItems(
    enrollments: List<InternshipEnrollmentEntity>,
    offerLetters: List<OfferLetterEntity>,
    certificates: List<CertificateEntity>,
    verificationLogs: List<DocumentVerificationLogEntity>,
    onMarkCompleted: (Long, String) -> Unit,
    onIssueOffer: (Long) -> Unit,
    onIssueCert: (Long) -> Unit,
    onRevokeOffer: (String, String) -> Unit,
    onRevokeCert: (String, String) -> Unit,
    onReissueOffer: (String) -> Unit,
    onReissueCert: (String) -> Unit,
    onExportOfferPdf: (OfferLetterEntity) -> Unit,
    onExportCertPdf: (CertificateEntity) -> Unit
) {
    item {
        GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
            SectionHeader(
                eyebrow = "Enrolled Interns & Issuance",
                title = "Generate Offer Letters & Certificates",
                subtitle = "Issue QR-authenticated offer letters to selected interns and certificates once marked Completed."
            )
        }
    }

    if (enrollments.isEmpty()) {
        item {
            GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                Text("No enrolled interns yet. Mark an application as Selected in the Applicants tab to enroll an intern.", color = TextSecondary)
            }
        }
    } else {
        items(enrollments, key = { "enr_${it.id}" }) { enr ->
            GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(enr.studentName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    StatusPill(enr.completionStatus)
                }
                Spacer(Modifier.height(4.dp))
                KeyValueLine("Internship ID", enr.internshipCode)
                KeyValueLine("Position", enr.position)
                KeyValueLine("Department", enr.department)
                KeyValueLine("Schedule", "${enr.startDate} → ${enr.endDate}")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    GradientPrimaryButton(
                        text = "Issue Offer",
                        onClick = { onIssueOffer(enr.id) },
                        testTag = "issue_offer_${enr.id}",
                        modifier = Modifier.weight(1f)
                    )
                    if (enr.completionStatus != EnrollmentStatus.COMPLETED) {
                        GlassOutlinedButton(
                            text = "Mark Completed",
                            icon = Icons.Default.CheckCircle,
                            onClick = { onMarkCompleted(enr.id, DocumentIdGenerator.todayFormatted()) },
                            testTag = "mark_completed_${enr.id}",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        GradientPrimaryButton(
                            text = "Issue Cert",
                            onClick = { onIssueCert(enr.id) },
                            testTag = "issue_cert_${enr.id}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    item {
        GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
            SectionHeader(
                eyebrow = "Document Management",
                title = "Issued Offer Letters (${offerLetters.size}) & Certificates (${certificates.size})"
            )
        }
    }

    items(offerLetters, key = { "admin_offer_${it.id}" }) { offer ->
        val qr = remember(offer.verificationUrl) { QrCodeGenerator.generateQrBitmap(offer.verificationUrl, 200) }
        GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(offer.offerLetterId, style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                StatusPill(offer.status)
            }
            Spacer(Modifier.height(4.dp))
            KeyValueLine("Student", offer.studentName)
            KeyValueLine("Position", offer.position)
            KeyValueLine("Verify URL", offer.verificationUrl)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(bitmap = qr.asImageBitmap(), contentDescription = "Offer QR", modifier = Modifier.size(76.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    GradientPrimaryButton(
                        text = "Download PDF",
                        icon = Icons.Default.Download,
                        onClick = { onExportOfferPdf(offer) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (offer.status == DocumentStatus.ACTIVE) {
                            OutlinedButton(
                                onClick = { onRevokeOffer(offer.offerLetterId, "Revoked by DevTIQ Admin") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(" Revoke")
                            }
                        }
                        OutlinedButton(
                            onClick = { onReissueOffer(offer.offerLetterId) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" Reissue")
                        }
                    }
                }
            }
        }
    }

    items(certificates, key = { "admin_cert_${it.id}" }) { cert ->
        val qr = remember(cert.verificationUrl) { QrCodeGenerator.generateQrBitmap(cert.verificationUrl, 200) }
        GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(cert.certificateId, style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                StatusPill(cert.status)
            }
            Spacer(Modifier.height(4.dp))
            KeyValueLine("Student", cert.studentName)
            KeyValueLine("Position", cert.position)
            KeyValueLine("Completion Date", cert.completionDate)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(bitmap = qr.asImageBitmap(), contentDescription = "Certificate QR", modifier = Modifier.size(76.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    GradientPrimaryButton(
                        text = "Download PDF",
                        icon = Icons.Default.Download,
                        onClick = { onExportCertPdf(cert) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (cert.status == DocumentStatus.ACTIVE) {
                            OutlinedButton(
                                onClick = { onRevokeCert(cert.certificateId, "Revoked by DevTIQ Admin") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(" Revoke")
                            }
                        }
                        OutlinedButton(
                            onClick = { onReissueCert(cert.certificateId) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" Reissue")
                        }
                    }
                }
            }
        }
    }

    if (verificationLogs.isNotEmpty()) {
        item {
            GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
                SectionHeader(eyebrow = "Audit Trail", title = "Recent Verification Logs")
                Spacer(Modifier.height(8.dp))
                verificationLogs.take(10).forEach { log ->
                    KeyValueLine(log.documentId, "${log.documentType} · ${log.resultStatus}")
                }
            }
        }
    }
}

@Composable
fun AdminSettingsCard(
    settings: CompanySettingsEntity,
    onSaveSettings: (CompanySettingsEntity) -> Unit
) {
    var companyName by remember(settings) { mutableStateOf(settings.companyName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var founderName by remember(settings) { mutableStateOf(settings.founderName) }
    var signature by remember(settings) { mutableStateOf(settings.authorizedSignature) }
    var email by remember(settings) { mutableStateOf(settings.companyEmail) }
    var verifyUrl by remember(settings) { mutableStateOf(settings.verificationBaseUrl) }
    var offerPrefix by remember(settings) { mutableStateOf(settings.offerPrefix) }
    var certPrefix by remember(settings) { mutableStateOf(settings.certificatePrefix) }
    var smtpHost by remember(settings) { mutableStateOf(settings.smtpHost) }
    var smtpPort by remember(settings) { mutableStateOf(settings.smtpPort) }
    var smtpConfigured by remember(settings) { mutableStateOf(settings.smtpConfigured) }

    GlassCard(modifier = Modifier.widthIn(max = 820.dp)) {
        SectionHeader(
            eyebrow = "Platform Configuration",
            title = "Admin & Document Settings"
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = companyName, onValueChange = { companyName = it }, label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Company Tagline") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = founderName, onValueChange = { founderName = it }, label = { Text("Founder Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = signature, onValueChange = { signature = it }, label = { Text("Authorized Signature Title") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Admin Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = verifyUrl, onValueChange = { verifyUrl = it }, label = { Text("Public Verification URL") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = offerPrefix, onValueChange = { offerPrefix = it }, label = { Text("Offer Prefix") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = certPrefix, onValueChange = { certPrefix = it }, label = { Text("Certificate Prefix") }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = smtpHost, onValueChange = { smtpHost = it }, label = { Text("SMTP Host (Optional)") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = smtpPort, onValueChange = { smtpPort = it }, label = { Text("SMTP Port") }, modifier = Modifier.weight(0.5f))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = smtpConfigured, onCheckedChange = { smtpConfigured = it })
            Text("SMTP Configured for Email Notifications", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(Modifier.height(10.dp))
        GradientPrimaryButton(
            text = "Save Settings",
            onClick = {
                onSaveSettings(
                    settings.copy(
                        companyName = companyName,
                        tagline = tagline,
                        founderName = founderName,
                        authorizedSignature = signature,
                        companyEmail = email,
                        verificationBaseUrl = verifyUrl,
                        offerPrefix = offerPrefix,
                        certificatePrefix = certPrefix,
                        smtpHost = smtpHost,
                        smtpPort = smtpPort,
                        smtpConfigured = smtpConfigured
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
