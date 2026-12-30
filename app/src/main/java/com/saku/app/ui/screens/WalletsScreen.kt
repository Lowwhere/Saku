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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saku.app.data.Wallet
import com.saku.app.data.WalletType
import com.saku.app.data.pickerColors
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.components.AmountInputField
import com.saku.app.ui.components.IconBadge
import com.saku.app.ui.components.SakuCard
import com.saku.app.ui.components.SakuTopBar
import com.saku.app.ui.components.SectionHeader
import com.saku.app.ui.components.displayColor
import com.saku.app.ui.components.walletIconFor
import com.saku.app.ui.theme.AmountLargeStyle
import com.saku.app.ui.theme.SakuColors
import com.saku.app.ui.theme.parseHexColor
import com.saku.app.ui.theme.saku
import com.saku.app.util.formatRupiah
import com.saku.app.util.totalBalance
import com.saku.app.util.walletBalance

@Composable
fun WalletsScreen(
    viewModel: SakuViewModel,
    onBack: () -> Unit,
    showMessage: (String) -> Unit
) {
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val total = remember(wallets, transactions) { totalBalance(wallets, transactions) }

    var showEditor by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<Wallet?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        SakuTopBar(title = "Dompet", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "total") {
                SakuCard(contentPadding = PaddingValues(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 46.dp,
                            iconSize = 23.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Total saldo",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = formatRupiah(total),
                                style = AmountLargeStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${wallets.size} dompet aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "list-header") {
                SectionHeader(
                    title = "Daftar dompet",
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(wallets, key = { it.id }) { wallet ->
                WalletCard(
                    wallet = wallet,
                    balance = walletBalance(wallet, transactions),
                    onClick = {
                        editingWallet = wallet
                        showEditor = true
                    }
                )
            }

            item(key = "helper") {
                Text(
                    text = "Ketuk dompet untuk mengubah nama, saldo awal, atau warnanya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }

        Button(
            onClick = {
                editingWallet = null
                showEditor = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .height(52.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Tambah Dompet", style = MaterialTheme.typography.labelLarge)
        }
    }

    if (showEditor) {
        WalletEditorSheet(
            wallet = editingWallet,
            defaultColor = pickerColors[wallets.size % pickerColors.size],
            onDismiss = { showEditor = false },
            onSave = { wallet, onResult -> viewModel.saveWallet(wallet, onResult) },
            onDelete = { id, onResult -> viewModel.deleteWallet(id, onResult) }
        )
    }
}

@Composable
private fun WalletCard(wallet: Wallet, balance: Long, onClick: () -> Unit) {
    val colors = MaterialTheme.saku
    val tint = MaterialTheme.colorScheme.primary
    SakuCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(
                icon = walletIconFor(wallet.type),
                tint = tint,
                size = 46.dp,
                iconSize = 23.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = wallet.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = wallet.type.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupiah(balance),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = if (balance < 0) colors.expense else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Saldo saat ini",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletEditorSheet(
    wallet: Wallet?,
    defaultColor: String,
    onDismiss: () -> Unit,
    onSave: (Wallet, (String?) -> Unit) -> Unit,
    onDelete: (Long, (String?) -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEdit = wallet != null
    var name by remember { mutableStateOf(wallet?.name.orEmpty()) }
    var type by remember { mutableStateOf(wallet?.type ?: WalletType.CASH) }
    var initialDigits by remember {
        mutableStateOf(wallet?.initialBalance?.takeIf { it > 0L }?.toString().orEmpty())
    }
    var colorHex by remember { mutableStateOf(wallet?.colorHex ?: defaultColor) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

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
                text = if (isEdit) "Ubah Dompet" else "Tambah Dompet",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Catat semua sumber uangmu: tunai, rekening bank, dan e-wallet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    if (it.length <= 28) {
                        name = it
                        errorMessage = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nama dompet") },
                placeholder = { Text("Contoh: Bank BCA") },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Jenis dompet",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WalletType.entries.forEach { option ->
                    val selected = option == type
                    Surface(
                        onClick = { type = option },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.saku.cardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = walletIconFor(option),
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(option.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            AmountInputField(
                digits = initialDigits,
                onDigitsChange = {
                    initialDigits = it
                    errorMessage = null
                },
                label = "Saldo awal"
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Saldo awal adalah saldo sebelum transaksi pertama dicatat di Saku.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Warna dompet",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pickerColors.forEach { option ->
                    val selected = option.equals(colorHex, ignoreCase = true)
                    val swatch = parseHexColor(option)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.onSurface
                                else Color.Transparent
                            )
                            .clickable { colorHex = option }
                            .padding(if (selected) 3.dp else 0.dp)
                            .clip(CircleShape)
                            .background(swatch),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Warna dipilih",
                                tint = if (swatch.luminance() > 0.55f) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Nama dompet tidak boleh kosong."
                        return@Button
                    }
                    isSaving = true
                    errorMessage = null
                    val updated = Wallet(
                        id = wallet?.id ?: 0L,
                        name = name.trim(),
                        type = type,
                        initialBalance = initialDigits.toLongOrNull() ?: 0L,
                        colorHex = colorHex,
                        createdAt = wallet?.createdAt ?: System.currentTimeMillis()
                    )
                    onSave(updated) { error ->
                        if (error == null) {
                            onDismiss()
                        } else {
                            isSaving = false
                            errorMessage = error
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(if (isEdit) "Simpan perubahan" else "Simpan dompet", style = MaterialTheme.typography.labelLarge)
            }

            if (isEdit && wallet != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hapus dompet",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteConfirm && wallet != null) {
        AlertDialog(
            onDismissRequest = { if (!isSaving) showDeleteConfirm = false },
            title = { Text("Hapus dompet?") },
            text = {
                Text("Dompet \"${wallet.name}\" akan dihapus. Dompet yang masih memiliki transaksi tidak dapat dihapus.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isSaving = true
                        onDelete(wallet.id) { error ->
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
