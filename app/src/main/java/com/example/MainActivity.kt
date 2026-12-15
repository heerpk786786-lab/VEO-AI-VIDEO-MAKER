package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.PhoneAuthScreen
import com.example.auth.PhoneSessionStore
import com.example.core.configureAppCheck
import com.example.data.UserRepository
import com.example.model.UserProfile
import com.example.model.VideoQuality
import com.example.ui.DataUiState
import com.example.ui.KingViewModel
import com.example.ui.components.AdminPasswordDialog
import com.example.ui.components.RoyalCrownTopBar
import com.example.ui.screens.AboutDeveloperScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.MyVideosScreen
import com.example.ui.screens.PlansAndPaymentScreen
import com.example.ui.screens.SettingsMenuScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SyedVeoKingTheme
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.serialization.Serializable

@Serializable data object StudioRoute
@Serializable data object TemplatesRoute
@Serializable data object MyVideosRoute
@Serializable data object PlansRoute
@Serializable data object SettingsRoute
@Serializable data object AboutDeveloperRoute
@Serializable data object AdminPanelRoute

private data class TopTab(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val TOP_TABS = listOf(
    TopTab(StudioRoute, "Studio", Icons.Filled.Movie, Icons.Outlined.Movie),
    TopTab(TemplatesRoute, "Templates", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    TopTab(MyVideosRoute, "My Videos", Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
    TopTab(PlansRoute, "Plans", Icons.Filled.WorkspacePremium, Icons.Outlined.WorkspacePremium),
    TopTab(SettingsRoute, "Menu", Icons.Filled.Menu, Icons.Outlined.Menu),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Mandatory App Check initialization BEFORE setContent, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        setContent {
            SyedVeoKingTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = RoyalObsidian,
                ) {
                    AppContent()
                }
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    var currentPhoneUserId by remember {
        mutableStateOf(PhoneSessionStore.getSavedPhoneUserId(context))
    }

    val activePhoneId = currentPhoneUserId
    if (activePhoneId.isNullOrBlank()) {
        PhoneAuthScreen(
            onLoginSuccess = { profile ->
                PhoneSessionStore.savePhoneUserId(context, profile.userId)
                currentPhoneUserId = profile.userId
            }
        )
    } else {
        key(activePhoneId) {
            SyedVeoKingMainShell(
                currentUserId = activePhoneId,
                onLogout = {
                    PhoneSessionStore.clearSession(context)
                    currentPhoneUserId = null
                },
            )
        }
    }
}

@Composable
private fun SyedVeoKingMainShell(
    currentUserId: String,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: KingViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                KingViewModel(
                    repository = UserRepository(db),
                    currentUserId = currentUserId,
                )
            }
        },
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val myVideosState by viewModel.myVideosState.collectAsStateWithLifecycle()
    val myOrdersState by viewModel.myOrdersState.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrders.collectAsStateWithLifecycle()
    val globalStats by viewModel.globalStats.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val formattedPhone = PhoneSessionStore.formatPhoneForDisplay(currentUserId)
    val profile = (profileState as? DataUiState.Success)?.data
        ?: UserProfile(
            id = currentUserId,
            userId = currentUserId,
            phoneNumber = formattedPhone,
            displayName = formattedPhone,
        )
    val remainingToday = viewModel.remainingDailyVideos(profile)

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isTopTab = currentDest?.hasRoute(AboutDeveloperRoute::class) != true &&
        currentDest?.hasRoute(AdminPanelRoute::class) != true

    var showAdminDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    if (showAdminDialog) {
        AdminPasswordDialog(
            onDismiss = { showAdminDialog = false },
            onVerifyPassword = { pwd ->
                val ok = viewModel.tryUnlockAdmin(pwd)
                if (ok) {
                    navController.navigate(AdminPanelRoute)
                }
                ok
            },
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && isTopTab) {
                NavigationRail(
                    containerColor = RoyalNight,
                    contentColor = SovereignGold,
                ) {
                    TOP_TABS.forEach { tab ->
                        val selected = currentDest?.hasRoute(tab.route::class) == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SovereignGold,
                                selectedTextColor = SovereignGold,
                                indicatorColor = RoyalSurfaceElevated,
                                unselectedIconColor = MutedSilver,
                                unselectedTextColor = MutedSilver,
                            ),
                        )
                    }
                }
            }

            Scaffold(
                containerColor = RoyalObsidian,
                contentWindowInsets = WindowInsets.navigationBars,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (isTopTab) {
                        RoyalCrownTopBar(
                            plan = profile.subscriptionPlan,
                            remainingToday = remainingToday,
                            onPlanClick = {
                                navController.navigate(PlansRoute) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onHiddenAdminTrigger = { showAdminDialog = true },
                        )
                    }
                },
                bottomBar = {
                    if (!useNavRail && isTopTab) {
                        NavigationBar(
                            containerColor = RoyalNight,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            TOP_TABS.forEach { tab ->
                                val selected = currentDest?.hasRoute(tab.route::class) == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SovereignGold,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = RoyalSurfaceElevated,
                                        unselectedIconColor = MutedSilver,
                                        unselectedTextColor = MutedSilver,
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = StudioRoute,
                    ) {
                        composable<StudioRoute> {
                            StudioScreen(
                                profile = profile,
                                remainingToday = remainingToday,
                                generationState = generationState,
                                onGenerateClick = { prompt, dur, quality, refBmp ->
                                    viewModel.startVideoGeneration(
                                        context = context,
                                        prompt = prompt,
                                        durationSeconds = dur,
                                        quality = quality,
                                        referenceBitmap = refBmp,
                                    )
                                },
                                onResetToIdle = { viewModel.resetGeneratorToIdle() },
                                onUpgradeClick = {
                                    navController.navigate(PlansRoute) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                            )
                        }

                        composable<TemplatesRoute> {
                            TemplatesScreen(
                                onUseTemplateOneClick = { template ->
                                    val started = viewModel.startVideoGeneration(
                                        context = context,
                                        prompt = template.prompt,
                                        durationSeconds = template.recommendedSeconds,
                                        quality = VideoQuality.HD,
                                        referenceBitmap = null,
                                        template = template,
                                    )
                                    if (started) {
                                        navController.navigate(StudioRoute) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                            )
                        }

                        composable<MyVideosRoute> {
                            MyVideosScreen(
                                videosState = myVideosState,
                                onPlayVideo = { record ->
                                    viewModel.openVideoInPlayer(record)
                                    navController.navigate(StudioRoute) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onDeleteVideo = { record ->
                                    viewModel.deleteVideo(record)
                                },
                            )
                        }

                        composable<PlansRoute> {
                            PlansAndPaymentScreen(
                                profile = profile,
                                ordersState = myOrdersState,
                                onSubmitPaymentOrder = { plan, method, sender, tid, bmp, onSuccess ->
                                    viewModel.submitPaymentOrder(
                                        requestedPlan = plan,
                                        paymentMethod = method,
                                        senderNumber = sender,
                                        transactionId = tid,
                                        screenshotBitmap = bmp,
                                        onSuccess = onSuccess,
                                    )
                                },
                                onRestoreBackupCode = { code, onSuccess ->
                                    viewModel.restorePlanWithBackupCode(code, onSuccess)
                                },
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsMenuScreen(
                                profile = profile,
                                onOpenAboutDeveloper = {
                                    navController.navigate(AboutDeveloperRoute)
                                },
                                onRestoreBackupCode = { code, onSuccess ->
                                    viewModel.restorePlanWithBackupCode(code, onSuccess)
                                },
                                onLogout = onLogout,
                                onHiddenAdminTrigger = { showAdminDialog = true },
                            )
                        }

                        composable<AboutDeveloperRoute> {
                            AboutDeveloperScreen(
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<AdminPanelRoute> {
                            AdminPanelScreen(
                                globalStats = globalStats,
                                ordersState = adminOrdersState,
                                onApproveOrder = { order -> viewModel.approveOrder(order) },
                                onRejectOrder = { order -> viewModel.rejectOrder(order) },
                                onBack = {
                                    viewModel.lockAdmin()
                                    navController.popBackStack()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
