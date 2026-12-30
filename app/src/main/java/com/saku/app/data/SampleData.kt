package com.saku.app.data

import com.saku.app.util.MonthPeriod
import java.time.LocalDate

/**
 * Inserts a realistic demo dataset across the last six months, relative to [today].
 * Must be called inside a transaction after the default categories and wallet exist.
 */
suspend fun AppDatabase.insertSampleData(today: LocalDate = LocalDate.now()) {
    val walletDao = walletDao()
    val categoryDao = categoryDao()
    val transactionDao = transactionDao()
    val budgetDao = budgetDao()

    // Prepare wallets: give the default cash wallet a starting balance and add a bank + e-wallet.
    val tunai = walletDao.getAll().firstOrNull { it.name == "Dompet Tunai" }
        ?: walletDao.getAll().first()
    walletDao.update(tunai.copy(initialBalance = 650_000L, colorHex = "#A64738"))

    val bcaId = walletDao.insert(
        Wallet(name = "Bank BCA", type = WalletType.BANK, initialBalance = 4_250_000L, colorHex = "#5B7FA6")
    )
    val gopayId = walletDao.insert(
        Wallet(name = "GoPay", type = WalletType.EWALLET, initialBalance = 385_000L, colorHex = "#4F9A8A")
    )
    val tunaiId = tunai.id

    val categories = categoryDao.getAll()
    fun categoryId(name: String, type: TransactionType): Long =
        categories.first { it.name == name && it.type == type }.id

    val todayPeriod = MonthPeriod.of(today)

    // Monthly budgets.
    listOf(
        "Makan & Minum" to 1_500_000L,
        "Transportasi" to 500_000L,
        "Belanja" to 1_000_000L,
        "Tagihan" to 900_000L,
        "Hiburan" to 300_000L,
        "Kesehatan" to 200_000L
    ).forEach { (name, amount) ->
        budgetDao.insert(Budget(categoryId = categoryId(name, TransactionType.EXPENSE), amount = amount))
    }

    var createdAt = System.currentTimeMillis() - 700_000L

    suspend fun add(
        period: MonthPeriod,
        day: Int,
        type: TransactionType,
        amount: Long,
        walletId: Long,
        categoryName: String? = null,
        note: String = "",
        toWalletId: Long? = null
    ) {
        val maxDay = period.yearMonth.lengthOfMonth()
        var safeDay = day.coerceIn(1, maxDay)
        if (period == todayPeriod) {
            safeDay = safeDay.coerceAtMost(today.dayOfMonth)
        }
        val epochDay = period.yearMonth.atDay(safeDay).toEpochDay()
        val catId = categoryName?.let { categoryId(it, type) }
        transactionDao.insert(
            Transaction(
                type = type,
                amount = amount,
                walletId = walletId,
                toWalletId = toWalletId,
                categoryId = catId,
                note = note,
                dateEpochDay = epochDay,
                createdAt = createdAt++
            )
        )
    }

    // monthOffset = 0 is the current month, 5 is the oldest month.
    for (monthOffset in 0..5) {
        var period = todayPeriod
        repeat(monthOffset) { period = period.previous() }

        // Scale day-to-day spending slightly each month so the trend chart looks natural.
        fun vary(base: Long, salt: Int = 0): Long {
            val percent = 100 + ((monthOffset * 13 + salt * 7) % 31) - 15
            return (base * percent / 100 / 500) * 500
        }

        // Income
        add(period, 25, TransactionType.INCOME, 12_500_000L, bcaId, "Gaji", "Gaji bulanan")
        add(period, 2, TransactionType.TRANSFER, 750_000L, bcaId, null, "Top up e-wallet", gopayId)
        add(period, 3, TransactionType.TRANSFER, 1_000_000L, bcaId, null, "Tarik tunai", tunaiId)
        add(period, 12, TransactionType.INCOME, vary(1_750_000L, 1), bcaId, "Bisnis", "Proyek freelance")
        if (monthOffset % 2 == 0 || monthOffset == 0) {
            add(period, 15, TransactionType.INCOME, 325_000L, bcaId, "Investasi", "Dividen reksa dana")
        }
        if (monthOffset == 2 || monthOffset == 4) {
            add(period, 20, TransactionType.INCOME, 2_000_000L, bcaId, "Bonus", "Bonus proyek")
        }

        // Recurring bills
        add(period, 5, TransactionType.EXPENSE, 385_000L, bcaId, "Tagihan", "Listrik & air")
        add(period, 6, TransactionType.EXPENSE, 350_000L, bcaId, "Tagihan", "Internet rumah")
        add(period, 7, TransactionType.EXPENSE, 75_000L, gopayId, "Tagihan", "Paket data")
        add(period, 14, TransactionType.EXPENSE, 54_000L, gopayId, "Hiburan", "Langganan streaming")

        // Food & drinks
        add(period, 2, TransactionType.EXPENSE, vary(48_000L, 0), tunaiId, "Makan & Minum", "Sarapan bubur")
        add(period, 4, TransactionType.EXPENSE, vary(45_000L, 1), gopayId, "Makan & Minum", "Makan siang")
        add(period, 6, TransactionType.EXPENSE, vary(125_000L, 2), gopayId, "Makan & Minum", "Makan malam keluarga")
        add(period, 8, TransactionType.EXPENSE, vary(28_000L, 0), gopayId, "Makan & Minum", "Kopi susu")
        add(period, 9, TransactionType.EXPENSE, vary(65_000L, 1), tunaiId, "Makan & Minum", "Makan siang")
        add(period, 11, TransactionType.EXPENSE, vary(45_000L, 2), gopayId, "Makan & Minum", "Makan siang")
        add(period, 13, TransactionType.EXPENSE, vary(28_000L, 0), tunaiId, "Makan & Minum", "Kopi pagi")
        add(period, 16, TransactionType.EXPENSE, vary(88_000L, 1), gopayId, "Makan & Minum", "Makan malam")
        add(period, 18, TransactionType.EXPENSE, vary(156_000L, 2), bcaId, "Makan & Minum", "Makan siang tim")
        add(period, 19, TransactionType.EXPENSE, vary(45_000L, 0), tunaiId, "Makan & Minum", "Makan siang")
        add(period, 21, TransactionType.EXPENSE, vary(72_000L, 1), gopayId, "Makan & Minum", "Bakso & es teh")
        add(period, 23, TransactionType.EXPENSE, vary(28_000L, 2), gopayId, "Makan & Minum", "Kopi susu")
        add(period, 26, TransactionType.EXPENSE, vary(45_000L, 0), tunaiId, "Makan & Minum", "Makan siang")
        add(period, 27, TransactionType.EXPENSE, vary(210_000L, 1), bcaId, "Makan & Minum", "Makan malam anniversary")

        // Transport
        add(period, 3, TransactionType.EXPENSE, vary(25_000L, 0), gopayId, "Transportasi", "Ojek online")
        add(period, 10, TransactionType.EXPENSE, vary(42_000L, 1), gopayId, "Transportasi", "Ojek online")
        add(period, 16, TransactionType.EXPENSE, vary(38_000L, 2), tunaiId, "Transportasi", "Parkir & tol")
        add(period, 21, TransactionType.EXPENSE, vary(55_000L, 0), gopayId, "Transportasi", "Ojek online")
        add(period, 28, TransactionType.EXPENSE, vary(30_000L, 1), gopayId, "Transportasi", "Ojek online")

        // Shopping
        add(period, 8, TransactionType.EXPENSE, vary(685_000L, 0), bcaId, "Belanja", "Belanja bulanan")
        add(period, 20, TransactionType.EXPENSE, vary(189_000L, 2), gopayId, "Belanja", "Skincare")
        if (monthOffset == 1 || monthOffset == 4) {
            add(period, 22, TransactionType.EXPENSE, 349_000L, bcaId, "Belanja", "Sepatu lari")
        }

        // Entertainment & health & education
        add(period, 13, TransactionType.EXPENSE, 100_000L, tunaiId, "Hiburan", "Nonton bioskop")
        add(period, 17, TransactionType.EXPENSE, vary(145_000L, 1), tunaiId, "Kesehatan", "Vitamin & obat")
        if (monthOffset != 3) {
            add(period, 11, TransactionType.EXPENSE, 199_000L, bcaId, "Pendidikan", "Kursus online")
        }
        if (monthOffset == 2) {
            add(period, 24, TransactionType.EXPENSE, 420_000L, bcaId, "Rumah", "Servis AC")
        }
        if (monthOffset == 4) {
            add(period, 23, TransactionType.EXPENSE, 85_000L, tunaiId, "Hiburan", "Karaoke keluarga")
        }
    }
}
