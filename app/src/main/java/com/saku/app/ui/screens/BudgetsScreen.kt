@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.saku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saku.app.data.Budget
import com.saku.app.data.Category
import com.saku.app.data.TransactionType
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.components.AmountInputField
import com.saku.app.ui.components.CategoryBadge
import com.saku.app.ui.components.EmptyState
import com.saku.app.ui.components.IconBadge
import com.saku.app.ui.components.MonthSwitcher
import com.saku.app.ui.components.SakuCard
import com.saku.app.ui.components.SakuDivider
import com.saku.app.ui.components.SectionHeader
import com.saku.app.ui.components.categoryIconFor
import com.saku.app.ui.components.displayColor
import com.saku.app.ui.theme.saku
import com.saku.app.util.BudgetStatus
import com.saku.app.util.MonthPeriod
import com.saku.app.util.budgetStatuses
import com.saku.app.util.formatPercent
import com.saku.app.util.formatRupiah
import com.saku.app.util.inPeriod

private enum class BudgetEditorMode { ADD, EDIT }

private data class BudgetEditorRequest(
    val mode: BudgetEditorMode,
    val categoryId: Long? = null,
    val amount: Long? = null
)

@Composable
fun BudgetsScreen(viewModel: SakuViewModel) {
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    val currentPeriod = remember { MonthPeriod.now() }
    var year by rememberSaveable { mutableIntStateOf(currentPeriod.year) }
    var month by rememberSaveable { mutableIntStateOf(currentPeriod.month) }
    val period = MonthPeriod(year, month)

    var editorRequest by remember { mutableStateOf<BudgetEditorRequest?>(null) }

    val statuses = remember(budgets, categories, transactions, period) {
        budgetStatuses(budgets, categories, transactions, period)
    }
    val expenseCategories = remember(categories) {
        categories.filter { it.type == TransactionType.EXPENSE }
    }
    val unbudgeted = remember(expenseCategories, budgets, transactions, period) {
        val budgetedIds = budgets.map { it.categoryId }.toSet()
        val spending = transactions.inPeriod(period)
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryId }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
        expenseCategories
            .filter { it.id !in budgetedIds }
            .map { it to (spending[it.id] ?: 0L) }
            .sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = "Anggaran",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Atur batas pengeluaran bulanan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                canGoNext = period < currentPeriod,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (statuses.isEmpty()) {
            item(key = "empty") {
                SakuCard(contentPadding = PaddingValues(0.dp)) {
                    EmptyState(
                        icon = Icons.Rounded.Savings,
                        title = "Belum ada anggaran",
                        message = "Belum ada anggaran yang dibuat.",
                        actionText = "Buat anggaran",
                        onAction = { editorRequest = BudgetEditorRequest(BudgetEditorMode.ADD) }
                    )
                }
            }
        } else {
            item(key = "total") {
                TotalBudgetCard(period = period, statuses = statuses)
            }
            item(key = "list-header") {
                SectionHeader(
                    title = "Anggaran per kategori",
                    actionText = if (unbudgeted.isNotEmpty()) "Tambah" else null,
                    onActionClick = { editorRequest = BudgetEditorRequest(BudgetEditorMode.ADD) },
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(statuses.size, key = { "budget-${statuses[it].category.id}" }) { index ->
                val status = statuses[index]
                BudgetItemCard(
                    status = status,
                    onClick = {
                        editorRequest = BudgetEditorRequest(
                            mode = BudgetEditorMode.EDIT,
                            categoryId = status.category.id,
                            amount = status.amount
                        )
                    }
                )
            }
            val unbudgetedWithSpending = unbudgeted.filter { it.second > 0L }
            if (unbudgetedWithSpending.isNotEmpty()) {
                item(key = "unbudgeted-header") {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        SectionHeader(title = "Belum dianggarkan")
                        Text(
                            text = "Kategori ini sudah terpakai bulan ini namun belum punya anggaran.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                        )
                    }
                }
                item(key = "unbudgeted-list") {
                    SakuCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                        unbudgetedWithSpending.forEachIndexed { index, (category, spent) ->
                            UnbudgetedRow(
                                category = category,
                                spent = spent,
                                onSetBudget = {
                                    editorRequest = BudgetEditorRequest(
                                        mode = BudgetEditorMode.ADD,
                                        categoryId = category.id
                                    )
                                }
                            )
                            if (index < unbudgetedWithSpending.lastIndex) SakuDivider()
                        }
                    }
                }
            }
        }
    }

    editorRequest?.let { request ->
        BudgetEditorSheet(
            request = request,
            categories = expenseCategories,
            budgets = budgets,
            onDismiss = { editorRequest = null },
            onSave = { categoryId, amount, onResult ->
                viewModel.saveBudget(categoryId, amount, onResult)
            },
            onDelete = { categoryId, onResult ->
                viewModel.deleteBudget(categoryId, onResult)
            }
        )
    }
}

@Composable
private fun TotalBudgetCard(period: MonthPeriod, statuses: List<BudgetStatus>) {
    val colors = MaterialTheme.saku
    val totalBudget = statuses.sumOf { it.amount }
    val totalSpent = statuses.sumOf { it.spent }
    val remaining = totalBudget - totalSpent
    val progress = if (totalBudget > 0L) totalSpent.toFloat() / totalBudget else 0f
    val accent = budgetAccent(progress, colors.income, colors.warning, colors.expense)

    SakuCard(contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(
                icon = Icons.Rounded.Savings,
                tint = accent,
                size = 46.dp,
                iconSize = 23.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Total anggaran · ${period.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatRupiah(totalSpent),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "dari ${formatRupiah(totalBudget)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = if (colors.isDark) 0.22f else 0.13f),
                contentColor = accent
            ) {
                Text(
                    text = formatPercent(progress),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (remaining >= 0) "Sisa ${formatRupiah(remaining)}" else "Melebihi anggaran ${formatRupiah(-remaining)}",
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${statuses.size} kategori",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun budgetAccent(progress: Float, safe: Color, warning: Color, over: Color): Color = when {
    progress > 1f -> over
    progress >= 0.75f -> warning
    else -> safe
}

@Composable
private fun BudgetItemCard(status: BudgetStatus, onClick: () -> Unit) {
    val colors = MaterialTheme.saku
    val accent = budgetAccent(status.progress, colors.income, colors.warning, colors.expense)
    SakuCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(category = status.category, size = 44.dp, iconSize = 22.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = status.category.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${formatRupiah(status.spent)} dari ${formatRupiah(status.amount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatPercent(status.progress),
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { status.progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (status.remaining >= 0) "Sisa ${formatRupiah(status.remaining)}"
            else "Melebihi anggaran ${formatRupiah(-status.remaining)}",
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
    }
}

@Composable
private fun UnbudgetedRow(category: Category, spent: Long, onSetBudget: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryBadge(category = category, size = 40.dp, iconSize = 20.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Terpakai ${formatRupiah(spent)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onSetBudget) {
            Text("Atur", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun BudgetEditorSheet(
    request: BudgetEditorRequest,
    categories: List<Category>,
    budgets: List<Budget>,
    onDismiss: () -> Unit,
    onSave: (Long, Long, (String?) -> Unit) -> Unit,
    onDelete: (Long, (String?) -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEdit = request.mode == BudgetEditorMode.EDIT
    val budgetedIds = remember(budgets) { budgets.map { it.categoryId }.toSet() }
    val selectable = remember(categories, budgetedIds) { categories.filter { it.id !in budgetedIds } }

    var selectedCategoryId by remember { mutableStateOf(request.categoryId ?: selectable.firstOrNull()?.id) }
    var digits by remember { mutableStateOf(request.amount?.toString().orEmpty()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }
    val editCategory = categories.firstOrNull { it.id == request.categoryId }
    val amount = digits.toLongOrNull() ?: 0L

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outlineVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .imePadding()
        ) {
            Text(
                text = if (isEdit) "Ubah Anggaran" else "Tambah Anggaran",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Anggaran berlaku setiap bulan dan bisa diubah kapan saja.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))

            if (isEdit && editCategory != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryBadge(category = editCategory, size = 44.dp, iconSize = 22.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Kategori",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = editCategory.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
            } else {
                Text(
                    text = "Pilih kategori",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))
                if (selectable.isEmpty()) {
                    Text(
                        text = "Semua kategori pengeluaran sudah memiliki anggaran.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectable.forEach { category ->
                            val selected = category.id == selectedCategoryId
                            val tint = MaterialTheme.colorScheme.primary
                            Surface(
                                onClick = {
                                    selectedCategoryId = category.id
                                    errorMessage = null
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.saku.cardBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = categoryIconFor(category.iconKey),
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            AmountInputField(
                digits = digits,
                onDigitsChange = {
                    digits = it
                    errorMessage = null
                },
                label = "Batas anggaran bulanan"
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(20.dp))
            val canSave = !isSaving && selectedCategoryId != null && amount > 0L
            Button(
                onClick = {
                    val categoryId = selectedCategoryId ?: return@Button
                    if (amount <= 0L) {
                        errorMessage = "Masukkan nominal anggaran terlebih dahulu."
                        return@Button
                    }
                    isSaving = true
                    errorMessage = null
                    onSave(categoryId, amount) { error ->
                        if (error == null) {
                            onDismiss()
                        } else {
                            isSaving = false
                            errorMessage = error
                        }
                    }
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(if (isEdit) "Simpan perubahan" else "Simpan anggaran", style = MaterialTheme.typography.labelLarge)
            }

            if (isEdit && editCategory != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hapus anggaran",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteConfirm && editCategory != null) {
        AlertDialog(
            onDismissRequest = { if (!isSaving) showDeleteConfirm = false },
            title = { Text("Hapus anggaran?") },
            text = {
                Text("Anggaran untuk ${editCategory.name} akan dihapus. Transaksi yang sudah tercatat tidak ikut terhapus.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isSaving = true
                        onDelete(editCategory.id) { error ->
                            if (error == null) {
                                onDismiss()
                            } else {
                                isSaving = false
                                showDeleteConfirm = false
                                errorMessage = error
                            }
                        }
                    },
                    enabled = !isSaving
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }, enabled = !isSaving) {
                    Text("Batal")
                }
            }
        )
    }
}
