package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.GigRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.signOutUser
import com.example.data.model.EmiBill
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntry
import com.example.data.model.IncomeEntry
import com.example.data.model.LeaveEntry
import com.example.data.model.PayoutEntry
import com.example.data.model.SavingsGoal
import com.example.data.model.UiState
import com.example.data.model.WorkShift
import com.example.data.preferences.ThemePreferences
import com.example.ui.components.BillEditorSheet
import com.example.ui.components.ContributeSavingsDialog
import com.example.ui.components.ExpenseEditorSheet
import com.example.ui.components.FloatingDockItem
import com.example.ui.components.GlassCard
import com.example.ui.components.IncomeEditorSheet
import com.example.ui.components.LeaveEditorSheet
import com.example.ui.components.LiquidGradientBackground
import com.example.ui.components.OnlineStatusPill
import com.example.ui.components.PayoutEditorSheet
import com.example.ui.components.ReferralInviteDialog
import com.example.ui.components.SavingsGoalEditorSheet
import com.example.ui.components.ShiftEditorSheet
import com.example.ui.components.UnifiedFloatingDock
import com.example.ui.components.VehicleSelectionDialog
import com.example.ui.i18n.AiFeatureStrings
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAiStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.SupportedLanguages
import com.example.ui.i18n.aiStringsForLanguage
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BillsScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IncomeScreen
import com.example.ui.screens.MapsHubScreen
import com.example.ui.screens.MusicStudioScreen
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.PayoutScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.Routes
import com.example.ui.screens.SavingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VehicleScreen
import com.example.ui.screens.WorkingHoursScreen
import com.example.ui.theme.GigLedgerTheme
import com.example.ui.viewmodel.AiStudioViewModel
import com.example.ui.viewmodel.GigViewModel
import com.example.util.ExportManager
import com.example.util.NetworkMonitor
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themePrefs = remember(context) { ThemePreferences(context) }
            val darkMode by themePrefs.darkModeFlow.collectAsStateWithLifecycle(initialValue = true)
            val savedLanguageCode by themePrefs.languageCodeFlow.collectAsStateWithLifecycle(initialValue = "en")
            val isOnline by NetworkMonitor.observeOnlineStatus(context)
                .collectAsStateWithLifecycle(initialValue = NetworkMonitor.isCurrentlyOnline(context))

            GigLedgerTheme(darkTheme = darkMode) {
                GigLedgerRoot(
                    themePrefs = themePrefs,
                    darkMode = darkMode,
                    savedLanguageCode = savedLanguageCode,
                    isOnline = isOnline
                )
            }
        }
    }
}

@Composable
private fun GigLedgerRoot(
    themePrefs: ThemePreferences,
    darkMode: Boolean,
    savedLanguageCode: String,
    isOnline: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val user = currentUser
    if (user == null) {
        val langOption = SupportedLanguages.find(savedLanguageCode)
        val strings = remember(savedLanguageCode) { stringsForLanguage(savedLanguageCode) }
        val aiStrings = remember(savedLanguageCode) { aiStringsForLanguage(savedLanguageCode) }
        val dir = if (langOption.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        CompositionLocalProvider(
            LocalAppStrings provides strings,
            LocalAiStrings provides aiStrings,
            LocalLayoutDirection provides dir
        ) {
            AuthScreen(
                selectedLanguageCode = savedLanguageCode,
                onSelectLanguage = { code ->
                    scope.launch { themePrefs.setLanguageCode(code) }
                },
                onAuthSuccess = {}
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: GigViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        GigViewModel(
                            repository = GigRepository(app),
                            themePreferences = themePrefs,
                            currentUserId = uid
                        )
                    }
                }
            )
            val aiViewModel: AiStudioViewModel = viewModel(
                key = "ai_$uid",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        AiStudioViewModel(app)
                    }
                }
            )
            AuthenticatedAppShell(
                viewModel = viewModel,
                aiViewModel = aiViewModel,
                darkMode = darkMode,
                prefLanguageCode = savedLanguageCode,
                isOnline = isOnline,
                onSignOut = {
                    signOutUser(credentialManager, scope)
                }
            )
        }
    }
}

private data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppShell(
    viewModel: GigViewModel,
    aiViewModel: AiStudioViewModel,
    darkMode: Boolean,
    prefLanguageCode: String,
    isOnline: Boolean,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val liveShiftElapsed by viewModel.liveShiftElapsedMillis.collectAsStateWithLifecycle()
    val selectedTimeframe by viewModel.selectedTimeframe.collectAsStateWithLifecycle()
    val selectedDateFilterMillis by viewModel.selectedDateFilterMillis.collectAsStateWithLifecycle()
    val chatState by aiViewModel.chatState.collectAsStateWithLifecycle()
    val mapsState by aiViewModel.mapsState.collectAsStateWithLifecycle()
    val currentCoords by aiViewModel.currentCoordinates.collectAsStateWithLifecycle()
    val musicState by aiViewModel.musicState.collectAsStateWithLifecycle()

    val activeLangCode = when (val s = uiState) {
        is UiState.Success -> s.data.profile.languageCode.ifBlank { prefLanguageCode }
        else -> prefLanguageCode
    }
    val activeStrings = remember(activeLangCode) { stringsForLanguage(activeLangCode) }
    val activeAiStrings = remember(activeLangCode) { aiStringsForLanguage(activeLangCode) }
    val activeLayoutDir = if (SupportedLanguages.find(activeLangCode).isRtl) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalAppStrings provides activeStrings,
        LocalAiStrings provides activeAiStrings,
        LocalLayoutDirection provides activeLayoutDir
    ) {
        val strings = LocalAppStrings.current
        val aiStrings = LocalAiStrings.current
        val snackbarHostState = remember { SnackbarHostState() }
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

        // Modal sheet & dialog states
        var showVehicleDialog by remember { mutableStateOf(false) }
        var editingIncome by remember { mutableStateOf<IncomeEntry?>(null) }
        var showIncomeSheet by remember { mutableStateOf(false) }
        var editingExpense by remember { mutableStateOf<ExpenseEntry?>(null) }
        var showExpenseSheet by remember { mutableStateOf(false) }
        var editingPayout by remember { mutableStateOf<PayoutEntry?>(null) }
        var showPayoutSheet by remember { mutableStateOf(false) }
        var editingShift by remember { mutableStateOf<WorkShift?>(null) }
        var endingLiveShift by remember { mutableStateOf(false) }
        var showShiftSheet by remember { mutableStateOf(false) }
        var editingGoal by remember { mutableStateOf<SavingsGoal?>(null) }
        var showGoalSheet by remember { mutableStateOf(false) }
        var contributingGoal by remember { mutableStateOf<SavingsGoal?>(null) }
        var editingBill by remember { mutableStateOf<EmiBill?>(null) }
        var showBillSheet by remember { mutableStateOf(false) }
        var editingLeave by remember { mutableStateOf<LeaveEntry?>(null) }
        var showLeaveSheet by remember { mutableStateOf(false) }
        var showReferralDialog by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            viewModel.snackbarEvents.collect { msg ->
                snackbarHostState.showSnackbar(msg)
            }
        }

        val createPdfLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/pdf")
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    val bytes = viewModel.buildPdfBytes()
                    if (bytes != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                        }
                        viewModel.notifyMessage(strings.savedMsg)
                    }
                }
            }
        }

        val createCsvLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/csv")
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    val bytes = viewModel.buildExcelCsvBytes()
                    if (bytes != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                        }
                        viewModel.notifyMessage(strings.savedMsg)
                    }
                }
            }
        }

        val createBackupLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json")
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    val bytes = viewModel.buildBackupJsonBytes()
                    if (bytes != null) {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                        }
                        viewModel.notifyMessage(strings.savedMsg)
                    }
                }
            }
        }

        val restoreBackupLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }
                    if (!json.isNullOrBlank()) {
                        viewModel.restoreFromBackup(json, strings.savedMsg)
                    } else {
                        viewModel.notifyMessage(strings.noRecordsTitle)
                    }
                }
            }
        }

        // First-time Ask-First Onboarding Wizard gate
        val successState = uiState as? UiState.Success
        if (successState != null && !successState.data.profile.onboardingCompleted) {
            OnboardingWizardScreen(
                initialProfile = successState.data.profile,
                onLanguagePreview = { code -> viewModel.updateLanguage(code) },
                onComplete = { lang, name, mobile, city, photoUri, platforms, vType, vName, odo, pPrice, pLitres, pTotal, evCharge, refCode ->
                    viewModel.completeOnboarding(
                        languageCode = lang,
                        displayName = name,
                        mobileNumber = mobile,
                        city = city,
                        photoUri = photoUri,
                        platforms = platforms,
                        vehicleType = vType,
                        vehicleName = vName,
                        odometerKm = odo,
                        petrolPricePerLitre = pPrice,
                        petrolLitres = pLitres,
                        totalPetrolCost = pTotal,
                        evChargingCost = evCharge,
                        referredByCode = refCode,
                        savedMsg = stringsForLanguage(lang).savedMsg
                    )
                }
            )
            return@CompositionLocalProvider
        }

        fun navigateTo(route: String) {
            if (route == currentRoute) return
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val primaryNavItems = remember(strings) {
            listOf(
                NavItem(Routes.HOME, strings.navHome, Icons.Rounded.Home),
                NavItem(Routes.INCOME, strings.navIncome, Icons.Rounded.TrendingUp),
                NavItem(Routes.EXPENSES, strings.navExpenses, Icons.Rounded.TrendingDown),
                NavItem(Routes.PAYOUT, strings.navPayout, Icons.Rounded.AccountBalanceWallet),
                NavItem(Routes.REPORTS, strings.navReports, Icons.Rounded.Assessment)
            )
        }

        LiquidGradientBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 600.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.statusBars,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (currentRoute != Routes.HOME) {
                            TopAppBar(
                                title = { Text(routeTitle(currentRoute, strings, aiStrings)) },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { navController.popBackStack() },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backLabel)
                                    }
                                },
                                actions = {
                                    OnlineStatusPill(isOnline = isOnline)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    if (currentRoute != Routes.SETTINGS) {
                                        IconButton(
                                            onClick = { navigateTo(Routes.SETTINGS) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.Settings, contentDescription = strings.navSettings)
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color.Transparent,
                                    scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                )
                            )
                        }
                    },
                    bottomBar = {
                        if (!isWide) {
                            UnifiedFloatingDock(
                                items = primaryNavItems.map {
                                    FloatingDockItem(
                                        route = it.route,
                                        label = it.label,
                                        icon = it.icon
                                    )
                                },
                                selectedRoute = currentRoute,
                                onSelect = { navigateTo(it.route) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isWide) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                            ) {
                                primaryNavItems.forEach { item ->
                                    NavigationRailItem(
                                        selected = currentRoute == item.route,
                                        onClick = { navigateTo(item.route) },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) }
                                    )
                                }
                                NavigationRailItem(
                                    selected = currentRoute == Routes.SETTINGS,
                                    onClick = { navigateTo(Routes.SETTINGS) },
                                    icon = { Icon(Icons.Rounded.Settings, contentDescription = strings.navSettings) },
                                    label = { Text(strings.navSettings) }
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (val state = uiState) {
                                is UiState.Loading -> {
                                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                                }
                                is UiState.Error -> {
                                    GlassCard(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(24.dp)
                                    ) {
                                        Text(state.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                        Button(onClick = onSignOut) { Text(strings.signOut) }
                                    }
                                }
                                is UiState.Success -> {
                                    val data = state.data

                                    NavHost(
                                        navController = navController,
                                        startDestination = Routes.HOME,
                                        enterTransition = {
                                            fadeIn(tween(180)) + slideIntoContainer(
                                                AnimatedContentTransitionScope.SlideDirection.Start,
                                                tween(220)
                                            )
                                        },
                                        exitTransition = { fadeOut(tween(140)) },
                                        popEnterTransition = { fadeIn(tween(180)) },
                                        popExitTransition = {
                                            fadeOut(tween(140)) + slideOutOfContainer(
                                                AnimatedContentTransitionScope.SlideDirection.End,
                                                tween(220)
                                            )
                                        }
                                    ) {
                                        composable(Routes.HOME) {
                                            HomeScreen(
                                                data = data,
                                                isOnline = isOnline,
                                                liveShiftElapsedMillis = liveShiftElapsed,
                                                onStartShift = { viewModel.startLiveShift() },
                                                onStopShift = {
                                                    endingLiveShift = true
                                                    editingShift = null
                                                    showShiftSheet = true
                                                },
                                                onQuickAddIncome = {
                                                    editingIncome = null
                                                    showIncomeSheet = true
                                                },
                                                onQuickAddExpense = {
                                                    editingExpense = null
                                                    showExpenseSheet = true
                                                },
                                                onNavigate = { navigateTo(it) }
                                            )
                                        }

                                        composable(Routes.INCOME) {
                                            IncomeScreen(
                                                data = data,
                                                selectedDateFilterMillis = selectedDateFilterMillis,
                                                onSelectDateFilter = { viewModel.setSelectedDateFilter(it) },
                                                onAddIncome = {
                                                    editingIncome = null
                                                    showIncomeSheet = true
                                                },
                                                onEditIncome = { entry ->
                                                    editingIncome = entry
                                                    showIncomeSheet = true
                                                },
                                                onDeleteIncome = { entry ->
                                                    viewModel.deleteRecord("incomes", entry.id, strings.deletedMsg)
                                                }
                                            )
                                        }

                                        composable(Routes.EXPENSES) {
                                            ExpensesScreen(
                                                data = data,
                                                selectedDateFilterMillis = selectedDateFilterMillis,
                                                onSelectDateFilter = { viewModel.setSelectedDateFilter(it) },
                                                onAddExpense = {
                                                    editingExpense = null
                                                    showExpenseSheet = true
                                                },
                                                onEditExpense = { entry ->
                                                    editingExpense = entry
                                                    showExpenseSheet = true
                                                },
                                                onDeleteExpense = { entry ->
                                                    viewModel.deleteRecord("expenses", entry.id, strings.deletedMsg)
                                                },
                                                onOpenVehicle = { navigateTo(Routes.VEHICLE) }
                                            )
                                        }

                                        composable(Routes.VEHICLE) {
                                            VehicleScreen(
                                                data = data,
                                                onChangeVehicleClick = { showVehicleDialog = true },
                                                onLogPetrolExpense = { price, litres, tripKm ->
                                                    viewModel.saveExpense(
                                                        ExpenseEntry(
                                                            category = ExpenseCategory.PETROL.name,
                                                            amount = price * litres,
                                                            petrolPricePerLitre = price,
                                                            petrolLitres = litres,
                                                            tripKm = if (tripKm > 0.0) tripKm else null,
                                                            paid = true,
                                                            dateMillis = System.currentTimeMillis(),
                                                            notes = strings.catPetrol
                                                        ),
                                                        savedMsg = strings.savedMsg
                                                    )
                                                }
                                            )
                                        }

                                        composable(Routes.PAYOUT) {
                                            PayoutScreen(
                                                data = data,
                                                onAddPayout = {
                                                    editingPayout = null
                                                    showPayoutSheet = true
                                                },
                                                onMarkReceived = { viewModel.markPayoutReceived(it, strings.savedMsg) },
                                                onEditPayout = { entry ->
                                                    editingPayout = entry
                                                    showPayoutSheet = true
                                                },
                                                onDeletePayout = { entry ->
                                                    viewModel.deleteRecord("payouts", entry.id, strings.deletedMsg)
                                                }
                                            )
                                        }

                                        composable(Routes.HOURS) {
                                            WorkingHoursScreen(
                                                data = data,
                                                liveShiftElapsedMillis = liveShiftElapsed,
                                                onStartShift = { viewModel.startLiveShift() },
                                                onEndShift = {
                                                    endingLiveShift = true
                                                    editingShift = null
                                                    showShiftSheet = true
                                                },
                                                onAddManualShift = {
                                                    endingLiveShift = false
                                                    editingShift = null
                                                    showShiftSheet = true
                                                },
                                                onEditShift = { shift ->
                                                    endingLiveShift = false
                                                    editingShift = shift
                                                    showShiftSheet = true
                                                },
                                                onDeleteShift = { shift ->
                                                    viewModel.deleteRecord("shifts", shift.id, strings.deletedMsg)
                                                },
                                                onUpdateDailyHoursGoal = { hrs ->
                                                    viewModel.updateCustomDailyHoursGoal(hrs, strings.savedMsg)
                                                },
                                                onAddLeave = {
                                                    editingLeave = null
                                                    showLeaveSheet = true
                                                },
                                                onDeleteLeave = { leave ->
                                                    viewModel.deleteRecord("leaves", leave.id, strings.deletedMsg)
                                                }
                                            )
                                        }

                                        composable(Routes.REPORTS) {
                                            ReportsScreen(
                                                data = data,
                                                selectedTimeframe = selectedTimeframe,
                                                onSelectTimeframe = { viewModel.setReportTimeframe(it) }
                                            )
                                        }

                                        composable(Routes.SAVINGS) {
                                            SavingsScreen(
                                                data = data,
                                                onAddGoal = {
                                                    editingGoal = null
                                                    showGoalSheet = true
                                                },
                                                onContribute = { contributingGoal = it },
                                                onEditGoal = { goal ->
                                                    editingGoal = goal
                                                    showGoalSheet = true
                                                },
                                                onDeleteGoal = { goal ->
                                                    viewModel.deleteRecord("savingsGoals", goal.id, strings.deletedMsg)
                                                }
                                            )
                                        }

                                        composable(Routes.BILLS) {
                                            BillsScreen(
                                                data = data,
                                                onAddBill = {
                                                    editingBill = null
                                                    showBillSheet = true
                                                },
                                                onTogglePaid = { viewModel.toggleBillPaid(it, strings.savedMsg) },
                                                onEditBill = { bill ->
                                                    editingBill = bill
                                                    showBillSheet = true
                                                },
                                                onDeleteBill = { bill ->
                                                    viewModel.deleteRecord("bills", bill.id, strings.deletedMsg)
                                                }
                                            )
                                        }

                                        composable(Routes.HISTORY) {
                                            HistoryScreen(
                                                data = data,
                                                onEditIncome = {
                                                    editingIncome = it
                                                    showIncomeSheet = true
                                                },
                                                onEditExpense = {
                                                    editingExpense = it
                                                    showExpenseSheet = true
                                                },
                                                onEditPayout = {
                                                    editingPayout = it
                                                    showPayoutSheet = true
                                                },
                                                onDeleteRecord = { col, id ->
                                                    viewModel.deleteRecord(col, id, strings.deletedMsg)
                                                }
                                            )
                                        }

                                        composable(Routes.SETTINGS) {
                                            SettingsScreen(
                                                data = data,
                                                darkMode = darkMode,
                                                onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                                                onSelectLanguage = { code -> viewModel.updateLanguage(code) },
                                                onSaveProfile = { name, mobile, city, photo, clearPhoto, vName, odo ->
                                                    viewModel.updateProfileDetails(
                                                        displayName = name,
                                                        mobileNumber = mobile,
                                                        city = city,
                                                        photoUri = photo,
                                                        clearPhoto = clearPhoto,
                                                        vehicleName = vName,
                                                        odometerKm = odo,
                                                        savedMsg = strings.savedMsg
                                                    )
                                                },
                                                onChangeVehicleType = { showVehicleDialog = true },
                                                onTogglePlatform = { platform, enabled ->
                                                    viewModel.togglePlatformEnabled(platform, enabled)
                                                },
                                                onAddCustomPlatform = { name ->
                                                    viewModel.addCustomPlatform(name, strings.savedMsg)
                                                },
                                                onOpenReferralInvite = { showReferralDialog = true },
                                                onApplyReferralCode = { code ->
                                                    viewModel.applyReferralCode(code, strings.savedMsg)
                                                },
                                                onExportPdf = {
                                                    try {
                                                        createPdfLauncher.launch("DeliveryPartner_Report_${System.currentTimeMillis()}.pdf")
                                                    } catch (_: Exception) {
                                                        scope.launch {
                                                            viewModel.buildPdfBytes()?.let {
                                                                ExportManager.shareFile(context, "DeliveryPartner_Report.pdf", "application/pdf", it)
                                                            }
                                                        }
                                                    }
                                                },
                                                onExportExcel = {
                                                    try {
                                                        createCsvLauncher.launch("DeliveryPartner_Report_${System.currentTimeMillis()}.csv")
                                                    } catch (_: Exception) {
                                                        scope.launch {
                                                            viewModel.buildExcelCsvBytes()?.let {
                                                                ExportManager.shareFile(context, "DeliveryPartner_Report.csv", "text/csv", it)
                                                            }
                                                        }
                                                    }
                                                },
                                                onBackupJson = {
                                                    try {
                                                        createBackupLauncher.launch("DeliveryPartner_Backup_${System.currentTimeMillis()}.json")
                                                    } catch (_: Exception) {
                                                        scope.launch {
                                                            viewModel.buildBackupJsonBytes()?.let {
                                                                ExportManager.shareFile(context, "DeliveryPartner_Backup.json", "application/json", it)
                                                            }
                                                        }
                                                    }
                                                },
                                                onRestoreJson = {
                                                    restoreBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                                },
                                                onResetAccount = {
                                                    viewModel.resetAccountData(strings.resetDoneMsg)
                                                },
                                                onSignOut = onSignOut
                                            )
                                        }

                                        composable(Routes.AI_CHAT) {
                                            AiChatScreen(
                                                chatState = chatState,
                                                dashboardData = data,
                                                onSelectRole = { aiViewModel.selectChatRole(it) },
                                                onSendMessage = { prompt ->
                                                    aiViewModel.sendChatMessage(prompt, data)
                                                },
                                                onClearChat = { aiViewModel.clearActiveChat() }
                                            )
                                        }

                                        composable(Routes.MAPS_HUB) {
                                            MapsHubScreen(
                                                mapsState = mapsState,
                                                coordinates = currentCoords,
                                                dashboardData = data,
                                                languageCode = activeLangCode,
                                                onCoordinatesUpdated = { lat, lng ->
                                                    aiViewModel.updateCoordinates(lat, lng)
                                                },
                                                onSearchPlaces = { q, city, lang ->
                                                    aiViewModel.searchMapsPlaces(q, city, lang)
                                                }
                                            )
                                        }

                                        composable(Routes.MUSIC_STUDIO) {
                                            MusicStudioScreen(
                                                musicState = musicState,
                                                onSelectMode = { aiViewModel.selectMusicMode(it) },
                                                onGenerateMusic = { prompt, title ->
                                                    aiViewModel.generateMusic(prompt, title)
                                                },
                                                onTogglePlayPause = { aiViewModel.togglePlayPause(it) },
                                                onReplayTrack = { aiViewModel.playTrack(it) },
                                                onStopPlayback = { aiViewModel.stopPlayback() }
                                            )
                                        }
                                    }

                                    // Modal Sheets & Dialogs
                                    if (showVehicleDialog) {
                                        VehicleSelectionDialog(
                                            initialVehicleType = data.vehicleType,
                                            initialVehicleName = data.profile.vehicleName,
                                            initialOdometerKm = data.profile.odometerKm,
                                            dismissible = true,
                                            onConfirm = { vt, vName, odo ->
                                                viewModel.selectVehicleType(vt, vName, odo, strings.savedMsg)
                                                showVehicleDialog = false
                                            },
                                            onDismiss = { showVehicleDialog = false }
                                        )
                                    }

                                    if (showIncomeSheet) {
                                        IncomeEditorSheet(
                                            initial = editingIncome,
                                            platforms = data.enabledPlatforms,
                                            defaultDateMillis = selectedDateFilterMillis,
                                            onSave = { viewModel.saveIncome(it, strings.savedMsg) },
                                            onDismiss = { showIncomeSheet = false }
                                        )
                                    }

                                    if (showExpenseSheet) {
                                        ExpenseEditorSheet(
                                            initial = editingExpense,
                                            vehicleType = data.vehicleType,
                                            defaultDateMillis = selectedDateFilterMillis,
                                            onSave = { viewModel.saveExpense(it, strings.savedMsg) },
                                            onDismiss = { showExpenseSheet = false }
                                        )
                                    }

                                    if (showPayoutSheet) {
                                        PayoutEditorSheet(
                                            initial = editingPayout,
                                            platforms = data.enabledPlatforms,
                                            onSave = { viewModel.savePayout(it, strings.savedMsg) },
                                            onDismiss = { showPayoutSheet = false }
                                        )
                                    }

                                    if (showShiftSheet) {
                                        ShiftEditorSheet(
                                            initial = editingShift,
                                            platforms = data.enabledPlatforms,
                                            isEndingLiveShift = endingLiveShift,
                                            liveElapsedMinutes = (liveShiftElapsed / 60_000L).coerceAtLeast(1L),
                                            onSave = { viewModel.saveShift(it, strings.savedMsg) },
                                            onEndLiveShift = { km, plat, notes ->
                                                viewModel.endLiveShift(km, plat, notes, strings.savedMsg)
                                            },
                                            onDismiss = { showShiftSheet = false }
                                        )
                                    }

                                    if (showLeaveSheet) {
                                        LeaveEditorSheet(
                                            initial = editingLeave,
                                            onSave = { viewModel.saveLeave(it, strings.savedMsg) },
                                            onDismiss = { showLeaveSheet = false }
                                        )
                                    }

                                    if (showReferralDialog) {
                                        ReferralInviteDialog(
                                            referralCode = data.profile.referralCode,
                                            onSaveReferral = { viewModel.saveReferral(it, strings.savedMsg) },
                                            onDismiss = { showReferralDialog = false }
                                        )
                                    }

                                    if (showGoalSheet) {
                                        SavingsGoalEditorSheet(
                                            initial = editingGoal,
                                            onSave = { viewModel.saveSavingsGoal(it, strings.savedMsg) },
                                            onDismiss = { showGoalSheet = false }
                                        )
                                    }

                                    contributingGoal?.let { goal ->
                                        ContributeSavingsDialog(
                                            goal = goal,
                                            onConfirm = { amount -> viewModel.contributeToGoal(goal, amount, strings.savedMsg) },
                                            onDismiss = { contributingGoal = null }
                                        )
                                    }

                                    if (showBillSheet) {
                                        BillEditorSheet(
                                            initial = editingBill,
                                            onSave = { viewModel.saveBill(it, strings.savedMsg) },
                                            onDismiss = { showBillSheet = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun routeTitle(route: String, strings: AppStrings, aiStrings: AiFeatureStrings): String = when (route) {
    Routes.INCOME -> strings.navIncome
    Routes.EXPENSES -> strings.navExpenses
    Routes.VEHICLE -> strings.navVehicle
    Routes.PAYOUT -> strings.navPayout
    Routes.HOURS -> strings.navHours
    Routes.REPORTS -> strings.navReports
    Routes.SAVINGS -> strings.navSavings
    Routes.BILLS -> strings.navBills
    Routes.HISTORY -> strings.navHistory
    Routes.SETTINGS -> strings.navSettings
    Routes.AI_CHAT -> aiStrings.navAiCoach
    Routes.MAPS_HUB -> aiStrings.navMapsHub
    Routes.MUSIC_STUDIO -> aiStrings.navMusicStudio
    else -> strings.appName
}
