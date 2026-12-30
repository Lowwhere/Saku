package com.saku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saku.app.data.Transaction
import com.saku.app.data.TransactionType
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.components.EmptyState
import com.saku.app.ui.components.IconBadge
import com.saku.app.ui.components.MonthSwitcher
import com.saku.app.ui.components.SakuCard
import com.saku.app.ui.components.SakuDivider
import com.saku.app.ui.components.TransactionRow
import com.saku.app.ui.theme.AmountMediumStyle
import com.saku.app.ui.theme.saku
import com.saku.app.util.MonthPeriod
import com.saku.app.util.expenseIn
import com.saku.app.util.formatDateHeader
import com.saku.app.util.formatRupiah
import com.saku.app.util.incomeIn
import com.saku.app.util.inPeriod
import kotlin.math.abs

private enum class TransactionFilter(val label: String) {
    ALL("Semua"),
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran"),
    TRANSFER("Transfer")
}

@Composable
fun TransactionsScreen(
    viewModel: SakuViewModel,
    onEditTransaction: (Long) -> Unit,
    onAddTransaction: () -> Unit
) {
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    val currentPeriod = remember { MonthPeriod.now() }
    var year by rememberSaveable { mutableIntStateOf(currentPeriod.year) }
    var month by rememberSaveable { mutableIntStateOf(currentPeriod.month) }
    val period = MonthPeriod(year, month)

    var filterName by rememberSaveable { mutableStateOf(TransactionFilter.ALL.name) }
    val filter = TransactionFilter.valueOf(filterName)
    var query by rememberSaveable { mutableStateOf("") }

    val walletsById = remember(wallets) { wallets.associateBy { it.id } }
    val categoriesById = remember(categories) { categories.associateBy { it.id } }

    val monthly = remember(transactions, period) { transactions.inPeriod(period) }
    val income = remember(transactions, period) { transactions.incomeIn(period) }
    val expense = remember(transactions, period) { transactions.expenseIn(period) }

    val filtered = remember(monthly, filter, query, categoriesById, walletsById) {
        val needle = query.trim()
        monthly.filter { tx ->
            val matchesType = when (filter) {
                TransactionFilter.ALL -> true
                TransactionFilter.INCOME -> tx.type == TransactionType.INCOME
                TransactionFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
                TransactionFilter.TRANSFER -> tx.type == TransactionType.TRANSFER
            }
            if (!matchesType) return@filter false
            if (needle.isEmpty()) return@filter true
            val categoryName = tx.categoryId?.let { categoriesById[it]?.name }.orEmpty()
            val walletName = walletsById[tx.walletId]?.name.orEmpty()
            val destinationName = tx.toWalletId?.let { walletsById[it]?.name }.orEmpty()
            listOf(tx.note, categoryName, walletName, destinationName, tx.amount.toString())
                .any { it.contains(needle, ignoreCase = true) }
        }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.dateEpochDay }.toList() }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = "Transaksi",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Semua catatan uang masuk dan keluar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                    onClear = { query = "" }
                )
            }
        }

        item(key = "month") {
            MonthSwitcher(
                period = period,
                onPrevious = {
                    val prev = period.previous()
                    year = prev.year
                    month = prev.month
                },
                onNext = {
                    val next = period.next()
                    year = next.year
                    month = next.month
                },
                canGoNext = period < currentPeriod
            )
        }

        item(key = "summary") {
            MonthSummaryCard(income = income, expense = expense)
        }

        item(key = "filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransactionFilter.entries.forEach { item ->
                    val selected = item == filter
                    ChoicePill(
                        label = item.label,
                        selected = selected,
                        onClick = { filterName = item.name }
                    )
                }
            }
        }

        when {
            monthly.isEmpty() -> {
                item(key = "empty-month") {
                    SakuCard(contentPadding = PaddingValues(0.dp)) {
                        EmptyState(
                            icon = Icons.Rounded.ReceiptLong,
                            title = "Belum ada transaksi",
                            message = "Belum ada transaksi di ${period.label}.",
                            actionText = "Catat transaksi",
                            onAction = onAddTransaction
                        )
                    }
                }
            }
            filtered.isEmpty() -> {
                item(key = "empty-filter") {
                    SakuCard(contentPadding = PaddingValues(0.dp)) {
                        EmptyState(
                            icon = Icons.Rounded.SearchOff,
                            title = "Tidak ditemukan",
                            message = "Tidak ada transaksi yang cocok dengan pencarian atau filter di ${period.label}.",
                            actionText = "Reset filter",
                            onAction = {
                                query = ""
                                filterName = TransactionFilter.ALL.name
                            }
                        )
                    }
                }
            }
            else -> {
                grouped.forEach { (epochDay, dayTransactions) ->
                    item(key = "day-$epochDay") {
                        Column {
                            DayHeader(epochDay = epochDay, transactions = dayTransactions)
                            Spacer(Modifier.height(6.dp))
                            SakuCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                                dayTransactions.forEachIndexed { index, tx ->
                                    TransactionRow(
                                        transaction = tx,
                                        walletsById = walletsById,
                                        categoriesById = categoriesById,
                                        onClick = { onEditTransaction(tx.id) }
                                    )
                                    if (index < dayTransactions.lastIndex) {
                                        SakuDivider(Modifier.padding(horizontal = 4.dp))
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

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "Cari catatan, kategori, atau dompet",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(21.dp)
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus pencarian",
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(20.dp),
        textStyle = MaterialTheme.typography.bodyMedium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.saku.cardBorder,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun ChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.saku.cardBorder
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun MonthSummaryCard(income: Long, expense: Long) {
    val colors = MaterialTheme.saku
    SakuCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SummaryColumn(
                label = "Pemasukan",
                amount = income,
                color = colors.income,
                icon = Icons.Rounded.ArrowDownward,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            ) {}
            Spacer(Modifier.width(16.dp))
            SummaryColumn(
                label = "Pengeluaran",
                amount = expense,
                color = colors.expense,
                icon = Icons.Rounded.ArrowUpward,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    amount: Long,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconBadge(
            icon = icon,
            tint = color,
            size = 32.dp,
            iconSize = 17.dp,
            shape = RoundedCornerShape(10.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = formatRupiah(amount),
                style = AmountMediumStyle.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DayHeader(epochDay: Long, transactions: List<Transaction>) {
    val colors = MaterialTheme.saku
    val net = transactions.sumOf { tx ->
        when (tx.type) {
            TransactionType.INCOME -> tx.amount
            TransactionType.EXPENSE -> -tx.amount
            TransactionType.TRANSFER -> 0L
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatDateHeader(epochDay),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        if (net != 0L) {
            Text(
                text = (if (net > 0) "+" else "-") + formatRupiah(abs(net)),
                style = MaterialTheme.typography.labelSmall,
                color = if (net > 0) colors.income else colors.expense,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
