package com.saku.app.data

import androidx.room.withTransaction
import com.saku.app.util.MonthPeriod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class SakuRepository(private val db: AppDatabase) {
    private val walletDao = db.walletDao()
    private val categoryDao = db.categoryDao()
    private val transactionDao = db.transactionDao()
    private val budgetDao = db.budgetDao()
    private val seedMutex = Mutex()

    val wallets: Flow<List<Wallet>> = walletDao.observeAll()
    val categories: Flow<List<Category>> = categoryDao.observeAll()
    val transactions: Flow<List<Transaction>> = transactionDao.observeAll()
    val budgets: Flow<List<Budget>> = budgetDao.observeAll()

    /** Creates the starter categories and cash wallet on first launch. */
    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (categoryDao.getAll().isEmpty() || walletDao.getAll().isEmpty()) {
                db.withTransaction { seedDefaults() }
            }
        }
    }

    private suspend fun seedDefaults() {
        if (categoryDao.getAll().isEmpty()) {
            defaultExpenseCategories.forEachIndexed { index, seed ->
                categoryDao.insert(
                    Category(
                        name = seed.name,
                        type = seed.type,
                        iconKey = seed.iconKey,
                        colorHex = seed.colorHex,
                        sortOrder = index
                    )
                )
            }
            defaultIncomeCategories.forEachIndexed { index, seed ->
                categoryDao.insert(
                    Category(
                        name = seed.name,
                        type = seed.type,
                        iconKey = seed.iconKey,
                        colorHex = seed.colorHex,
                        sortOrder = 100 + index
                    )
                )
            }
        }
        if (walletDao.getAll().isEmpty()) {
            walletDao.insert(
                Wallet(
                    name = "Dompet Tunai",
                    type = WalletType.CASH,
                    initialBalance = 0L,
                    colorHex = DEFAULT_WALLET_COLOR
                )
            )
        }
    }

    // ---------------------------------------------------------------- wallets

    suspend fun saveWallet(wallet: Wallet): Long {
        val name = wallet.name.trim()
        if (name.isEmpty()) throw SakuException("Nama dompet tidak boleh kosong.")
        if (name.length > 28) throw SakuException("Nama dompet maksimal 28 karakter.")
        if (wallet.initialBalance < 0) throw SakuException("Saldo awal tidak boleh negatif.")
        if (walletDao.findByName(name, wallet.id) != null) {
            throw SakuException("Nama dompet sudah digunakan.")
        }
        val clean = wallet.copy(name = name, colorHex = safeColor(wallet.colorHex))
        return if (clean.id == 0L) {
            walletDao.insert(clean)
        } else {
            val existing = walletDao.getById(clean.id) ?: throw SakuException("Dompet tidak ditemukan.")
            walletDao.update(clean.copy(createdAt = existing.createdAt))
            clean.id
        }
    }

    suspend fun deleteWallet(id: Long) {
        val existing = walletDao.getById(id) ?: return
        if (walletDao.getAll().size <= 1) {
            throw SakuException("Minimal harus ada satu dompet.")
        }
        val used = transactionDao.countByWallet(id)
        if (used > 0) {
            throw SakuException("Dompet masih dipakai $used transaksi. Hapus atau pindahkan transaksinya dulu.")
        }
        walletDao.delete(existing)
    }

    // ------------------------------------------------------------- categories

    suspend fun saveCategory(category: Category): Long {
        val name = category.name.trim()
        if (name.isEmpty()) throw SakuException("Nama kategori tidak boleh kosong.")
        if (name.length > 24) throw SakuException("Nama kategori maksimal 24 karakter.")
        if (category.type == TransactionType.TRANSFER) throw SakuException("Tipe kategori tidak valid.")
        if (categoryDao.findByNameAndType(name, category.type, category.id) != null) {
            throw SakuException("Nama kategori sudah digunakan.")
        }
        val clean = category.copy(
            name = name,
            colorHex = safeColor(category.colorHex),
            iconKey = category.iconKey.ifBlank { "more_horiz" }
        )
        return if (clean.id == 0L) {
            val nextOrder = (categoryDao.maxSortOrder(clean.type) ?: 0) + 1
            categoryDao.insert(clean.copy(sortOrder = nextOrder))
        } else {
            val existing = categoryDao.getById(clean.id) ?: throw SakuException("Kategori tidak ditemukan.")
            categoryDao.update(clean.copy(type = existing.type, sortOrder = existing.sortOrder))
            clean.id
        }
    }

    suspend fun deleteCategory(id: Long) {
        val existing = categoryDao.getById(id) ?: return
        val used = transactionDao.countByCategory(id)
        if (used > 0) {
            throw SakuException("Kategori masih dipakai $used transaksi. Pindahkan transaksinya dulu.")
        }
        val remaining = categoryDao.getAll().count { it.type == existing.type }
        if (remaining <= 1) {
            throw SakuException("Minimal harus ada satu kategori ${existing.type.label.lowercase()}.")
        }
        categoryDao.delete(existing)
    }

    // ---------------------------------------------------------------- budgets

    suspend fun saveBudget(categoryId: Long, amount: Long) {
        if (amount <= 0L) throw SakuException("Nominal anggaran harus lebih dari 0.")
        val category = categoryDao.getById(categoryId) ?: throw SakuException("Kategori tidak ditemukan.")
        if (category.type != TransactionType.EXPENSE) {
            throw SakuException("Anggaran hanya bisa dibuat untuk kategori pengeluaran.")
        }
        val existing = budgetDao.findByCategory(categoryId)
        if (existing != null) {
            budgetDao.update(existing.copy(amount = amount))
        } else {
            budgetDao.insert(Budget(categoryId = categoryId, amount = amount))
        }
    }

    suspend fun deleteBudget(categoryId: Long) {
        budgetDao.findByCategory(categoryId)?.let { budgetDao.delete(it) }
    }

    // ----------------------------------------------------------- transactions

    suspend fun saveTransaction(transaction: Transaction): Long {
        val amount = transaction.amount
        if (amount <= 0L) throw SakuException("Nominal harus lebih dari 0.")
        if (amount > 999_999_999_999L) throw SakuException("Nominal terlalu besar.")
        val source = walletDao.getById(transaction.walletId)
            ?: throw SakuException("Dompet tidak ditemukan.")
        val note = transaction.note.trim().take(120)

        var clean = transaction.copy(note = note)
        when (transaction.type) {
            TransactionType.TRANSFER -> {
                val destinationId = transaction.toWalletId
                    ?: throw SakuException("Pilih dompet tujuan.")
                if (destinationId == source.id) {
                    throw SakuException("Dompet tujuan harus berbeda dengan dompet asal.")
                }
                walletDao.getById(destinationId) ?: throw SakuException("Dompet tujuan tidak ditemukan.")
                clean = clean.copy(categoryId = null, toWalletId = destinationId)
            }
            TransactionType.INCOME, TransactionType.EXPENSE -> {
                val categoryId = transaction.categoryId
                    ?: throw SakuException("Pilih kategori terlebih dahulu.")
                val category = categoryDao.getById(categoryId)
                    ?: throw SakuException("Kategori tidak ditemukan.")
                if (category.type != transaction.type) {
                    throw SakuException("Kategori tidak sesuai dengan jenis transaksi.")
                }
                clean = clean.copy(categoryId = categoryId, toWalletId = null)
            }
        }

        return if (clean.id == 0L) {
            transactionDao.insert(clean.copy(createdAt = System.currentTimeMillis()))
        } else {
            val existing = transactionDao.getById(clean.id)
                ?: throw SakuException("Transaksi tidak ditemukan.")
            transactionDao.update(clean.copy(createdAt = existing.createdAt))
            clean.id
        }
    }

    suspend fun deleteTransaction(id: Long) {
        val existing = transactionDao.getById(id) ?: return
        transactionDao.delete(existing)
    }

    // ------------------------------------------------------- reset / demo data

    suspend fun resetAllData() = seedMutex.withLock {
        withContext(Dispatchers.IO) {
            db.clearAllTables()
            db.withTransaction { seedDefaults() }
        }
    }

    suspend fun loadSampleData() = seedMutex.withLock {
        withContext(Dispatchers.IO) {
            db.clearAllTables()
            db.withTransaction {
                seedDefaults()
                db.insertSampleData()
            }
        }
    }

    // -------------------------------------------------------------- CSV export

    suspend fun buildCsv(): String = withContext(Dispatchers.IO) {
        val wallets = walletDao.getAll().associateBy { it.id }
        val categories = categoryDao.getAll().associateBy { it.id }
        val transactions = transactionDao.getAll().sortedWith(
            compareBy<Transaction> { it.dateEpochDay }.thenBy { it.createdAt }
        )
        val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        val builder = StringBuilder()
        builder.append("Tanggal,Jenis,Kategori,Dompet,Dompet Tujuan,Jumlah,Catatan\r\n")
        for (tx in transactions) {
            val date = LocalDate.ofEpochDay(tx.dateEpochDay).format(dateFormatter)
            val fields = listOf(
                date,
                tx.type.label,
                tx.categoryId?.let { categories[it]?.name } ?: "",
                wallets[tx.walletId]?.name ?: "",
                tx.toWalletId?.let { wallets[it]?.name } ?: "",
                tx.amount.toString(),
                tx.note
            )
            builder.append(fields.joinToString(",") { csvEscape(it) }).append("\r\n")
        }
        builder.toString()
    }

    private fun csvEscape(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun safeColor(hex: String): String =
        if (Regex("^#[0-9A-Fa-f]{6}$").matches(hex)) hex.uppercase() else DEFAULT_WALLET_COLOR
}

/** Convenience for tests and previews that need a month string. */
fun MonthPeriod.asCsvPeriod(): String = key
