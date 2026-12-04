package vn.amaz.loanremind.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.YearMonth
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import vn.amaz.loanremind.core.ui.AppBottomNavigation
import vn.amaz.loanremind.core.ui.BottomNavItem
import vn.amaz.loanremind.feature.contacts.ContactsScreen
import vn.amaz.loanremind.feature.history.HistoryScreen
import vn.amaz.loanremind.feature.home.HomeScreen
import vn.amaz.loanremind.feature.home.HomeUiState
import vn.amaz.loanremind.data.local.DatabaseProvider
import vn.amaz.loanremind.feature.settings.SettingsScreen
import vn.amaz.loanremind.feature.workflow.WorkflowScreen
import vn.amaz.loanremind.feature.workflow.DocumentImportScreen
import vn.amaz.loanremind.feature.workflow.FinancialReviewScreen
import vn.amaz.loanremind.feature.workflow.MessageReviewScreen
import vn.amaz.loanremind.feature.workflow.SmsDeliveryScreen
import vn.amaz.loanremind.feature.workflow.ZaloDeliveryScreen

private object Routes {
    const val Home = "home"
    const val Contacts = "contacts"
    const val History = "history"
    const val Settings = "settings"
    const val Workflow = "workflow/{step}"
    fun workflow(step: Int) = "workflow/$step"
}

@Composable
fun LoanRemindNavigation(modifier: Modifier = Modifier, navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val statements by database.monthlyStatementDao().observeAll().collectAsState(initial = emptyList())
    val currentPeriod = YearMonth.now()
    val currentStatement = statements.firstOrNull { it.period == currentPeriod.toString() }
    val homeState = HomeUiState(
        periodLabel = "Tháng ${currentPeriod.monthValue.toString().padStart(2, '0')}, ${currentPeriod.year}",
        deadlineLabel = currentStatement?.let { LocalDate.ofEpochDay(it.deadlineEpochDay).let { date -> "${date.dayOfMonth.toString().padStart(2, '0')}/${date.monthValue.toString().padStart(2, '0')}/${date.year}" } }
            ?: "03/${currentPeriod.monthValue.toString().padStart(2, '0')}/${currentPeriod.year}",
        statementExists = currentStatement != null,
        statementStatus = currentStatement?.status,
    )
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val route = currentBackStackEntry?.destination?.route
    val primaryRoutes = setOf(Routes.Home, Routes.Contacts, Routes.History)
    val bottomItems = listOf(
        BottomNavItem("Trang chủ", Icons.Outlined.Home, "Trang chủ"),
        BottomNavItem("Danh bạ", Icons.Outlined.People, "Danh bạ"),
        BottomNavItem("Lịch sử", Icons.Outlined.History, "Lịch sử"),
    )

    androidx.compose.material3.Scaffold(
        modifier = modifier,
        bottomBar = {
            if (route in primaryRoutes) {
                AppBottomNavigation(bottomItems, bottomItems.indexOfFirst { it.destination() == route }.coerceAtLeast(0)) { index ->
                    navController.navigate(bottomItems[index].destination()) {
                        launchSingleTop = true
                        popUpTo(Routes.Home) { saveState = true }
                        restoreState = true
                    }
                }
            }
        },
    ) { paddingValues ->
        NavHost(navController, startDestination = Routes.Home, modifier = Modifier.padding(paddingValues)) {
            composable(Routes.Home) {
                HomeScreen(
                    onStartWorkflow = { navController.navigate(Routes.workflow(1)) },
                    onOpenSettings = { navController.navigate(Routes.Settings) },
                    state = homeState,
                )
            }
            composable(Routes.Contacts) { ContactsScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.History) { HistoryScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.Settings) { SettingsScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.Workflow) { entry ->
                val step = entry.arguments?.getString("step")?.toIntOrNull() ?: 1
                if (step == 1) {
                    DocumentImportScreen(
                        onBack = { navController.popBackStack() },
                        onContinue = { navController.navigate(Routes.workflow(2)) },
                    )
                } else if (step == 2) {
                    FinancialReviewScreen(onBack = { navController.popBackStack() }, onNext = { navController.navigate(Routes.workflow(3)) })
                } else if (step == 3) {
                    MessageReviewScreen(onBack = { navController.popBackStack() })
                } else if (step == 4) {
                    SmsDeliveryScreen(onBack = { navController.popBackStack() }, onOpenZalo = { navController.navigate("zalo") })
                } else {
                    WorkflowScreen(step = step, onBack = { navController.popBackStack() }, onNext = { nextStep ->
                        if (nextStep <= 4) navController.navigate(Routes.workflow(nextStep)) else navController.popBackStack(Routes.Home, false)
                    })
                }
            }
            composable("zalo") { ZaloDeliveryScreen(onBack = { navController.popBackStack() }) }
        }
    }
}

private fun BottomNavItem.destination(): String = when (label) {
    "Trang chủ" -> Routes.Home
    "Danh bạ" -> Routes.Contacts
    else -> Routes.History
}
