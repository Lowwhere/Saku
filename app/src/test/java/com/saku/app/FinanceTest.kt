package com.saku.app

import com.saku.app.data.Budget
import com.saku.app.data.Category
import com.saku.app.data.Transaction
import com.saku.app.data.TransactionType
import com.saku.app.data.Wallet
import com.saku.app.data.WalletType
import com.saku.app.util.MonthPeriod
import com.saku.app.util.budgetStatuses
import com.saku.app.util.categoryUsageCount
import com.saku.app.util.expenseIn
import com.saku.app.util.incomeIn
import com.saku.app.util.monthTrend
import com.saku.app.util.savingsRate
import com.saku.app.util.spendingByCategory
import com.saku.app.util.totalBalance
import com.saku.app.util.walletBalance
import com.saku.app.util.walletUsageCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FinanceTest {

    private val dec2026 = MonthPeriod(2026, 12)
    private val nov2026 = MonthPeriod(2026, 11)

    private val cash = Wallet(id = 1, name = "Tunai", type = WalletType.CASH, initialBalance = 500_000, colorHex = "#0F5B45")
    private val bank = Wallet(id = 2, name = "Bank", type = WalletType.BANK, initialBalance = 2_000_000, colorHex = "#2563EB")

    private val food = Category(id = 10, name = "Makan", type = TransactionType.EXPENSE, iconKey = "restaurant", colorHex = "#E86345")
    private val transport = Category(id = 11, name = "Transportasi", type = TransactionType.EXPENSE, iconKey = "directions_car", colorHex = "#3B82F6")
    private val salary = Category(id = 20, name = "Gaji", type = TransactionType.INCOME, iconKey = "work", colorHex = "#159A6B")

    private fun day(period: MonthPeriod, day: Int): Long = period.yearMonth.atDay(day).toEpochDay()

    private val transactions = listOf(
        Transaction(id = 1, type = TransactionType.INCOME, amount = 8_000_000, walletId = 2, categoryId = 20, note = "Gaji", dateEpochDay = day(dec2026, 25)),
        Transaction(id = 2, type = TransactionType.EXPENSE, amount = 150_000, walletId = 1, categoryId = 10, note = "Makan", dateEpochDay = day(dec2026, 2)),
        Transaction(id = 3, type = TransactionType.EXPENSE, amount = 250_000, walletId = 2, categoryId = 10, note = "Makan malam", dateEpochDay = day(dec2026, 10)),
        Transaction(id = 4, type = TransactionType.EXPENSE, amount = 75_000, walletId = 1, categoryId = 11, note = "Ojek", dateEpochDay = day(dec2026, 5)),
        Transaction(id = 5, type = TransactionType.TRANSFER, amount = 1_000_000, walletId = 2, toWalletId = 1, note = "Tarik tunai", dateEpochDay = day(dec2026, 3)),
        Transaction(id = 6, type = TransactionType.EXPENSE, amount = 300_000, walletId = 2, categoryId = 10, note = "Makan November", dateEpochDay = day(nov2026, 20))
    )

    @Test
    fun totalBalance_sumsOpeningBalancesAndIgnoresTransfers() {
        // 2.5M opening + 8M income - (150k + 250k + 75k + 300k) expenses
        assertEquals(9_725_000L, totalBalance(listOf(cash, bank), transactions))
    }

    @Test
    fun walletBalance_accountsForTransfersInAndOut() {
        // cash: 500k - 150k - 75k + 1M transfer in
        assertEquals(1_275_000L, walletBalance(cash, transactions))
        // bank: 2M + 8M - 250k - 1M transfer out - 300k
        assertEquals(8_450_000L, walletBalance(bank, transactions))
    }

    @Test
    fun incomeAndExpense_onlyCountSelectedMonth() {
        assertEquals(8_000_000L, transactions.incomeIn(dec2026))
        assertEquals(475_000L, transactions.expenseIn(dec2026))
        assertEquals(0L, transactions.incomeIn(nov2026))
        assertEquals(300_000L, transactions.expenseIn(nov2026))
    }

    @Test
    fun spendingByCategory_isSortedLargestFirstAndIgnoresOtherMonths() {
        val result = spendingByCategory(transactions, dec2026)
        assertEquals(2, result.size)
        assertEquals(10L, result[0].categoryId)
        assertEquals(400_000L, result[0].amount)
        assertEquals(11L, result[1].categoryId)
        assertEquals(75_000L, result[1].amount)
    }

    @Test
    fun budgetStatuses_computesSpentRemainingAndProgress() {
        val budgets = listOf(
            Budget(id = 1, categoryId = 10, amount = 500_000),
            Budget(id = 2, categoryId = 11, amount = 50_000)
        )
        val statuses = budgetStatuses(budgets, listOf(food, transport, salary), transactions, dec2026)
        assertEquals(2, statuses.size)

        val foodStatus = statuses.first { it.category.id == 10L }
        assertEquals(400_000L, foodStatus.spent)
        assertEquals(100_000L, foodStatus.remaining)
        assertEquals(0.8f, foodStatus.progress, 0.0001f)
        assertFalse(foodStatus.isOver)

        val transportStatus = statuses.first { it.category.id == 11L }
        assertEquals(75_000L, transportStatus.spent)
        assertEquals(-25_000L, transportStatus.remaining)
        assertTrue(transportStatus.isOver)
    }

    @Test
    fun budgetStatuses_ignoresBudgetsForMissingCategories() {
        val budgets = listOf(Budget(id = 99, categoryId = 999, amount = 100_000))
        assertTrue(budgetStatuses(budgets, listOf(food), transactions, dec2026).isEmpty())
    }

    @Test
    fun monthTrend_returnsSixMonthsOldestFirstEndingAtSelectedMonth() {
        val trend = monthTrend(transactions, dec2026)
        assertEquals(6, trend.size)
        assertEquals(MonthPeriod(2026, 7), trend.first().period)
        assertEquals(MonthPeriod(2026, 12), trend.last().period)
        assertEquals(8_000_000L, trend.last().income)
        assertEquals(475_000L, trend.last().expense)
        assertEquals(300_000L, trend[4].expense) // November
        assertEquals(7_525_000L, trend.last().net)
        assertEquals(MonthPeriod(2026, 11), dec2026.previous())
        assertEquals(MonthPeriod(2027, 1), dec2026.next())
    }

    @Test
    fun savingsRate_handlesIncomeExpenseAndNoIncome() {
        assertEquals(0.5f, savingsRate(1_000_000, 500_000)!!, 0.0001f)
        assertEquals(-0.25f, savingsRate(1_000_000, 1_250_000)!!, 0.0001f)
        assertNull(savingsRate(0, 100_000))
    }

    @Test
    fun usageCounts_includeTransfersWhereRelevant() {
        assertEquals(3, walletUsageCount(transactions, 1))
        assertEquals(4, walletUsageCount(transactions, 2))
        assertEquals(3, categoryUsageCount(transactions, 10))
        assertEquals(1, categoryUsageCount(transactions, 20))
    }

    @Test
    fun monthPeriod_containsOnlyItsOwnDaysIncludingLeapYear() {
        val feb2024 = MonthPeriod(2024, 2)
        assertEquals(29, feb2024.yearMonth.lengthOfMonth())
        assertTrue(feb2024.contains(LocalDate.of(2024, 2, 29).toEpochDay()))
        assertFalse(feb2024.contains(LocalDate.of(2024, 3, 1).toEpochDay()))
        assertEquals("Februari 2024", feb2024.label)
        assertEquals("2024-02", feb2024.key)
    }
}
