@file:OptIn(ExperimentalMaterial3Api::class)

package com.saku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saku.app.data.Category
import com.saku.app.data.Transaction
import com.saku.app.data.TransactionType
import com.saku.app.data.Wallet
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.components.CategoryBadge
import com.saku.app.ui.components.IconBadge
import com.saku.app.ui.components.SakuCard
import com.saku.app.ui.components.SakuDivider
import com.saku.app.ui.components.displayColor
import com.saku.app.ui.components.walletIconFor
import com.saku.app.ui.theme.KeypadNumberStyle
import com.saku.app.ui.theme.saku
import com.saku.app.util.formatAmountInput
import com.saku.app.util.formatFullDate
import com.saku.app.util.formatRupiah
import com.saku.app.util.sanitizeAmountDigits
import com.saku.app.util.walletBalance
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private enum class WalletPickerTarget { SOURCE, DESTINATION }

@Composable
fun TransactionEditorScreen(
    viewModel: SakuViewModel,
    transactionId: Long,
    initialType: TransactionType?,
    onClose: () -> Unit
) {
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    val existing = remember(transactionId, transactions) {
        if (transactionId > 0) transactions.firstOrNull { it.id == transactionId } else null
    }

    if (transactionId > 0 && existing == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    TransactionEditorContent(
        existing = existing,
        initialType = initialType ?: existing?.type ?: TransactionType.EXPENSE,
        wallets = wallets,
        categories = categories,
        transactions = transactions,
        onSaveTransaction = { transaction, onResult ->
            viewModel.saveTransaction(transaction, onResult)
        },
        onDeleteTransaction = { id, onResult ->
            viewModel.deleteTransaction(id, onResult)
        },
        onClose = onClose
    )
}

@Composable
private fun TransactionEditorContent(
    existing: Transaction?,
    initialType: TransactionType,
    wallets: List<Wallet>,
    categories: List<Category>,
    transactions: List<Transaction>,
    onSaveTransaction: (Transaction, (String?) -> Unit) -> Unit,
    onDeleteTransaction: (Long, (String?) -> Unit) -> Unit,
    onClose: () -> Unit
) {
    val colors = MaterialTheme.saku
    val focusManager = LocalFocusManager.current

    var typeName by rememberSaveable { mutableStateOf(initialType.name) }
    val type = TransactionType.valueOf(typeName)

    var amountDigits by rememberSaveable {
        mutableStateOf(existing?.amount?.toString().orEmpty())
    }
    var categoryId by rememberSaveable {
        mutableStateOf(
            existing?.categoryId ?: if (initialType == TransactionType.TRANSFER) null
            else categories.firstOrNull { it.type == initialType }?.id
        )
    }
    var walletId by rememberSaveable {
        mutableStateOf(existing?.walletId ?: wallets.firstOrNull()?.id)
    }
    var toWalletId by rememberSaveable {
        mutableStateOf(
            existing?.toWalletId
                ?: wallets.firstOrNull { it.id != (existing?.walletId ?: wallets.firstOrNull()?.id) }?.id
        )
    }
    var dateEpochDay by rememberSaveable {
        mutableLongStateOf(existing?.dateEpochDay ?: LocalDate.now().toEpochDay())
    }
    var note by rememberSaveable { mutableStateOf(existing?.note.orEmpty()) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showCategorySheet by remember { mutableStateOf(false) }
    var walletPickerTarget by remember { mutableStateOf<WalletPickerTarget?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val selectedCategory = categories.firstOrNull { it.id == categoryId && it.type == type }
    val selectedWallet = wallets.firstOrNull { it.id == walletId }
    val selectedToWallet = wallets.firstOrNull { it.id == toWalletId }
    val amount = amountDigits.toLongOrNull() ?: 0L

    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val accent = MaterialTheme.colorScheme.primary

    fun switchType(newType: TransactionType) {
        if (newType == type) return
        focusManager.clearFocus()
        typeName = newType.name
        errorMessage = null
        categoryId = if (newType == TransactionType.TRANSFER) null
        else categories.firstOrNull { it.type == newType }?.id
        if (newType == TransactionType.TRANSFER && (toWalletId == null || toWalletId == walletId)) {
            toWalletId = wallets.firstOrNull { it.id != walletId }?.id
        }
        if (newType != TransactionType.TRANSFER) {
            toWalletId = null
        }
    }

    fun pressKey(key: String) {
        errorMessage = null
        amountDigits = when (key) {
            "DEL" -> amountDigits.dropLast(1)
            "000" -> if (amountDigits.isEmpty()) amountDigits else sanitizeAmountDigits(amountDigits + "000")
            else -> {
                if (amountDigits.isEmpty() && key == "0") amountDigits
                else sanitizeAmountDigits(amountDigits + key)
            }
        }
    }

    fun save() {
        if (isSaving) return
        val currentAmount = amountDigits.toLongOrNull() ?: 0L
        if (currentAmount <= 0L) {
            errorMessage = "Masukkan nominal terlebih dahulu."
            return
        }
        if (selectedWallet == null) {
            errorMessage = "Pilih dompet terlebih dahulu."
            return
        }
        if (type == TransactionType.TRANSFER) {
            if (selectedToWallet == null) {
                errorMessage = "Pilih dompet tujuan terlebih dahulu."
                return
            }
            if (selectedToWallet.id == selectedWallet.id) {
                errorMessage = "Dompet tujuan harus berbeda dengan dompet asal."
                return
            }
        } else if (selectedCategory == null) {
            errorMessage = "Pilih kategori terlebih dahulu."
            return
        }

        focusManager.clearFocus()
        errorMessage = null
        isSaving = true
        val transaction = Transaction(
            id = existing?.id ?: 0L,
            type = type,
            amount = currentAmount,
            walletId = selectedWallet.id,
            toWalletId = if (type == TransactionType.TRANSFER) selectedToWallet?.id else null,
            categoryId = if (type == TransactionType.TRANSFER) null else selectedCategory?.id,
            note = note.trim(),
            dateEpochDay = dateEpochDay,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        onSaveTransaction(transaction) { error ->
            if (error == null) {
                onClose()
            } else {
                isSaving = false
                errorMessage = error
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        EditorTopBar(
            isEditing = existing != null,
            isSaving = isSaving,
            onClose = onClose,
            onDelete = { showDeleteConfirm = true },
            onSave = { save() }
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            TypeSegmentedControl(selected = type, onSelect = { switchType(it) })
            AmountDisplay(
                amountDigits = amountDigits,
                accent = accent,
                errorMessage = errorMessage
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            SakuCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                if (type != TransactionType.TRANSFER) {
                    FormRow(
                        leading = {
                            if (selectedCategory != null) {
                                CategoryBadge(category = selectedCategory, size = 38.dp, iconSize = 19.dp)
                            } else {
                                IconBadge(
                                    icon = Icons.Rounded.Category,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    size = 38.dp,
                                    iconSize = 19.dp
                                )
                            }
                        },
                        label = "Kategori",
                        value = selectedCategory?.name ?: "Pilih kategori",
                        onClick = {
                            focusManager.clearFocus()
                            showCategorySheet = true
                        }
                    )
                    SakuDivider(Modifier.padding(vertical = 1.dp))
                }
                FormRow(
                    leading = {
                        if (selectedWallet != null) {
                            WalletBadge(selectedWallet, size = 38.dp, iconSize = 19.dp)
                        } else {
                            IconBadge(
                                icon = Icons.Rounded.SwapHoriz,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                size = 38.dp,
                                iconSize = 19.dp
                            )
                        }
                    },
                    label = if (type == TransactionType.TRANSFER) "Dari dompet" else "Dompet",
                    value = selectedWallet?.name ?: "Pilih dompet",
                    onClick = {
                        focusManager.clearFocus()
                        walletPickerTarget = WalletPickerTarget.SOURCE
                    }
                )
                if (type == TransactionType.TRANSFER) {
                    SakuDivider(Modifier.padding(vertical = 1.dp))
                    FormRow(
                        leading = {
                            if (selectedToWallet != null) {
                                WalletBadge(selectedToWallet, size = 38.dp, iconSize = 19.dp)
                            } else {
                                IconBadge(
                                    icon = Icons.Rounded.SwapHoriz,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 38.dp,
                                    iconSize = 19.dp
                                )
                            }
                        },
                        label = "Ke dompet",
                        value = selectedToWallet?.name ?: "Pilih dompet tujuan",
                        onClick = {
                            focusManager.clearFocus()
                            walletPickerTarget = WalletPickerTarget.DESTINATION
                        }
                    )
                }
                SakuDivider(Modifier.padding(vertical = 1.dp))
                FormRow(
                    leading = {
                        IconBadge(
                            icon = Icons.Rounded.CalendarMonth,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 38.dp,
                            iconSize = 19.dp
                        )
                    },
                    label = "Tanggal",
                    value = formatFullDate(dateEpochDay),
                    onClick = {
                        focusManager.clearFocus()
                        showDatePicker = true
                    }
                )
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 120) note = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Tambah catatan (opsional)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Notes,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                textStyle = MaterialTheme.typography.bodyMedium,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
            Spacer(Modifier.height(20.dp))
        }

        if (!imeVisible) {
            AmountKeypad(onKey = { pressKey(it) })
        }
    }

    if (showCategorySheet) {
        CategoryPickerSheet(
            type = type,
            categories = categories.filter { it.type == type },
            selectedId = categoryId,
            onSelect = {
                categoryId = it
                errorMessage = null
                showCategorySheet = false
            },
            onDismiss = { showCategorySheet = false }
        )
    }

    walletPickerTarget?.let { target ->
        WalletPickerSheet(
            title = if (target == WalletPickerTarget.SOURCE) "Pilih Dompet" else "Pilih Dompet Tujuan",
            wallets = if (target == WalletPickerTarget.DESTINATION) wallets.filter { it.id != walletId } else wallets,
            selectedId = if (target == WalletPickerTarget.SOURCE) walletId else toWalletId,
            transactions = transactions,
            emptyMessage = if (target == WalletPickerTarget.DESTINATION) {
                "Belum ada dompet lain. Tambahkan dompet baru lewat Pengaturan terlebih dahulu."
            } else {
                "Belum ada dompet. Tambahkan dompet lewat Pengaturan terlebih dahulu."
            },
            onSelect = { selected ->
                errorMessage = null
                if (target == WalletPickerTarget.SOURCE) {
                    walletId = selected.id
                    if (type == TransactionType.TRANSFER && (toWalletId == selected.id || toWalletId == null)) {
                        toWalletId = wallets.firstOrNull { it.id != selected.id }?.id
                    }
                } else {
                    toWalletId = selected.id
                }
                walletPickerTarget = null
            },
            onDismiss = { walletPickerTarget = null }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(dateEpochDay)
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateEpochDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState, showModeToggle = false)
        }
    }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { if (!isSaving) showDeleteConfirm = false },
            title = { Text("Hapus transaksi?") },
            text = { Text("Transaksi ini akan dihapus permanen dan saldo dompet akan disesuaikan kembali.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        isSaving = true
                        onDeleteTransaction(existing.id) { error ->
                            if (error == null) {
                                onClose()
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
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    enabled = !isSaving
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun EditorTopBar(
    isEditing: Boolean,
    isSaving: Boolean,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onSave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onClose,
            enabled = !isSaving,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.saku.cardBorder)
        ) {
            Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Tutup",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = if (isEditing) "Ubah Transaksi" else "Catat Transaksi",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isEditing) {
            Surface(
                onClick = onDelete,
                enabled = !isSaving,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.saku.cardBorder)
            ) {
                Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus transaksi",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
        }
        Surface(
            onClick = onSave,
            enabled = !isSaving,
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Row(
                modifier = Modifier
                    .height(42.dp)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun TypeSegmentedControl(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TransactionType.entries.forEach { type ->
                val isSelected = type == selected
                Surface(
                    onClick = { onSelect(type) },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AmountDisplay(
    amountDigits: String,
    accent: Color,
    errorMessage: String?
) {
    val formatted = formatAmountInput(amountDigits)
    val isEmpty = amountDigits.isEmpty()
    val amountFontSize = when {
        formatted.length > 12 -> 27.sp
        formatted.length > 9 -> 30.sp
        else -> 34.sp
    }
    val amountColor = if (isEmpty) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f) else accent
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nominal",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Rp",
                style = MaterialTheme.typography.titleLarge,
                color = amountColor,
                modifier = Modifier.padding(end = 6.dp, top = 4.dp)
            )
            Text(
                text = formatted,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = amountFontSize,
                    lineHeight = (amountFontSize.value * 1.18f).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = amountColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (errorMessage != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun FormRow(
    leading: @Composable () -> Unit,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun WalletBadge(wallet: Wallet, size: androidx.compose.ui.unit.Dp, iconSize: androidx.compose.ui.unit.Dp) {
    IconBadge(
        icon = walletIconFor(wallet.type),
        tint = MaterialTheme.colorScheme.primary,
        size = size,
        iconSize = iconSize
    )
}

@Composable
private fun AmountKeypad(onKey: (String) -> Unit) {
    val colors = MaterialTheme.saku
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("000", "0", "DEL")
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { key ->
                        val isDelete = key == "DEL"
                        Surface(
                            onClick = { onKey(key) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDelete) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isDelete) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (isDelete) {
                                    Icon(
                                        imageVector = Icons.Rounded.Backspace,
                                        contentDescription = "Hapus digit terakhir",
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        style = if (key == "000") KeypadNumberStyle.copy(fontSize = 18.sp)
                                        else KeypadNumberStyle
                                    )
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
private fun CategoryPickerSheet(
    type: TransactionType,
    categories: List<Category>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
        ) {
            Text(
                text = "Pilih Kategori",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Kategori ${type.label.lowercase()} untuk transaksi ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            if (categories.isEmpty()) {
                Text(
                    text = "Belum ada kategori. Tambahkan lewat Pengaturan terlebih dahulu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            } else {
                categories.forEach { category ->
                    val selected = category.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else Color.Transparent
                            )
                            .clickable { onSelect(category.id) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryBadge(category = category, size = 40.dp, iconSize = 20.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        RadioButton(
                            selected = selected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletPickerSheet(
    title: String,
    wallets: List<Wallet>,
    selectedId: Long?,
    transactions: List<Transaction>,
    emptyMessage: String,
    onSelect: (Wallet) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Saldo mengikuti seluruh transaksi yang tercatat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            if (wallets.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            } else {
                wallets.forEach { wallet ->
                    val selected = wallet.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else Color.Transparent
                            )
                            .clickable { onSelect(wallet) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WalletBadge(wallet, size = 40.dp, iconSize = 20.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = wallet.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${wallet.type.label} • ${formatRupiah(walletBalance(wallet, transactions))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    }
}
