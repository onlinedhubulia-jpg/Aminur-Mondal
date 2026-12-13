package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.CatalogSectionFilter
import com.example.ui.screens.CalculatorAndSafetyScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.EstimateRequestScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.SafetyScreen
import com.example.ui.screens.ServiceDetailScreen
import com.example.ui.theme.AryaElectricTheme
import com.example.viewmodel.AryaElectricViewModel

object AryaRoutes {
    const val OVERVIEW = "overview"
    const val CATALOG = "catalog"
    const val SERVICE_DETAIL = "service_detail/{serviceId}"
    const val SAFETY = "safety"
    const val CALCULATOR = "calculator"
    const val CONTACT = "contact"
    const val ESTIMATE_REQUEST = "estimate_request"

    fun serviceDetail(serviceId: String) = "service_detail/$serviceId"
}

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AryaElectricTheme {
                AryaElectricApp()
            }
        }
    }
}

@Composable
fun AryaElectricApp(
    viewModel: AryaElectricViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val tabs = listOf(
        BottomNavTab(
            route = AryaRoutes.OVERVIEW,
            labelRes = R.string.nav_home,
            selectedIcon = Icons.Filled.ElectricBolt,
            unselectedIcon = Icons.Outlined.ElectricBolt
        ),
        BottomNavTab(
            route = AryaRoutes.CATALOG,
            labelRes = R.string.nav_catalog,
            selectedIcon = Icons.Filled.Inventory2,
            unselectedIcon = Icons.Outlined.Inventory2
        ),
        BottomNavTab(
            route = AryaRoutes.SAFETY,
            labelRes = R.string.nav_safety,
            selectedIcon = Icons.Filled.Shield,
            unselectedIcon = Icons.Outlined.Shield
        ),
        BottomNavTab(
            route = AryaRoutes.CALCULATOR,
            labelRes = R.string.nav_tools,
            selectedIcon = Icons.Filled.Calculate,
            unselectedIcon = Icons.Outlined.Calculate
        ),
        BottomNavTab(
            route = AryaRoutes.CONTACT,
            labelRes = R.string.nav_support,
            selectedIcon = Icons.Filled.Call,
            unselectedIcon = Icons.Outlined.Call
        )
    )

    val showTopLevelNav = currentRoute != null &&
        !currentRoute.startsWith("service_detail") &&
        currentRoute != AryaRoutes.ESTIMATE_REQUEST

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showTopLevelNav && !useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val label = stringResource(id = tab.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("bottom_nav_${tab.route}")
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
                    if (showTopLevelNav && useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val label = stringResource(id = tab.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("rail_nav_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(
                                if (showTopLevelNav) {
                                    Modifier.windowInsetsPadding(WindowInsets.statusBars)
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AryaRoutes.OVERVIEW,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)
                        ) {
                            composable(AryaRoutes.OVERVIEW) {
                                OverviewScreen(
                                    uiState = uiState,
                                    onNavigateToServices = { category ->
                                        viewModel.selectCatalogSection(CatalogSectionFilter.ALL)
                                        viewModel.selectServiceCategory(category)
                                        navigateTopLevel(AryaRoutes.CATALOG)
                                    },
                                    onOpenServiceDetail = { serviceId ->
                                        navController.navigate(AryaRoutes.serviceDetail(serviceId))
                                    },
                                    onNavigateToCalculator = {
                                        viewModel.selectCalculatorSubTab(0)
                                        navigateTopLevel(AryaRoutes.CALCULATOR)
                                    },
                                    onOpenSafetyGuides = {
                                        navigateTopLevel(AryaRoutes.SAFETY)
                                    },
                                    onNavigateToFaqs = {
                                        viewModel.selectCalculatorSubTab(1)
                                        navigateTopLevel(AryaRoutes.CALCULATOR)
                                    },
                                    onNavigateToQuote = {
                                        navController.navigate(AryaRoutes.ESTIMATE_REQUEST)
                                    }
                                )
                            }

                            composable(AryaRoutes.CATALOG) {
                                CatalogScreen(
                                    uiState = uiState,
                                    onSelectSection = viewModel::selectCatalogSection,
                                    onSelectServiceCategory = viewModel::selectServiceCategory,
                                    onSelectProductCategory = viewModel::selectProductCategory,
                                    onSearchQueryChange = viewModel::updateServiceSearchQuery,
                                    onOpenServiceDetail = { serviceId ->
                                        navController.navigate(AryaRoutes.serviceDetail(serviceId))
                                    },
                                    onRequestQuoteForService = { chosen ->
                                        viewModel.prefillQuoteForService(chosen.title)
                                        navController.navigate(AryaRoutes.ESTIMATE_REQUEST)
                                    },
                                    onOpenProductSheet = viewModel::openProductDetails,
                                    onInquireProduct = { product ->
                                        viewModel.prefillQuoteForProduct(product)
                                        navController.navigate(AryaRoutes.ESTIMATE_REQUEST)
                                    }
                                )
                            }

                            composable(
                                route = AryaRoutes.SERVICE_DETAIL,
                                arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
                            ) { entry ->
                                val serviceId = entry.arguments?.getString("serviceId").orEmpty()
                                val service = viewModel.getServiceById(serviceId)
                                    ?: uiState.allServices.first()
                                ServiceDetailScreen(
                                    service = service,
                                    phoneDial = uiState.company.phoneDial,
                                    onBack = { navController.popBackStack() },
                                    onRequestQuoteForService = { chosen ->
                                        viewModel.prefillQuoteForService(chosen.title)
                                        navController.navigate(AryaRoutes.ESTIMATE_REQUEST)
                                    }
                                )
                            }

                            composable(AryaRoutes.SAFETY) {
                                SafetyScreen(
                                    uiState = uiState,
                                    onBack = null,
                                    onSelectCategory = viewModel::selectSafetyCategory,
                                    onToggleProcedureStep = viewModel::toggleProcedureStep,
                                    onResetProcedureSteps = viewModel::resetProcedureSteps,
                                    onRequestSafetyAudit = {
                                        viewModel.prefillQuoteForService("Safety Inspection, GFCI & Rewiring")
                                        navController.navigate(AryaRoutes.ESTIMATE_REQUEST)
                                    }
                                )
                            }

                            composable(AryaRoutes.CALCULATOR) {
                                CalculatorAndSafetyScreen(
                                    uiState = uiState,
                                    onSelectSubTab = viewModel::selectCalculatorSubTab,
                                    onSelectPanelAmps = viewModel::selectPanelAmps,
                                    onToggleAppliance = viewModel::toggleAppliance,
                                    onSendEstimateToQuote = {
                                        viewModel.prefillQuoteFromCalculator()
                                        navController.navigate(AryaRoutes.ESTIMATE_REQUEST)
                                    },
                                    onOpenSafetyScreen = {
                                        navigateTopLevel(AryaRoutes.SAFETY)
                                    },
                                    onSearchFaqChange = viewModel::updateFaqSearchQuery,
                                    onSelectSupportTopic = viewModel::selectSupportTopic,
                                    onToggleTroubleshooting = viewModel::toggleTroubleshooting,
                                    onToggleFaq = viewModel::toggleFaq,
                                    onAskSupportQuestion = { question ->
                                        viewModel.prefillQuoteWithQuestion(question)
                                        navController.navigate(AryaRoutes.ESTIMATE_REQUEST)
                                    }
                                )
                            }

                            composable(AryaRoutes.CONTACT) {
                                ContactScreen(
                                    uiState = uiState,
                                    onOpenEstimateForm = {
                                        navController.navigate(AryaRoutes.ESTIMATE_REQUEST)
                                    },
                                    onOpenSafetyGuides = {
                                        navigateTopLevel(AryaRoutes.SAFETY)
                                    },
                                    onDownloadStatusChange = viewModel::setQuoteDownloadStatus
                                )
                            }

                            composable(AryaRoutes.ESTIMATE_REQUEST) {
                                EstimateRequestScreen(
                                    uiState = uiState,
                                    onBack = { navController.popBackStack() },
                                    onToggleServiceSelection = viewModel::toggleQuoteServiceSelection,
                                    onUpdateQuoteForm = viewModel::updateQuoteForm,
                                    onSubmitQuote = viewModel::submitQuoteInquiry,
                                    onDownloadStatusChange = viewModel::setQuoteDownloadStatus
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
