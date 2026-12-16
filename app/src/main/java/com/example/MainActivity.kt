package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.data.UserRepository
import com.example.model.UserProfile
import com.example.model.VideoQuality
import com.example.ui.DataUiState
import com.example.ui.KingViewModel
import com.example.ui.components.AdminPasswordDialog
import com.example.ui.components.KingIcons
import com.example.ui.components.RoyalCrownTopBar
import com.example.ui.screens.AboutDeveloperScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.MyVideosScreen
import com.example.ui.screens.PlansAndPaymentScreen
import com.example.ui.screens.SettingsMenuScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SyedVeoKingTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    TopTab(StudioRoute, "Studio", KingIcons.Movie, KingIcons.OutlinedMovie),
    TopTab(TemplatesRoute, "Templates", KingIcons.AutoAwesome, KingIcons.OutlinedAutoAwesome),
    TopTab(MyVideosRoute, "My Videos", KingIcons.VideoLibrary, KingIcons.OutlinedVideoLibrary),
    TopTab(PlansRoute, "Plans", KingIcons.WorkspacePremium, KingIcons.OutlinedWorkspacePremium),
    TopTab(SettingsRoute, "Menu", Icons.Filled.Menu, Icons.Outlined.Menu),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            )
        } catch (_: Throwable) {
        }

        // Zero network, Firebase, or Veo calls on startup — pure offline-safe Compose UI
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
    var showSplash by remember { mutableStateOf(true) }
    var currentPhoneUserId by remember {
        mutableStateOf(PhoneSessionStore.getSavedPhoneUserId(context))
    }

    LaunchedEffect(Unit) {
        delay(2000L)
        showSplash = false
    }

    if (showSplash) {
        RoyalSplashScreen()
        return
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
private fun RoyalSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalObsidian, RoyalNight, RoyalObsidian)
                )
            )
            .padding(32.dp)
            .testTag("royal_splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .clip(CircleShape)
                    .border(3.dp, SovereignGold, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_crown_logo_1797328595261),
                    contentDescription = "SYED VEO KING",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            Text(
                text = "SYED VEO KING",
                style = MaterialTheme.typography.displayMedium,
                color = SovereignGold,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "Veo 3 Fast AI Video Studio",
                style = MaterialTheme.typography.titleMedium,
                color = ChampagneGold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = SovereignGold,
                trackColor = RoyalSurfaceElevated,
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
                KingViewModel(
                    repository = UserRepository(app.applicationContext),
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

    // Only sync cloud data lazily when user navigates away from the initial Studio Home tab
    LaunchedEffect(currentDest) {
        if (currentDest != null &&
            (currentDest.hasRoute(MyVideosRoute::class) ||
                currentDest.hasRoute(PlansRoute::class) ||
                currentDest.hasRoute(SettingsRoute::class))
        ) {
            viewModel.syncCloudIfNeeded()
        }
    }

    var showAdminDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()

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

    BackHandler(enabled = drawerState.isOpen) {
        drawerScope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopTab,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = RoyalNight,
                drawerContentColor = IvoryText,
                modifier = Modifier.width(292.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Drawer Royal Crown Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_crown_logo_1797328595261),
                            contentDescription = "SYED VEO KING",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, SovereignGold, CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                        Column {
                            Text(
                                text = "SYED VEO KING",
                                style = MaterialTheme.typography.titleLarge,
                                color = SovereignGold,
                            )
                            Text(
                                text = "$formattedPhone • ${profile.subscriptionPlan.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                            )
                        }
                    }

                    HorizontalDivider(color = com.example.ui.theme.GoldBorderSubtle)

                    TOP_TABS.forEach { tab ->
                        val selected = currentDest?.hasRoute(tab.route::class) == true
                        NavigationDrawerItem(
                            selected = selected,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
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
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = RoyalSurfaceElevated,
                                unselectedContainerColor = Color.Transparent,
                                selectedIconColor = SovereignGold,
                                selectedTextColor = SovereignGold,
                                unselectedIconColor = MutedSilver,
                                unselectedTextColor = IvoryText,
                            ),
                        )
                    }

                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            navController.navigate(AboutDeveloperRoute)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "About Developer",
                            )
                        },
                        label = { Text("About Developer") },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.Transparent,
                            unselectedIconColor = ChampagneGold,
                            unselectedTextColor = ChampagneGold,
                        ),
                    )

                    HorizontalDivider(color = com.example.ui.theme.GoldBorderSubtle)

                    // Prominent ADMIN Button in Side Menu
                    Surface(
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            showAdminDialog = true
                        },
                        color = RoyalSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, SovereignGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("side_menu_admin_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = KingIcons.AdminPanelSettings,
                                contentDescription = "ADMIN",
                                tint = SovereignGold,
                                modifier = Modifier.size(26.dp),
                            )
                            Column {
                                Text(
                                    text = "ADMIN",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SovereignGold,
                                )
                                Text(
                                    text = "Orders • APPROVE / REJECT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) {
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
                                modifier = Modifier.testTag("rail_tab_${tab.label.lowercase().replace(' ', '_')}"),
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
                                onOpenSideMenu = {
                                    drawerScope.launch { drawerState.open() }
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
                                    modifier = Modifier.testTag("bottom_tab_${tab.label.lowercase().replace(' ', '_')}"),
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
}
