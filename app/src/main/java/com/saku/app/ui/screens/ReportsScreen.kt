package com.saku.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saku.app.data.Category
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.components.EmptyState
import com.saku.app.ui.components.IconBadge
import com.saku.app.ui.components.MonthSwitcher
import com.saku.app.ui.components.SakuCard
import com.saku.app.ui.components.SakuDivider
import com.saku.app.ui.components.categoryIconFor
import com.saku.app.ui.theme.saku
import com.saku.app.util.CategorySpending
import com.saku.app.util.MonthPeriod
import com.saku.app.util.MonthTotals
import com.saku.app.util.expenseIn
import com.saku.app.util.formatCompactRupiah
import com.saku.app.util.formatPercent
import com.saku.app.util.formatRupiah
import com.saku.app.util.incomeIn
import com.saku.app.util.monthTrend
import com.saku.app.util.spendingByCategory
import kotlin.math.max
import kotlin.math.min

private data class SpendingSlice(
    val category: Category?,
    val amount: Long,
    val grouped: Boolean
)

private data class ChartSlice(
    val label: String,
    val amount: Long,
    val color: Color,
    val icon: ImageVector
)

@Composable
fun ReportsScreen(
    viewModel: SakuViewModel,
    onAddTransaction: () -> Unit
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val colors = MaterialTheme.saku

    val currentPeriod = remember { MonthPeriod.now() }
    var year by rememberSaveable { mutableIntStateOf(currentPeriod.year) }
    var month by rememberSaveable { mutableIntStateOf(currentPeriod.month) }
    val period = MonthPeriod(year, month)

    val categoriesById = remember(categories) { categories.associateBy { it.id } }
    val income = remember(transactions, period) { transactions.incomeIn(period) }
    val expense = remember(transactions, period) { transactions.expenseIn(period) }
    val hasReportData = income > 0L || expense > 0L
    val spending = remember(transactions, period) { spendingByCategory(transactions, period) }
    val slices = remember(spending, categoriesById) { buildSlices(spending, categoriesById) }
    val scheme = MaterialTheme.colorScheme
    val chartPalette = listOf(
        scheme.primary,
        scheme.secondary,
        scheme.primary.copy(alpha = 0.72f),
        scheme.secondary.copy(alpha = 0.72f),
        scheme.primary.copy(alpha = 0.48f),
        scheme.secondary.copy(alpha = 0.48f)
    )
    val chartSlices = slices.mapIndexed { index, slice ->
        val color = if (slice.grouped) scheme.outline else chartPalette[index % chartPalette.size]
        ChartSlice(
            label = if (slice.grouped) "Kategori lain" else slice.category?.name ?: "Tanpa kategori",
            amount = slice.amount,
            color = color,
            icon = if (slice.grouped) Icons.Rounded.MoreHoriz
            else categoryIconFor(slice.category?.iconKey ?: "more_horiz")
        )
    }
    val trend = remember(transactions, period) { monthTrend(transactions, period, months = 6) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = "Laporan",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Ringkasan pemasukan dan pengeluaran.",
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
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        if (!hasReportData) {
            item(key = "empty") {
                SakuCard(contentPadding = PaddingValues(0.dp)) {
                    EmptyState(
                        icon = Icons.Rounded.BarChart,
                        title = "Belum ada laporan",
                        message = "Belum ada pemasukan atau pengeluaran di ${period.label}. Catat transaksi agar laporan bulananmu muncul di sini.",
                        actionText = "Catat transaksi",
                        onAction = onAddTransaction
                    )
                }
            }
        } else {
            item(key = "cashflow") {
                CashflowCard(period = period, income = income, expense = expense)
            }

            item(key = "donut") {
                SpendingByCategoryCard(expense = expense, slices = chartSlices)
            }

            item(key = "trend") {
                TrendCard(trend = trend)
            }
        }
    }
}

private fun buildSlices(
    spending: List<CategorySpending>,
    categoriesById: Map<Long, Category>,
    maxSlices: Int = 6
): List<SpendingSlice> {
    if (spending.isEmpty()) return emptyList()
    if (spending.size <= maxSlices) {
        return spending.map {
            SpendingSlice(category = it.categoryId?.let { id -> categoriesById[id] }, amount = it.amount, grouped = false)
        }
    }
    val top = spending.take(maxSlices - 1).map {
        SpendingSlice(category = it.categoryId?.let { id -> categoriesById[id] }, amount = it.amount, grouped = false)
    }
    val rest = spending.drop(maxSlices - 1).sumOf { it.amount }
    return top + SpendingSlice(category = null, amount = rest, grouped = true)
}

@Composable
private fun CashflowCard(period: MonthPeriod, income: Long, expense: Long) {
    val colors = MaterialTheme.saku
    val net = income - expense
    val positive = net >= 0
    val accent = if (positive) colors.income else colors.expense
    SakuCard(contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Arus kas · ${period.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatRupiah(net),
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        net > 0 -> "Surplus bulan ini"
                        net < 0 -> "Defisit bulan ini"
                        else -> "Pemasukan dan pengeluaran seimbang"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            IconBadge(
                icon = if (positive) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                tint = accent,
                size = 48.dp,
                iconSize = 24.dp,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        SakuDivider()
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            CashflowStat(
                label = "Pemasukan",
                amount = income,
                color = colors.income,
                icon = Icons.Rounded.ArrowDownward,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(16.dp))
            CashflowStat(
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
private fun CashflowStat(
    label: String,
    amount: Long,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = formatRupiah(amount),
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SpendingByCategoryCard(expense: Long, slices: List<ChartSlice>) {
    SakuCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = "Pengeluaran per kategori",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Rincian pengeluaran bulan ini.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        if (expense <= 0L || slices.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconBadge(
                    icon = Icons.Rounded.BarChart,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 52.dp,
                    iconSize = 26.dp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Belum ada pengeluaran",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Pengeluaran yang kamu catat akan muncul di sini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            DonutChart(slices = slices, total = expense)
            Spacer(Modifier.height(20.dp))
            slices.forEachIndexed { index, slice ->
                SliceLegendRow(slice = slice, total = expense)
                if (index < slices.lastIndex) Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DonutChart(slices: List<ChartSlice>, total: Long) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progress = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing))
    }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(196.dp)) {
            val strokeWidth = 24.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            val gap = if (slices.size > 1) 3f else 0f
            var startAngle = -90f
            for (slice in slices) {
                val fullSweep = if (total > 0L) slice.amount.toFloat() / total * 360f else 0f
                val sweep = ((fullSweep - gap).coerceAtLeast(0f)) * progress.value
                if (sweep > 0f) {
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle + gap / 2f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                startAngle += fullSweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Total",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = formatCompactRupiah(total),
                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SliceLegendRow(slice: ChartSlice, total: Long) {
    val fraction = if (total > 0L) slice.amount.toFloat() / total else 0f
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(
            icon = slice.icon,
            tint = slice.color,
            size = 36.dp,
            iconSize = 18.dp,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(11.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = slice.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(slice.color)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatRupiah(slice.amount),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = formatPercent(fraction),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TrendCard(trend: List<MonthTotals>) {
    val colors = MaterialTheme.saku
    val maxValue = remember(trend) {
        trend.maxOfOrNull { max(it.income, it.expense) } ?: 0L
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(trend) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing))
    }

    SakuCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = "Tren 6 bulan",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Perbandingan pemasukan dan pengeluaran.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LegendDot(color = colors.income, label = "Pemasukan")
            Spacer(Modifier.width(14.dp))
            LegendDot(color = colors.expense, label = "Pengeluaran")
            Spacer(Modifier.weight(1f))
            if (maxValue > 0L) {
                Text(
                    text = "Tertinggi ${formatCompactRupiah(maxValue)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
        ) {
            val chartHeight = size.height
            val grid = colors.chartGrid
            for (line in 1..3) {
                val y = chartHeight * line / 3f
                drawLine(
                    color = grid,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
            if (maxValue <= 0L || trend.isEmpty()) return@Canvas
            val groupWidth = size.width / trend.size
            val barWidth = min(15.dp.toPx(), groupWidth * 0.24f)
            val gap = 5.dp.toPx()
            val usableHeight = chartHeight - 6.dp.toPx()
            trend.forEachIndexed { index, item ->
                val center = groupWidth * (index + 0.5f)
                val alpha = if (index == trend.lastIndex) 1f else 0.45f
                val incomeHeight = (item.income.toFloat() / maxValue) * usableHeight * progress.value
                val expenseHeight = (item.expense.toFloat() / maxValue) * usableHeight * progress.value
                if (incomeHeight > 0f) {
                    drawRoundRect(
                        color = colors.income.copy(alpha = alpha),
                        topLeft = Offset(center - gap / 2f - barWidth, chartHeight - incomeHeight),
                        size = Size(barWidth, incomeHeight),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
                if (expenseHeight > 0f) {
                    drawRoundRect(
                        color = colors.expense.copy(alpha = alpha),
                        topLeft = Offset(center + gap / 2f, chartHeight - expenseHeight),
                        size = Size(barWidth, expenseHeight),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            trend.forEachIndexed { index, item ->
                val isSelected = index == trend.lastIndex
                Text(
                    text = item.period.monthShort,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        SakuDivider()
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            val avgExpense = if (trend.isNotEmpty()) trend.sumOf { it.expense } / trend.size else 0L
            val highest = trend.maxByOrNull { it.expense }
            TrendStat(
                label = "Rata-rata pengeluaran",
                value = formatRupiah(avgExpense),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            TrendStat(
                label = "Bulan terboros",
                value = if (highest != null && highest.expense > 0L) highest.period.shortLabel else "-",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TrendStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
