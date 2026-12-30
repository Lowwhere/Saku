package com.saku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saku.app.R
import com.saku.app.data.TransactionType
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.components.EmptyState
import com.saku.app.ui.components.IconBadge
import com.saku.app.ui.components.SakuCard
import com.saku.app.ui.components.SakuDivider
import com.saku.app.ui.components.SectionHeader
import com.saku.app.ui.components.TransactionRow
import com.saku.app.ui.theme.AmountHeroStyle
import com.saku.app.ui.theme.saku
import com.saku.app.util.MonthPeriod
import com.saku.app.util.budgetStatuses
import com.saku.app.util.expenseIn
import com.saku.app.util.formatPercent
import com.saku.app.util.formatRupiah
import com.saku.app.util.greetingForHour
import com.saku.app.util.incomeIn
import com.saku.app.util.totalBalance
import java.time.LocalTime

@Composable
fun HomeScreen(
    viewModel: SakuViewModel,
    onOpenSettings: () -> Unit,
    onQuickAction: (TransactionType) -> Unit,
    onOpenBudgets: () -> Unit,
    onSeeAllTransactions: () -> Unit,
    onEditTransaction: (Long) -> Unit
) {
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val hideBalance by viewModel.hideBalance.collectAsStateWithLifecycle()

    val period = remember { MonthPeriod.now() }
    val greeting = remember { greetingForHour(LocalTime.now().hour) }
    val walletsById = remember(wallets) { wallets.associateBy { it.id } }
    val categoriesById = remember(categories) { categories.associateBy { it.id } }
    val income = remember(transactions, period) { transactions.incomeIn(period) }
    val expense = remember(transactions, period) { transactions.expenseIn(period) }
    val total = remember(wallets, transactions) { totalBalance(wallets, transactions) }
    val recent = remember(transactions) { transactions.take(5) }
    val budgetStats = remember(budgets, categories, transactions, period) {
        budgetStatuses(budgets, categories, transactions, period)
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            HomeHeader(greeting = greeting, onOpenSettings = onOpenSettings)
        }

        item(key = "balance") {
            BalanceCard(
                total = total,
                income = income,
                expense = expense,
                period = period,
                hideBalance = hideBalance,
                onToggleHide = viewModel::toggleHideBalance
            )
        }

        item(key = "quick") {
            QuickActions(
                onIncome = { onQuickAction(TransactionType.INCOME) },
                onExpense = { onQuickAction(TransactionType.EXPENSE) },
                onTransfer = { onQuickAction(TransactionType.TRANSFER) },
                onBudgets = onOpenBudgets
            )
        }

        if (budgetStats.isNotEmpty()) {
            item(key = "budget") {
                BudgetHighlight(
                    period = period,
                    stats = budgetStats,
                    onOpenBudgets = onOpenBudgets
                )
            }
        }

        item(key = "recent") {
            Column {
                SectionHeader(
                    title = "Transaksi terbaru",
                    actionText = if (recent.isNotEmpty()) "Lihat semua" else null,
                    onActionClick = onSeeAllTransactions
                )
                Spacer(Modifier.height(8.dp))
                if (recent.isEmpty()) {
                    SakuCard(contentPadding = PaddingValues(0.dp)) {
                        EmptyState(
                            icon = Icons.Rounded.ReceiptLong,
                            title = "Belum ada transaksi",
                            message = "Belum ada transaksi yang tercatat.",
                            actionText = "Catat transaksi",
                            onAction = { onQuickAction(TransactionType.EXPENSE) }
                        )
                    }
                } else {
                    SakuCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                        recent.forEachIndexed { index, transaction ->
                            TransactionRow(
                                transaction = transaction,
                                walletsById = walletsById,
                                categoriesById = categoriesById,
                                onClick = { onEditTransaction(transaction.id) }
                            )
                            if (index < recent.lastIndex) {
                                SakuDivider(Modifier.padding(horizontal = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(greeting: String, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_saku_logo),
            contentDescription = "Logo Saku",
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Saku",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = greeting,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            onClick = onOpenSettings,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.saku.cardBorder)
        ) {
            Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Pengaturan",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun BalanceCard(
    total: Long,
    income: Long,
    expense: Long,
    period: MonthPeriod,
    hideBalance: Boolean,
    onToggleHide: () -> Unit
) {
    val colors = MaterialTheme.saku
    val balanceText = if (hideBalance) "Rp ••••••••" else formatRupiah(total)
    val balanceFontSize = when {
        hideBalance -> 32.sp
        balanceText.length > 17 -> 24.sp
        balanceText.length > 14 -> 28.sp
        else -> 32.sp
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(colors.brandSurface)
    ) {
        Column(modifier = Modifier.padding(start = 22.dp, end = 16.dp, top = 20.dp, bottom = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total saldo",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onBrandMuted
                    )
                    Text(
                        text = "Semua dompet · ${period.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onBrandMuted.copy(alpha = 0.78f)
                    )
                }
                IconButton(onClick = onToggleHide) {
                    Icon(
                        imageVector = if (hideBalance) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (hideBalance) "Tampilkan saldo" else "Sembunyikan saldo",
                        tint = colors.onBrand,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = balanceText,
                style = AmountHeroStyle.copy(fontSize = balanceFontSize, lineHeight = balanceFontSize * 1.18f),
                color = colors.onBrand,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OnBrandSummary(
                    label = "Pemasukan",
                    amount = income,
                    icon = Icons.Rounded.ArrowDownward,
                    hidden = hideBalance,
                    modifier = Modifier.weight(1f)
                )
                OnBrandSummary(
                    label = "Pengeluaran",
                    amount = expense,
                    icon = Icons.Rounded.ArrowUpward,
                    hidden = hideBalance,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun OnBrandSummary(
    label: String,
    amount: Long,
    icon: ImageVector,
    hidden: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.saku
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = colors.onBrand.copy(alpha = 0.10f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(colors.onBrand.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onBrand,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onBrandMuted.copy(alpha = 0.85f),
                    maxLines = 1
                )
                Text(
                    text = if (hidden) "Rp ••••" else formatRupiah(amount),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.onBrand,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickActions(
    onIncome: () -> Unit,
    onExpense: () -> Unit,
    onTransfer: () -> Unit,
    onBudgets: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.saku.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            QuickAction(
                label = "Pemasukan",
                icon = Icons.Rounded.ArrowDownward,
                onClick = onIncome,
                modifier = Modifier.weight(1f)
            )
            QuickAction(
                label = "Pengeluaran",
                icon = Icons.Rounded.ArrowUpward,
                onClick = onExpense,
                modifier = Modifier.weight(1f)
            )
            QuickAction(
                label = "Transfer",
                icon = Icons.Rounded.SwapHoriz,
                onClick = onTransfer,
                modifier = Modifier.weight(1f)
            )
            QuickAction(
                label = "Anggaran",
                icon = Icons.Rounded.Savings,
                onClick = onBudgets,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BudgetHighlight(
    period: MonthPeriod,
    stats: List<com.saku.app.util.BudgetStatus>,
    onOpenBudgets: () -> Unit
) {
    val colors = MaterialTheme.saku
    if (stats.isEmpty()) return

    val totalBudget = stats.sumOf { it.amount }
    val totalSpent = stats.sumOf { it.spent }
    val remaining = totalBudget - totalSpent
    val progress = if (totalBudget > 0) totalSpent.toFloat() / totalBudget else 0f
    val accent = when {
        progress > 1f -> colors.expense
        progress >= 0.75f -> colors.warning
        else -> colors.income
    }

    SakuCard(onClick = onOpenBudgets, contentPadding = PaddingValues(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(
                icon = Icons.Rounded.Savings,
                tint = MaterialTheme.colorScheme.primary,
                size = 44.dp,
                iconSize = 21.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Anggaran ${period.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (remaining >= 0) "Sisa ${formatRupiah(remaining)}" else "Lebih ${formatRupiah(-remaining)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = formatPercent(progress),
                style = MaterialTheme.typography.titleMedium,
                color = accent
            )
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Terpakai ${formatRupiah(totalSpent)} dari ${formatRupiah(totalBudget)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
