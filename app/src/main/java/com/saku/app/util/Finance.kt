package com.saku.app.util

import com.saku.app.data.Budget
import com.saku.app.data.Category
import com.saku.app.data.Transaction
import com.saku.app.data.TransactionType
import com.saku.app.data.Wallet

/** Pure finance calculations shared by screens and unit tests. */

fun List<Transaction>.inPeriod(period: MonthPeriod): List<Transaction> =
    filter { period.contains(it.dateEpochDay) }

fun List<Transaction>.incomeIn(period: MonthPeriod): Long =
    filter { it.type == TransactionType.INCOME && period.contains(it.dateEpochDay) }
        .sumOf { it.amount }

fun List<Transaction>.expenseIn(period: MonthPeriod): Long =
    filter { it.type == TransactionType.EXPENSE && period.contains(it.dateEpochDay) }
        .sumOf { it.amount }

/** Net worth: opening balances + all income - all expenses. Transfers cancel out. */
fun totalBalance(wallets: List<Wallet>, transactions: List<Transaction>): Long {
    var total = wallets.sumOf { it.initialBalance }
    for (tx in transactions) {
        when (tx.type) {
            TransactionType.INCOME -> total += tx.amount
            TransactionType.EXPENSE -> total -= tx.amount
            TransactionType.TRANSFER -> Unit
        }
    }
    return total
}

/** Current balance of one wallet, including incoming and outgoing transfers. */
fun walletBalance(wallet: Wallet, transactions: List<Transaction>): Long {
    var balance = wallet.initialBalance
    for (tx in transactions) {
        when (tx.type) {
            TransactionType.INCOME -> if (tx.walletId == wallet.id) balance += tx.amount
            TransactionType.EXPENSE -> if (tx.walletId == wallet.id) balance -= tx.amount
            TransactionType.TRANSFER -> {
                if (tx.walletId == wallet.id) balance -= tx.amount
                if (tx.toWalletId == wallet.id) balance += tx.amount
            }
        }
    }
    return balance
}

data class CategorySpending(
    val categoryId: Long?,
    val amount: Long
)

/** Expenses in a period grouped by category, largest first. */
fun spendingByCategory(transactions: List<Transaction>, period: MonthPeriod): List<CategorySpending> =
    transactions.asSequence()
        .filter { it.type == TransactionType.EXPENSE && period.contains(it.dateEpochDay) }
        .groupBy { it.categoryId }
        .map { (categoryId, list) -> CategorySpending(categoryId, list.sumOf { it.amount }) }
        .sortedByDescending { it.amount }

data class BudgetStatus(
    val budget: Budget,
    val category: Category,
    val spent: Long
) {
    val amount: Long get() = budget.amount
    val remaining: Long get() = budget.amount - spent
    val progress: Float get() = if (budget.amount <= 0) 0f else spent.toFloat() / budget.amount
    val isOver: Boolean get() = spent > budget.amount
}

/** Monthly budget progress for every budget, ordered like the category list. */
fun budgetStatuses(
    budgets: List<Budget>,
    categories: List<Category>,
    transactions: List<Transaction>,
    period: MonthPeriod
): List<BudgetStatus> {
    val categoryById = categories.associateBy { it.id }
    val order = categories.withIndex().associate { (index, category) -> category.id to index }
    val spentByCategory = transactions.asSequence()
        .filter { it.type == TransactionType.EXPENSE && period.contains(it.dateEpochDay) }
        .groupBy { it.categoryId }
        .mapValues { (_, list) -> list.sumOf { it.amount } }

    return budgets.mapNotNull { budget ->
        val category = categoryById[budget.categoryId] ?: return@mapNotNull null
        BudgetStatus(
            budget = budget,
            category = category,
            spent = spentByCategory[category.id] ?: 0L
        )
    }.sortedBy { order[it.category.id] ?: Int.MAX_VALUE }
}

data class MonthTotals(
    val period: MonthPeriod,
    val income: Long,
    val expense: Long
) {
    val net: Long get() = income - expense
}

/** Income/expense totals for the [months] months ending at [endingAt], oldest first. */
fun monthTrend(
    transactions: List<Transaction>,
    endingAt: MonthPeriod,
    months: Int = 6
): List<MonthTotals> {
    val periods = (months - 1 downTo 0).map { offset ->
        var period = endingAt
        repeat(offset) { period = period.previous() }
        period
    }
    return periods.map { period ->
        MonthTotals(
            period = period,
            income = transactions.incomeIn(period),
            expense = transactions.expenseIn(period)
        )
    }
}

/** Percentage of income that was not spent, or null when there was no income. */
fun savingsRate(income: Long, expense: Long): Float? =
    if (income <= 0L) null else (income - expense).toFloat() / income.toFloat()

fun categoryUsageCount(transactions: List<Transaction>, categoryId: Long): Int =
    transactions.count { it.categoryId == categoryId }

fun walletUsageCount(transactions: List<Transaction>, walletId: Long): Int =
    transactions.count { it.walletId == walletId || it.toWalletId == walletId }
