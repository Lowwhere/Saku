package com.saku.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saku.app.R
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.components.IconBadge as SakuIconBadge
import com.saku.app.ui.components.SakuCard
import com.saku.app.ui.components.SakuDivider
import com.saku.app.ui.components.SakuTopBar
import com.saku.app.ui.theme.saku
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private enum class SettingsAction { LOAD_SAMPLE, RESET_ALL }

@Composable
fun SettingsScreen(
    viewModel: SakuViewModel,
    onBack: () -> Unit,
    onOpenWallets: () -> Unit,
    onOpenCategories: () -> Unit,
    showMessage: (String) -> Unit
) {
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val hideBalance by viewModel.hideBalance.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var confirmAction by remember { mutableStateOf<SettingsAction?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(context.contentResolver, uri) { error ->
                if (error == null) {
                    showMessage("Transaksi berhasil diekspor ke CSV.")
                } else {
                    showMessage("Gagal mengekspor: ${error ?: "terjadi kesalahan"}")
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakuTopBar(title = "Pengaturan", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 28.dp)
        ) {
            item(key = "hero") {
                SakuCard(contentPadding = PaddingValues(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_saku_logo),
                            contentDescription = "Logo Saku",
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Saku",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Versi 1.0.0",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Aplikasi keuangan pribadi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "pref-label") { SectionLabel("Preferensi") }
            item(key = "pref") {
                SakuCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.Lock,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Sembunyikan saldo",
                        subtitle = "Samarkan nominal di kartu saldo beranda",
                        trailing = {
                            Switch(
                                checked = hideBalance,
                                onCheckedChange = { viewModel.setHideBalance(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        },
                        onClick = { viewModel.setHideBalance(!hideBalance) }
                    )
                }
            }

            item(key = "data-label") { SectionLabel("Kelola data") }
            item(key = "data") {
                SakuCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Dompet",
                        subtitle = "${wallets.size} dompet terdaftar",
                        onClick = onOpenWallets
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Category,
                        tint = MaterialTheme.saku.warning,
                        title = "Kategori",
                        subtitle = "${categories.size} kategori tersedia",
                        onClick = onOpenCategories
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Download,
                        tint = MaterialTheme.saku.transfer,
                        title = "Ekspor transaksi",
                        subtitle = if (transactions.isEmpty()) "Belum ada transaksi untuk diekspor"
                        else "Simpan ${transactions.size} transaksi sebagai file CSV",
                        onClick = {
                            if (transactions.isEmpty()) {
                                showMessage("Belum ada transaksi untuk diekspor.")
                            } else {
                                val date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                                exportLauncher.launch("saku-transaksi-$date.csv")
                            }
                        }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Refresh,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Muat data contoh",
                        subtitle = "Isi dengan dompet, transaksi, dan anggaran contoh",
                        onClick = { confirmAction = SettingsAction.LOAD_SAMPLE }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = Icons.Rounded.DeleteForever,
                        tint = MaterialTheme.colorScheme.error,
                        title = "Hapus semua data",
                        subtitle = "Kembalikan Saku ke kondisi awal",
                        titleColor = MaterialTheme.colorScheme.error,
                        onClick = { confirmAction = SettingsAction.RESET_ALL }
                    )
                }
            }

            item(key = "about-label") { SectionLabel("Tentang") }
            item(key = "about") {
                SakuCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.Info,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Tentang Saku",
                        subtitle = "Versi 1.0.0",
                        onClick = { showAbout = true }
                    )
                }
            }

            item(key = "footer") {
                Text(
                    text = "Dibuat dengan Kotlin dan Jetpack Compose.\nSemua data tersimpan aman di perangkatmu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp, start = 12.dp, end = 12.dp)
                )
            }
        }
    }

    confirmAction?.let { action ->
        val isSample = action == SettingsAction.LOAD_SAMPLE
        val hasTransactions = transactions.isNotEmpty()
        AlertDialog(
            onDismissRequest = { if (!isProcessing) confirmAction = null },
            title = {
                Text(
                    when {
                        !isSample -> "Hapus semua data?"
                        hasTransactions -> "Ganti dengan data contoh?"
                        else -> "Muat data contoh?"
                    }
                )
            },
            text = {
                Text(
                    when {
                        !isSample -> "Semua dompet, kategori, anggaran, dan transaksi akan dihapus permanen. Saku akan kembali ke kondisi awal dengan pengaturan bawaan."
                        hasTransactions -> "Data yang ada saat ini akan diganti dengan dompet, kategori, anggaran, dan transaksi contoh. Tindakan ini tidak dapat dibatalkan."
                        else -> "Saku akan diisi dengan dompet, kategori, anggaran, dan transaksi contoh agar kamu bisa mencoba semua fitur."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isProcessing = true
                        val onResult: (String?) -> Unit = { error ->
                            isProcessing = false
                            confirmAction = null
                            if (error == null) {
                                showMessage(
                                    if (isSample) "Data contoh berhasil dimuat."
                                    else "Semua data berhasil dihapus."
                                )
                            } else {
                                showMessage("Gagal memproses data: $error")
                            }
                        }
                        if (isSample) viewModel.loadSampleData(onResult)
                        else viewModel.resetAllData(onResult)
                    },
                    enabled = !isProcessing
                ) {
                    Text(
                        text = when {
                            !isSample -> "Hapus semua"
                            hasTransactions -> "Ganti data"
                            else -> "Muat data"
                        },
                        color = if (isSample) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmAction = null },
                    enabled = !isProcessing
                ) {
                    Text("Batal")
                }
            }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            icon = {
                Image(
                    painter = painterResource(R.drawable.ic_saku_logo),
                    contentDescription = "Logo Saku",
                    modifier = Modifier.size(60.dp)
                )
            },
            title = { Text("Saku", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Versi 1.0.0",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Saku adalah aplikasi manajemen keuangan pribadi untuk mencatat pemasukan, pengeluaran, dan transfer antar dompet, menyusun anggaran bulanan, serta memahami pola pengeluaran lewat laporan yang sederhana.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Semua data tersimpan secara lokal di perangkatmu dan tidak dikirim ke server mana pun.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsDivider() {
    SakuDivider(modifier = Modifier.padding(horizontal = 14.dp))
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SakuIconBadge(
            icon = icon,
            tint = tint,
            size = 38.dp,
            iconSize = 19.dp,
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = titleColor
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
