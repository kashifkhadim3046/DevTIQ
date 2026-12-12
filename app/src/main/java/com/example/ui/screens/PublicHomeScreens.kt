package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.InteractiveThreeDGlobe
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class PublicSubSection(val label: String) {
    HOME("Home"),
    SERVICES("Services"),
    ABOUT("About"),
    CONTACT("Contact")
}

@Composable
fun PublicExploreScreen(
    onExplorePrograms: () -> Unit,
    onOpenApplicantPortal: () -> Unit,
    onOpenVerify: () -> Unit,
    onSubmitContact: (String, String, String, String, String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSection by rememberSaveable { mutableStateOf(PublicSubSection.HOME) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PublicSubSection.entries.forEach { sec ->
                        FilterChip(
                            selected = activeSection == sec,
                            onClick = { activeSection = sec },
                            label = { Text(sec.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("public_tab_${sec.name.lowercase()}")
                        )
                    }
                }
            }
        }

        when (activeSection) {
            PublicSubSection.HOME -> {
                item {
                    HeroGlobeCard(
                        onExploreServices = { activeSection = PublicSubSection.SERVICES },
                        onJoinInternships = onExplorePrograms
                    )
                }
                item {
                    DivisionsSection(
                        onOpenServices = { activeSection = PublicSubSection.SERVICES },
                        onOpenInternships = onExplorePrograms
                    )
                }
                item {
                    FeaturedCapabilitiesCard(onOpenVerify = onOpenVerify, onOpenPortal = onOpenApplicantPortal)
                }
            }

            PublicSubSection.SERVICES -> {
                item {
                    ServicesSection(
                        onContactUs = { activeSection = PublicSubSection.CONTACT }
                    )
                }
            }

            PublicSubSection.ABOUT -> {
                item {
                    AboutDevTiqSection(onJoinInternships = onExplorePrograms)
                }
            }

            PublicSubSection.CONTACT -> {
                item {
                    ContactUsSection(onSubmitContact = onSubmitContact)
                }
            }
        }
    }
}

@Composable
private fun HeroGlobeCard(
    onExploreServices: () -> Unit,
    onJoinInternships: () -> Unit
) {
    GlassCard(
        modifier = Modifier.widthIn(max = 760.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.devtiq_hero_network_1797062201632),
                contentDescription = "DevTIQ technology network backdrop",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.24f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                NavyAbyss.copy(alpha = 0.55f),
                                NavyCard.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DEVTIQ · DEVELOP INTELLIGENCE. AUTOMATE TOMORROW.",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Building Intelligent Solutions. Empowering Future Innovators.",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "We develop intelligent technology solutions and connect future professionals with real-world global opportunities.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(NavyAbyss.copy(alpha = 0.6f))
                ) {
                    InteractiveThreeDGlobe(modifier = Modifier.fillMaxSize())
                    Text(
                        text = "Drag to rotate 3D network",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GradientPrimaryButton(
                        text = "Explore Services",
                        onClick = onExploreServices,
                        testTag = "hero_explore_services_btn",
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        modifier = Modifier.weight(1f)
                    )
                    GlassOutlinedButton(
                        text = "Join Internships",
                        onClick = onJoinInternships,
                        testTag = "hero_join_internships_btn",
                        icon = Icons.Default.School,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DivisionsSection(
    onOpenServices: () -> Unit,
    onOpenInternships: () -> Unit
) {
    Column(
        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            eyebrow = "Business Divisions",
            title = "Two Pillars of Global Innovation"
        )
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricBlue)
                Spacer(Modifier.width(10.dp))
                Text("DevTIQ Technologies", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Enterprise AI automation, full-stack cloud architectures, cybersecurity hardening, and intelligent digital platforms built for global scale.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(12.dp))
            GlassOutlinedButton(
                text = "View Engineering Capabilities",
                onClick = onOpenServices,
                testTag = "division_services_btn"
            )
        }
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = NeonCyan)
                Spacer(Modifier.width(10.dp))
                Text("DevTIQ Global Internships", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Structured global cohorts mentoring future engineers on real production sprints—backed by verifiable QR-authenticated offer letters and certificates.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(12.dp))
            GradientPrimaryButton(
                text = "Browse Global Internships",
                onClick = onOpenInternships,
                testTag = "division_internships_btn"
            )
        }
    }
}

@Composable
private fun FeaturedCapabilitiesCard(
    onOpenVerify: () -> Unit,
    onOpenPortal: () -> Unit
) {
    GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
        SectionHeader(
            eyebrow = "Trust & Access",
            title = "Instant Credential Verification & Applicant Access",
            subtitle = "Every official DevTIQ offer letter and completion certificate carries a unique cryptographic document ID and QR link."
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GradientPrimaryButton(
                text = "Verify Document",
                onClick = onOpenVerify,
                icon = Icons.Default.VerifiedUser,
                testTag = "home_verify_btn",
                modifier = Modifier.weight(1f)
            )
            GlassOutlinedButton(
                text = "Applicant Portal",
                onClick = onOpenPortal,
                testTag = "home_portal_btn",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ServicesSection(onContactUs: () -> Unit) {
    val services = remember {
        listOf(
            Triple(Icons.Default.AutoAwesome, "AI & Intelligent Automation", "Custom LLM workflows, predictive analytics, and intelligent decision engines."),
            Triple(Icons.Default.Code, "Full-Stack Software Engineering", "Scalable web, mobile, and API platforms engineered with clean architecture."),
            Triple(Icons.Default.CloudDone, "Cloud & DevOps Systems", "Resilient infrastructure, automated CI/CD, and high-availability deployments."),
            Triple(Icons.Default.Security, "Cybersecurity & Verification", "Zero-trust auth systems, cryptographic document verification, and compliance.")
        )
    }

    Column(
        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            eyebrow = "Our Services",
            title = "DevTIQ Technologies Solutions",
            subtitle = "Develop Intelligence. Automate Tomorrow."
        )
        services.forEach { (icon, title, desc) ->
            ServiceCardItem(icon = icon, title = title, description = desc)
        }
        GradientPrimaryButton(
            text = "Start a Project With DevTIQ",
            onClick = onContactUs,
            icon = Icons.Default.Email,
            testTag = "services_contact_btn",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ServiceCardItem(icon: ImageVector, title: String, description: String) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }
        Spacer(Modifier.height(6.dp))
        Text(description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

@Composable
private fun AboutDevTiqSection(onJoinInternships: () -> Unit) {
    Column(
        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            eyebrow = "About DevTIQ",
            title = "Engineering Excellence & Future Talent"
        )
        GlassCard {
            Text("Our Mission", style = MaterialTheme.typography.titleLarge, color = ElectricBlue)
            Spacer(Modifier.height(6.dp))
            Text(
                "Empower businesses with intelligent technology and create opportunities for future technology professionals.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
        }
        GlassCard {
            Text("Our Vision", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
            Spacer(Modifier.height(6.dp))
            Text(
                "Become a globally recognized technology company known for innovation and software excellence.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
        }
        GlassCard {
            Text("Global Ecosystem", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "DevTIQ unites enterprise software delivery with mentored global internships, ensuring every graduate enters the industry with verified, production-tested experience.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(12.dp))
            GradientPrimaryButton(
                text = "Explore Global Internships",
                onClick = onJoinInternships,
                testTag = "about_internships_btn"
            )
        }
    }
}

@Composable
private fun ContactUsSection(
    onSubmitContact: (String, String, String, String, String, () -> Unit) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var subject by rememberSaveable { mutableStateOf("") }
    var division by rememberSaveable { mutableStateOf("DevTIQ Technologies") }
    var message by rememberSaveable { mutableStateOf("") }

    GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
        SectionHeader(
            eyebrow = "Contact Us",
            title = "Connect With DevTIQ",
            subtitle = "Reach our enterprise engineering team or Global Internships office."
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("DevTIQ Technologies", "DevTIQ Global Internships").forEach { item ->
                FilterChip(
                    selected = division == item,
                    onClick = { division = item },
                    label = { Text(item) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("contact_name_input")
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("contact_email_input")
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("contact_subject_input")
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth().testTag("contact_message_input")
        )
        Spacer(Modifier.height(14.dp))
        GradientPrimaryButton(
            text = "Send Message",
            onClick = {
                onSubmitContact(name, email, subject, division, message) {
                    name = ""
                    email = ""
                    subject = ""
                    message = ""
                }
            },
            testTag = "contact_submit_btn",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
