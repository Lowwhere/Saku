package com.saku.app.ui

import android.app.Application
import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.saku.app.data.AppDatabase
import com.saku.app.data.Budget
import com.saku.app.data.Category
import com.saku.app.data.SakuRepository
import com.saku.app.data.Transaction
import com.saku.app.data.Wallet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SakuViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SakuRepository(AppDatabase.getInstance(application))
    private val prefs = application.getSharedPreferences("saku_prefs", Context.MODE_PRIVATE)

    val wallets: StateFlow<List<Wallet>> = repository.wallets
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val categories: StateFlow<List<Category>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val transactions: StateFlow<List<Transaction>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val budgets: StateFlow<List<Budget>> = repository.budgets
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _hideBalance = MutableStateFlow(prefs.getBoolean(KEY_HIDE_BALANCE, false))
    val hideBalance: StateFlow<Boolean> = _hideBalance.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
            _isReady.value = true
        }
    }

    // ---------------------------------------------------------------- balance

    fun setHideBalance(hidden: Boolean) {
        _hideBalance.value = hidden
        prefs.edit().putBoolean(KEY_HIDE_BALANCE, hidden).apply()
    }

    fun toggleHideBalance() = setHideBalance(!_hideBalance.value)

    fun transactionById(id: Long): Transaction? = transactions.value.firstOrNull { it.id == id }

    // ------------------------------------------------------------ transactions

    fun saveTransaction(transaction: Transaction, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.saveTransaction(transaction) }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    fun deleteTransaction(id: Long, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.deleteTransaction(id) }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    // ----------------------------------------------------------------- wallets

    fun saveWallet(wallet: Wallet, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.saveWallet(wallet) }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    fun deleteWallet(id: Long, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.deleteWallet(id) }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    // -------------------------------------------------------------- categories

    fun saveCategory(category: Category, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.saveCategory(category) }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    fun deleteCategory(id: Long, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.deleteCategory(id) }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    // ----------------------------------------------------------------- budgets

    fun saveBudget(categoryId: Long, amount: Long, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.saveBudget(categoryId, amount) }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    fun deleteBudget(categoryId: Long, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.deleteBudget(categoryId) }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    // ---------------------------------------------------------- data utilities

    fun resetAllData(onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.resetAllData() }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    fun loadSampleData(onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching { repository.loadSampleData() }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    fun exportCsv(resolver: ContentResolver, uri: Uri, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val result = runCatching {
                val csv = "\uFEFF" + repository.buildCsv()
                withContext(Dispatchers.IO) {
                    val stream = resolver.openOutputStream(uri)
                        ?: error("Tidak dapat membuka file tujuan.")
                    stream.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                }
            }
            onResult(result.exceptionOrNull()?.message)
        }
    }

    private companion object {
        const val KEY_HIDE_BALANCE = "hide_balance"
    }
}
