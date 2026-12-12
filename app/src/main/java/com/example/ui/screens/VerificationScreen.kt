package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.VerificationOutcome
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.KeyValueLine
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WarningAmber

@Composable
fun VerificationScreen(
    query: String,
    result: VerificationOutcome?,
    onQueryChange: (String) -> Unit,
    onVerify: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            GlassCard(modifier = Modifier.widthIn(max = 720.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = ElectricBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("DEVTIQ · DOCUMENT VERIFICATION", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                }
                Spacer(Modifier.height(8.dp))
                SectionHeader(
                    eyebrow = "Public Trust Registry",
                    title = "Verify Offer Letters & Certificates",
                    subtitle = "Enter a Document ID (e.g., DTIQ-OFFER-2026-001 or DTIQ-CERT-2026-001) or paste a scanned QR verification URL."
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    label = { Text("Document ID or Verification URL") },
                    placeholder = { Text("DTIQ-OFFER-2026-001") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("verify_id_input")
                )
                Spacer(Modifier.height(12.dp))
                GradientPrimaryButton(
                    text = "Verify Authenticity",
                    onClick = onVerify,
                    icon = Icons.Default.VerifiedUser,
                    testTag = "verify_submit_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (result != null) {
            item {
                when (result) {
                    is VerificationOutcome.Verified -> {
                        GlassCard(
                            modifier = Modifier.widthIn(max = 720.dp),
                            borderColor = VerifiedGreen
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified by DevTIQ",
                                    tint = VerifiedGreen,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "VERIFIED BY DEVTIQ",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = VerifiedGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "GREEN VERIFIED STATUS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VerifiedGreen
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "This document is authentic and has been officially issued by DevTIQ.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(12.dp))
                            KeyValueLine("Document Type", result.documentType)
                            KeyValueLine("Document ID", result.documentId)
                            KeyValueLine("Student Name", result.studentName)
                            KeyValueLine("Internship Position", result.position)
                            KeyValueLine("Department", result.department)
                            KeyValueLine("Issue Date", result.issueDate)
                            KeyValueLine("Internship Duration", result.duration)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Verification Status", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                StatusPill(result.verificationStatus)
                            }
                        }
                    }

                    is VerificationOutcome.Revoked -> {
                        GlassCard(
                            modifier = Modifier.widthIn(max = 720.dp),
                            borderColor = DangerRed
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Block,
                                    contentDescription = "Document Revoked",
                                    tint = DangerRed,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "DOCUMENT REVOKED",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DangerRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(result.documentId, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "This document is no longer valid according to DevTIQ records.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                            if (result.revokedReason.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                KeyValueLine("Status Note", result.revokedReason)
                            }
                        }
                    }

                    is VerificationOutcome.NotFound -> {
                        GlassCard(
                            modifier = Modifier.widthIn(max = 720.dp),
                            borderColor = WarningAmber
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = "Document Not Found",
                                    tint = WarningAmber,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "DOCUMENT NOT FOUND",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = WarningAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(result.documentId, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "This document could not be verified in the official DevTIQ database.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
