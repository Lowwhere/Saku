package com.saku.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.saku.app.data.TransactionType
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.screens.BudgetsScreen
import com.saku.app.ui.screens.CategoriesScreen
import com.saku.app.ui.screens.HomeScreen
import com.saku.app.ui.screens.ReportsScreen
import com.saku.app.ui.screens.SettingsScreen
import com.saku.app.ui.screens.TransactionEditorScreen
import com.saku.app.ui.screens.TransactionsScreen
import com.saku.app.ui.screens.WalletsScreen
import com.saku.app.ui.theme.saku
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val TRANSACTIONS = "transactions"
    const val BUDGETS = "budgets"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val WALLETS = "wallets"
    const val CATEGORIES = "categories"
    const val EDITOR = "editor?txId={txId}&type={type}"

    fun editor(txId: Long = -1L, type: TransactionType = TransactionType.EXPENSE): String =
        "editor?txId=$txId&type=${type.name}"
}

private data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Beranda", Icons.Rounded.Home),
    BottomItem(Routes.TRANSACTIONS, "Transaksi", Icons.Rounded.ReceiptLong),
    BottomItem(Routes.BUDGETS, "Anggaran", Icons.Rounded.Savings),
    BottomItem(Routes.REPORTS, "Laporan", Icons.Rounded.BarChart)
)

@Composable
fun SakuApp(viewModel: SakuViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = bottomItems.any { it.route == currentRoute }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface
                )
            }
        },
        bottomBar = {
            if (isTopLevel) {
                SakuBottomBar(
                    currentRoute = currentRoute,
                    onSelect = ::navigateTopLevel,
                    onCreate = { navController.navigate(Routes.editor(type = TransactionType.EXPENSE)) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(durationMillis = 170)) },
            exitTransition = { fadeOut(animationSpec = tween(durationMillis = 110)) },
            popEnterTransition = { fadeIn(animationSpec = tween(durationMillis = 170)) },
            popExitTransition = { fadeOut(animationSpec = tween(durationMillis = 110)) }
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onQuickAction = { type -> navController.navigate(Routes.editor(type = type)) },
                    onOpenBudgets = { navigateTopLevel(Routes.BUDGETS) },
                    onSeeAllTransactions = { navigateTopLevel(Routes.TRANSACTIONS) },
                    onEditTransaction = { id -> navController.navigate(Routes.editor(txId = id)) }
                )
            }
            composable(Routes.TRANSACTIONS) {
                TransactionsScreen(
                    viewModel = viewModel,
                    onEditTransaction = { id -> navController.navigate(Routes.editor(txId = id)) },
                    onAddTransaction = { navController.navigate(Routes.editor(type = TransactionType.EXPENSE)) }
                )
            }
            composable(Routes.BUDGETS) {
                BudgetsScreen(viewModel = viewModel)
            }
            composable(Routes.REPORTS) {
                ReportsScreen(
                    viewModel = viewModel,
                    onAddTransaction = {
                        navController.navigate(Routes.editor(type = TransactionType.EXPENSE))
                    }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenWallets = { navController.navigate(Routes.WALLETS) },
                    onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                    showMessage = showMessage
                )
            }
            composable(Routes.WALLETS) {
                WalletsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    showMessage = showMessage
                )
            }
            composable(Routes.CATEGORIES) {
                CategoriesScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    showMessage = showMessage
                )
            }
            composable(
                route = Routes.EDITOR,
                arguments = listOf(
                    navArgument("txId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("type") { type = NavType.StringType; defaultValue = "EXPENSE" }
                )
            ) { entry ->
                val txId = entry.arguments?.getLong("txId") ?: -1L
                val typeName = entry.arguments?.getString("type") ?: TransactionType.EXPENSE.name
                val initialType = runCatching { TransactionType.valueOf(typeName) }
                    .getOrDefault(TransactionType.EXPENSE)
                TransactionEditorScreen(
                    viewModel = viewModel,
                    transactionId = txId,
                    initialType = if (txId > 0) null else initialType,
                    onClose = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun SakuBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    onCreate: () -> Unit
) {
    val colors = MaterialTheme.saku
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, colors.cardBorder),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomItems.take(2).forEach { item ->
                    BottomTab(item = item, selected = currentRoute == item.route, onClick = { onSelect(item.route) })
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onCreate)
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(colors.brandSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Catat transaksi",
                            tint = colors.onBrand,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Catat",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                bottomItems.drop(2).forEach { item ->
                    BottomTab(item = item, selected = currentRoute == item.route, onClick = { onSelect(item.route) })
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BottomTab(
    item: BottomItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(32.dp)
                .width(if (selected) 52.dp else 36.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
