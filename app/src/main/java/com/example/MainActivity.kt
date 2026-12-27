package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.History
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.MainViewModel
import com.example.ui.PrimaryTab
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.BuildResultsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PlanPcScreen
import com.example.ui.screens.QuoteDetailScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.KingComputerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModel creation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            KingComputerTheme {
                KingPcPlannerApp()
            }
        }
    }
}

private data class NavTabMeta(
    val tab: PrimaryTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NAV_TABS = listOf(
    NavTabMeta(PrimaryTab.PLAN, Icons.Filled.Computer, Icons.Outlined.Computer, "nav_tab_plan"),
    NavTabMeta(PrimaryTab.HISTORY, Icons.Filled.History, Icons.Outlined.History, "nav_tab_history"),
    NavTabMeta(PrimaryTab.ADMIN, Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_tab_admin"),
)

@Composable
fun KingPcPlannerApp(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val showSplash by viewModel.showSplash.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val planUiState by viewModel.planUiState.collectAsStateWithLifecycle()
    val selectedTierIndex by viewModel.selectedTierIndex.collectAsStateWithLifecycle()
    val savedQuotesByTier by viewModel.savedQuotesByTier.collectAsStateWithLifecycle()
    val quotesHistory by viewModel.quotesHistory.collectAsStateWithLifecycle()
    val historyQuery by viewModel.historyQuery.collectAsStateWithLifecycle()
    val allParts by viewModel.allParts.collectAsStateWithLifecycle()
    val shopSettings by viewModel.shopSettings.collectAsStateWithLifecycle()
    val adminUnlocked by viewModel.adminUnlocked.collectAsStateWithLifecycle()
    val adminPinError by viewModel.adminPinError.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    val inStockCount = remember(allParts) { allParts.count { it.inStock } }

    AnimatedContent(
        targetState = showSplash,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "splash_transition",
    ) { splash ->
        if (splash) {
            SplashScreen(onFinished = viewModel::dismissSplash)
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 840.dp
                val showPrimaryNav = currentScreen == AppScreen.MainTabs

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showPrimaryNav && !useRail) {
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                NAV_TABS.forEach { meta ->
                                    val selected = activeTab == meta.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(meta.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) meta.selectedIcon else meta.unselectedIcon,
                                                contentDescription = meta.tab.label,
                                            )
                                        },
                                        label = { Text(meta.tab.label) },
                                        modifier = Modifier.testTag(meta.testTag),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding),
                    ) {
                        if (showPrimaryNav && useRail) {
                            NavigationRail(
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            ) {
                                NAV_TABS.forEach { meta ->
                                    val selected = activeTab == meta.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(meta.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) meta.selectedIcon else meta.unselectedIcon,
                                                contentDescription = meta.tab.label,
                                            )
                                        },
                                        label = { Text(meta.tab.label) },
                                        modifier = Modifier.testTag(meta.testTag),
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (val screen = currentScreen) {
                                AppScreen.BuildResults -> {
                                    BuildResultsScreen(
                                        uiState = planUiState,
                                        selectedTierIndex = selectedTierIndex,
                                        savedQuotesByTier = savedQuotesByTier,
                                        onBack = { viewModel.navigateBack() },
                                        onRetry = viewModel::retryAiPlan,
                                        onSelectTier = viewModel::selectTier,
                                        onSaveQuote = viewModel::saveCurrentBuild,
                                        onDownloadPdf = { opt, req ->
                                            viewModel.downloadPdfForBuild(context, opt, req)
                                        },
                                        onShareWhatsApp = { opt, req ->
                                            viewModel.shareWhatsAppForBuild(context, opt, req)
                                        },
                                    )
                                }

                                is AppScreen.QuoteDetail -> {
                                    QuoteDetailScreen(
                                        quote = screen.quote,
                                        onBack = { viewModel.navigateBack() },
                                        onDownloadPdf = { viewModel.downloadPdfForQuote(context, it) },
                                        onSharePdf = { viewModel.sharePdfForQuote(context, it) },
                                    )
                                }

                                AppScreen.MainTabs -> {
                                    when (activeTab) {
                                        PrimaryTab.PLAN -> {
                                            PlanPcScreen(
                                                form = formState,
                                                inStockCount = inStockCount,
                                                onNameChange = viewModel::updateCustomerName,
                                                onMobileChange = viewModel::updateCustomerMobile,
                                                onUseCaseSelect = viewModel::updateUseCase,
                                                onCustomNoteChange = viewModel::updateCustomUseNote,
                                                onBudgetSlider = viewModel::updateBudgetSlider,
                                                onBudgetText = viewModel::updateBudgetText,
                                                onBudgetPreset = viewModel::setBudgetPreset,
                                                onBrandSelect = viewModel::updatePreferredBrand,
                                                onToggleMonitor = viewModel::toggleMonitor,
                                                onToggleKeyboardMouse = viewModel::toggleKeyboardMouse,
                                                onToggleUps = viewModel::toggleUps,
                                                onToggleWifi = viewModel::toggleWifi,
                                                onToggleWindows = viewModel::toggleWindows,
                                                onPlanClick = viewModel::submitPlanRequest,
                                            )
                                        }

                                        PrimaryTab.HISTORY -> {
                                            HistoryScreen(
                                                quotes = quotesHistory,
                                                searchQuery = historyQuery,
                                                onSearchChange = viewModel::updateHistoryQuery,
                                                onOpenQuote = viewModel::openQuoteDetail,
                                                onDownloadPdf = { viewModel.downloadPdfForQuote(context, it) },
                                                onDeleteQuote = viewModel::deleteQuote,
                                            )
                                        }

                                        PrimaryTab.ADMIN -> {
                                            AdminScreen(
                                                unlocked = adminUnlocked,
                                                pinError = adminPinError,
                                                parts = allParts,
                                                settings = shopSettings,
                                                onVerifyPin = viewModel::verifyAdminPin,
                                                onLock = viewModel::lockAdmin,
                                                onSavePart = viewModel::savePart,
                                                onToggleStock = viewModel::togglePartStock,
                                                onDeletePart = viewModel::deletePart,
                                                onResetDefaultList = viewModel::resetDefaultRateList,
                                                onExportCsv = { uri -> viewModel.exportCsvToUri(context, uri) },
                                                onImportCsv = { uri, replace ->
                                                    viewModel.importCsvFromUri(context, uri, replace)
                                                },
                                                onSaveSettings = viewModel::saveShopSettings,
                                                onChangePin = viewModel::changeAdminPin,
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
}
