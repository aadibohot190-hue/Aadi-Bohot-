package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.AppStrings
import com.example.ui.components.AnimatedSplashOverlay
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AuthState
import com.example.viewmodel.MainViewModel

private data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

object Routes {
    const val DASHBOARD = "dashboard"
    const val BILLING = "billing"
    const val INVENTORY = "inventory"
    const val KHATA = "khata"
    const val MORE = "more"
    const val CUSTOMERS = "customers"
    const val PAYMENTS = "payments"
    const val OLD_GOLD = "old_gold"
    const val REPORTS = "reports"
    const val SECURITY = "security"
    const val BACKUP = "backup"
    const val SHOP_SETTINGS = "shop_settings"
    const val SETUP_GUIDE = "setup_guide"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            GanpatiJewellersTheme {
                GanpatiApp()
            }
        }
    }
}

@Composable
private fun GanpatiApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    var showSplash by remember { mutableStateOf(true) }

    val authState by vm.authState.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings = remember(settings.language) { AppStrings.forCode(settings.language) }

    LaunchedEffect(Unit) {
        vm.toastMessage.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        when (val auth = authState) {
            is AuthState.Loading -> {
                Box(Modifier.fillMaxSize().background(ObsidianBlack))
            }
            is AuthState.NeedsAdminSetup -> {
                FirstRunAdminSetupScreen(
                    strings = strings,
                    onCreateAdmin = vm::setupAdminAccount,
                    onToggleLanguage = vm::toggleLanguage
                )
            }
            is AuthState.Locked -> {
                PinLockScreen(
                    strings = strings,
                    onSubmitPin = vm::loginWithPin,
                    onToggleLanguage = vm::toggleLanguage
                )
            }
            is AuthState.Unlocked -> {
                MainWorkspace(vm = vm, strings = strings, currentStaff = auth.staff)
            }
        }

        AnimatedVisibility(visible = showSplash, exit = fadeOut()) {
            AnimatedSplashOverlay(onFinished = { showSplash = false })
        }
    }
}

@Composable
private fun MainWorkspace(
    vm: MainViewModel,
    strings: AppStrings,
    currentStaff: com.example.data.local.StaffAccountEntity
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.DASHBOARD

    val settings by vm.settings.collectAsStateWithLifecycle()
    val metrics by vm.metrics.collectAsStateWithLifecycle()
    val rates by vm.dailyRates.collectAsStateWithLifecycle()
    val customers by vm.customers.collectAsStateWithLifecycle()
    val inventory by vm.inventory.collectAsStateWithLifecycle()
    val movements by vm.stockMovements.collectAsStateWithLifecycle()
    val invoices by vm.invoices.collectAsStateWithLifecycle()
    val invoiceLines by vm.invoiceLines.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val exchanges by vm.oldGoldExchanges.collectAsStateWithLifecycle()
    val khata by vm.khataEntries.collectAsStateWithLifecycle()
    val expenses by vm.expenses.collectAsStateWithLifecycle()
    val suppliers by vm.suppliers.collectAsStateWithLifecycle()
    val karigars by vm.karigars.collectAsStateWithLifecycle()
    val staffList by vm.staffAccounts.collectAsStateWithLifecycle()
    val oldGoldDraft by vm.activeOldGoldDraftValue.collectAsStateWithLifecycle()

    val tabs = listOf(
        NavTab(Routes.DASHBOARD, strings.navDashboard, Icons.Outlined.Dashboard, Icons.Filled.Dashboard),
        NavTab(Routes.BILLING, strings.navBilling, Icons.Outlined.PointOfSale, Icons.Filled.PointOfSale),
        NavTab(Routes.INVENTORY, strings.navInventory, Icons.Outlined.Diamond, Icons.Filled.Diamond),
        NavTab(Routes.KHATA, strings.navKhata, Icons.Outlined.MenuBook, Icons.Filled.MenuBook),
        NavTab(Routes.MORE, strings.navMore, Icons.Outlined.GridView, Icons.Filled.GridView)
    )
    val isTopTab = tabs.any { it.route == currentRoute }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && isTopTab) {
                    NavigationBar(
                        containerColor = WarmCharcoal,
                        contentColor = ChampagneGold
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = BurnishedGold,
                                    unselectedIconColor = ChampagneMuted,
                                    unselectedTextColor = ChampagneMuted
                                )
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
            ) {
                if (useRail && isTopTab) {
                    NavigationRail(
                        containerColor = WarmCharcoal,
                        contentColor = ChampagneGold
                    ) {
                        Spacer(Modifier.weight(1f))
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = BurnishedGold,
                                    unselectedIconColor = ChampagneMuted,
                                    unselectedTextColor = ChampagneMuted
                                )
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.DASHBOARD,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            strings = strings,
                            settings = settings,
                            metrics = metrics,
                            rates = rates,
                            invoices = invoices,
                            payments = payments,
                            onUpdateRates = vm::updateRates,
                            onNavigateBilling = { navigateTab(Routes.BILLING) },
                            onNavigateCustomers = { navController.navigate(Routes.CUSTOMERS) },
                            onNavigateInventory = { navigateTab(Routes.INVENTORY) },
                            onNavigateOldGold = { navController.navigate(Routes.OLD_GOLD) },
                            onNavigatePayments = { navController.navigate(Routes.PAYMENTS) },
                            onNavigateReports = { navController.navigate(Routes.REPORTS) },
                            onToggleLanguage = vm::toggleLanguage,
                            onLockApp = vm::lockApp
                        )
                    }
                    composable(Routes.BILLING) {
                        BillingScreen(
                            strings = strings,
                            settings = settings,
                            rates = rates,
                            customers = customers,
                            inventory = inventory,
                            invoices = invoices,
                            invoiceLines = invoiceLines,
                            oldGoldDraftValue = oldGoldDraft,
                            onQuickAddCustomer = vm::saveCustomer,
                            onCreateInvoice = vm::createInvoice,
                            onDeleteInvoice = vm::deleteInvoice
                        )
                    }
                    composable(Routes.INVENTORY) {
                        InventoryScreen(
                            strings = strings,
                            inventory = inventory,
                            movements = movements,
                            onSaveItem = vm::saveInventoryItem,
                            onDeleteItem = vm::deleteInventoryItem,
                            onAdjustStock = vm::adjustStock
                        )
                    }
                    composable(Routes.KHATA) {
                        KhataScreen(
                            strings = strings,
                            khataEntries = khata,
                            expenses = expenses,
                            suppliers = suppliers,
                            karigars = karigars,
                            onAddKhata = vm::addKhataEntry,
                            onDeleteKhata = vm::deleteKhataEntry,
                            onAddExpense = vm::addExpense,
                            onDeleteExpense = vm::deleteExpense,
                            onAddSupplier = vm::addSupplier,
                            onDeleteSupplier = vm::deleteSupplier,
                            onAddKarigar = vm::addKarigar,
                            onDeleteKarigar = vm::deleteKarigar
                        )
                    }
                    composable(Routes.MORE) {
                        MoreHubScreen(
                            strings = strings,
                            settings = settings,
                            currentStaff = currentStaff,
                            onOpenCustomers = { navController.navigate(Routes.CUSTOMERS) },
                            onOpenPayments = { navController.navigate(Routes.PAYMENTS) },
                            onOpenOldGold = { navController.navigate(Routes.OLD_GOLD) },
                            onOpenReports = { navController.navigate(Routes.REPORTS) },
                            onOpenSecurity = { navController.navigate(Routes.SECURITY) },
                            onOpenBackup = { navController.navigate(Routes.BACKUP) },
                            onOpenShopSettings = { navController.navigate(Routes.SHOP_SETTINGS) },
                            onOpenSetupGuide = { navController.navigate(Routes.SETUP_GUIDE) },
                            onToggleLanguage = vm::toggleLanguage,
                            onLockApp = vm::lockApp
                        )
                    }
                    composable(Routes.CUSTOMERS) {
                        CustomersScreen(
                            strings = strings,
                            settings = settings,
                            customers = customers,
                            invoices = invoices,
                            payments = payments,
                            khataEntries = khata,
                            onSaveCustomer = vm::saveCustomer,
                            onDeleteCustomer = vm::deleteCustomer,
                            onRecordPayment = vm::recordPayment,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.PAYMENTS) {
                        PaymentsScreen(
                            strings = strings,
                            settings = settings,
                            customers = customers,
                            invoices = invoices,
                            payments = payments,
                            onRecordPayment = vm::recordPayment,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.OLD_GOLD) {
                        OldGoldExchangeScreen(
                            strings = strings,
                            rates = rates,
                            exchanges = exchanges,
                            onSaveExchange = vm::saveOldGoldExchange,
                            onDeleteExchange = vm::deleteOldGoldExchange,
                            onApplyToBilling = { v ->
                                vm.setOldGoldDraftForBilling(v)
                                navigateTab(Routes.BILLING)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.REPORTS) {
                        ReportsScreen(
                            strings = strings,
                            settings = settings,
                            metrics = metrics,
                            invoices = invoices,
                            expenses = expenses,
                            inventory = inventory,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.SECURITY) {
                        SecurityStaffScreen(
                            strings = strings,
                            settings = settings,
                            staffList = staffList,
                            onTogglePinLock = vm::setPinLockEnabled,
                            onSaveStaff = vm::addOrUpdateStaff,
                            onDeleteStaff = vm::deleteStaff,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.BACKUP) {
                        BackupRestoreScreen(
                            strings = strings,
                            settings = settings,
                            onToggleAutoBackup = vm::setAutoBackupEnabled,
                            onRunLocalBackup = vm::runLocalBackupNow,
                            onExportBackupJson = vm::exportBackupJson,
                            onRestoreBackupJson = vm::restoreBackupJson,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.SHOP_SETTINGS) {
                        ShopSettingsScreen(
                            strings = strings,
                            settings = settings,
                            onSave = vm::updateShopProfile,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.SETUP_GUIDE) {
                        SetupGuideScreen(
                            strings = strings,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
