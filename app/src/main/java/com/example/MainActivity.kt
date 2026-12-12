package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AdminPortalScreen
import com.example.ui.screens.ApplicantPortalScreen
import com.example.ui.screens.ProgramsScreen
import com.example.ui.screens.PublicExploreScreen
import com.example.ui.screens.VerificationScreen
import com.example.ui.theme.DevTiqTheme
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.DevTiqViewModel

sealed class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Explore : TopDestination("explore", "Explore", Icons.Filled.Explore, Icons.Outlined.Explore)
    data object Programs : TopDestination("programs", "Programs", Icons.Filled.School, Icons.Outlined.School)
    data object Verify : TopDestination("verify", "Verify", Icons.Filled.VerifiedUser, Icons.Outlined.VerifiedUser)
    data object Portal : TopDestination("portal", "Portal", Icons.Filled.Person, Icons.Outlined.Person)
    data object Admin : TopDestination("admin", "Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)

    companion object {
        val entries = listOf(Explore, Programs, Verify, Portal, Admin)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevTiqTheme {
                DevTiqApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevTiqApp(viewModel: DevTiqViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    val banner by viewModel.banner.collectAsStateWithLifecycle()
    val adminCount by viewModel.adminCount.collectAsStateWithLifecycle()
    val currentAdmin by viewModel.currentAdmin.collectAsStateWithLifecycle()
    val currentApplicant by viewModel.currentApplicant.collectAsStateWithLifecycle()
    val activePrograms by viewModel.activePrograms.collectAsStateWithLifecycle()
    val allPrograms by viewModel.allPrograms.collectAsStateWithLifecycle()
    val allApplicants by viewModel.allApplicants.collectAsStateWithLifecycle()
    val allApplications by viewModel.allApplications.collectAsStateWithLifecycle()
    val allEnrollments by viewModel.allEnrollments.collectAsStateWithLifecycle()
    val allOfferLetters by viewModel.allOfferLetters.collectAsStateWithLifecycle()
    val allCertificates by viewModel.allCertificates.collectAsStateWithLifecycle()
    val verificationLogs by viewModel.verificationLogs.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val applicantApps by viewModel.applicantApplications.collectAsStateWithLifecycle()
    val applicantEnrollments by viewModel.applicantEnrollments.collectAsStateWithLifecycle()
    val applicantOffers by viewModel.applicantOffers.collectAsStateWithLifecycle()
    val applicantCertificates by viewModel.applicantCertificates.collectAsStateWithLifecycle()
    val applicantNotifications by viewModel.applicantNotifications.collectAsStateWithLifecycle()

    val verificationQuery by viewModel.verificationQuery.collectAsStateWithLifecycle()
    val verificationResult by viewModel.verificationResult.collectAsStateWithLifecycle()
    val pendingResetCode by viewModel.pendingResetCodePreview.collectAsStateWithLifecycle()

    LaunchedEffect(banner) {
        val active = banner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(active.message)
        viewModel.clearBanner()
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = NavyAbyss,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NavySurface,
                        titleContentColor = TextPrimary
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "DEVTIQ",
                                style = MaterialTheme.typography.titleLarge,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Global Tech & Internships",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary.copy(alpha = 0.72f)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = NavyCard) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        Brush.verticalGradient(
                            listOf(NavyAbyss, NavySurface, NavyAbyss)
                        )
                    )
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = NavyCard,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = TopDestination.Explore.route
                    ) {
                        composable(TopDestination.Explore.route) {
                            PublicExploreScreen(
                                onExplorePrograms = { navigateTo(TopDestination.Programs.route) },
                                onOpenApplicantPortal = { navigateTo(TopDestination.Portal.route) },
                                onOpenVerify = { navigateTo(TopDestination.Verify.route) },
                                onSubmitContact = viewModel::submitContactMessage
                            )
                        }
                        composable(TopDestination.Programs.route) {
                            ProgramsScreen(
                                programs = activePrograms,
                                currentApplicant = currentApplicant,
                                onNavigateToApplicantLogin = { navigateTo(TopDestination.Portal.route) },
                                onSubmitApplication = viewModel::submitApplication
                            )
                        }
                        composable(TopDestination.Verify.route) {
                            VerificationScreen(
                                query = verificationQuery,
                                result = verificationResult,
                                onQueryChange = viewModel::updateVerificationQuery,
                                onVerify = { viewModel.verifyDocument() }
                            )
                        }
                        composable(TopDestination.Portal.route) {
                            ApplicantPortalScreen(
                                currentApplicant = currentApplicant,
                                applications = applicantApps,
                                enrollments = applicantEnrollments,
                                offers = applicantOffers,
                                certificates = applicantCertificates,
                                notifications = applicantNotifications,
                                pendingResetCode = pendingResetCode,
                                onRegister = viewModel::registerApplicant,
                                onLogin = viewModel::loginApplicant,
                                onLogout = viewModel::logoutApplicant,
                                onRequestPasswordReset = viewModel::requestPasswordReset,
                                onCompletePasswordReset = viewModel::completePasswordReset,
                                onUpdateProfile = viewModel::updateApplicantProfile,
                                onMarkNotificationsRead = viewModel::markNotificationsRead,
                                onExportOfferPdf = viewModel::exportOfferLetterPdf,
                                onExportCertPdf = viewModel::exportCertificatePdf,
                                onExplorePrograms = { navigateTo(TopDestination.Programs.route) }
                            )
                        }
                        composable(TopDestination.Admin.route) {
                            AdminPortalScreen(
                                adminCount = adminCount,
                                currentAdmin = currentAdmin,
                                applicants = allApplicants,
                                programs = allPrograms,
                                applications = allApplications,
                                enrollments = allEnrollments,
                                offerLetters = allOfferLetters,
                                certificates = allCertificates,
                                verificationLogs = verificationLogs,
                                settings = settings,
                                onInitializeFounder = viewModel::initializeFounderAdmin,
                                onLoginAdmin = viewModel::loginAdmin,
                                onLogoutAdmin = viewModel::logoutAdmin,
                                onUpdateApplicationStatus = viewModel::updateApplicationStatus,
                                onSaveProgram = viewModel::saveProgram,
                                onToggleProgramActive = viewModel::toggleProgramActive,
                                onMarkEnrollmentCompleted = viewModel::markEnrollmentCompleted,
                                onIssueOfferLetter = viewModel::issueOfferLetter,
                                onIssueCertificate = viewModel::issueCertificate,
                                onRevokeOffer = viewModel::revokeOfferLetter,
                                onRevokeCert = viewModel::revokeCertificate,
                                onReissueOffer = viewModel::reissueOfferLetter,
                                onReissueCert = viewModel::reissueCertificate,
                                onExportOfferPdf = viewModel::exportOfferLetterPdf,
                                onExportCertPdf = viewModel::exportCertificatePdf,
                                onSaveSettings = viewModel::saveSettings
                            )
                        }
                    }
                }
            }
        }
    }
}
