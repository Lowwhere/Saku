@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.saku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saku.app.data.Category
import com.saku.app.data.TransactionType
import com.saku.app.data.pickerColors
import com.saku.app.data.pickerIcons
import com.saku.app.ui.SakuViewModel
import com.saku.app.ui.components.CategoryBadge
import com.saku.app.ui.components.SakuCard
import com.saku.app.ui.components.SakuTopBar
import com.saku.app.ui.components.categoryIconFor
import com.saku.app.ui.components.displayColor
import com.saku.app.ui.theme.parseHexColor
import com.saku.app.ui.theme.saku
import com.saku.app.util.categoryUsageCount

@Composable
fun CategoriesScreen(
    viewModel: SakuViewModel,
    onBack: () -> Unit,
    showMessage: (String) -> Unit
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    var tabName by rememberSaveable { mutableStateOf(TransactionType.EXPENSE.name) }
    val tab = TransactionType.valueOf(tabName)
    val visibleCategories = remember(categories, tab) {
        categories.filter { it.type == tab }
    }

    var showEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        SakuTopBar(title = "Kategori", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "tabs") {
                Column {
                    CategoryTypeTabs(selected = tab, onSelect = { tabName = it.name })
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Kategori untuk merapikan transaksi dan laporan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            items(visibleCategories, key = { it.id }) { category ->
                val usage = categoryUsageCount(transactions, category.id)
                CategoryRow(
                    category = category,
                    usageText = if (usage == 0) "Belum dipakai" else "$usage transaksi",
                    onClick = {
                        editingCategory = category
                        showEditor = true
                    }
                )
            }
        }

        Button(
            onClick = {
                editingCategory = null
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
            Text("Tambah Kategori", style = MaterialTheme.typography.labelLarge)
        }
    }

    if (showEditor) {
        CategoryEditorSheet(
            category = editingCategory,
            initialType = tab,
            existingCount = categories.size,
            onDismiss = { showEditor = false },
            onSave = { category, onResult -> viewModel.saveCategory(category, onResult) },
            onDelete = { id, onResult -> viewModel.deleteCategory(id, onResult) }
        )
    }
}

@Composable
private fun CategoryTypeTabs(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit
) {
    val colors = MaterialTheme.saku
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(TransactionType.EXPENSE, TransactionType.INCOME).forEach { type ->
                val isSelected = type == selected
                val accent = if (type == TransactionType.EXPENSE) colors.expense else colors.income
                Surface(
                    onClick = { onSelect(type) },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shadowElevation = if (isSelected && !colors.isDark) 2.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (type == TransactionType.EXPENSE) Icons.Rounded.ArrowUpward
                            else Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(category: Category, usageText: String, onClick: () -> Unit) {
    SakuCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(category = category, size = 44.dp, iconSize = 22.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = usageText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CategoryEditorSheet(
    category: Category?,
    initialType: TransactionType,
    existingCount: Int,
    onDismiss: () -> Unit,
    onSave: (Category, (String?) -> Unit) -> Unit,
    onDelete: (Long, (String?) -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEdit = category != null

    var name by remember { mutableStateOf(category?.name.orEmpty()) }
    var typeName by remember { mutableStateOf((category?.type ?: initialType).name) }
    val type = TransactionType.valueOf(typeName)
    var iconKey by remember {
        mutableStateOf(category?.iconKey ?: if (initialType == TransactionType.EXPENSE) "restaurant" else "work")
    }
    var colorHex by remember {
        mutableStateOf(
            category?.colorHex ?: if (initialType == TransactionType.EXPENSE) "#E86345" else "#159A6B"
        )
    }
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
                text = if (isEdit) "Ubah Kategori" else "Tambah Kategori",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Pilih nama, ikon, dan warna agar mudah dikenali saat mencatat transaksi.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    if (it.length <= 24) {
                        name = it
                        errorMessage = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nama kategori") },
                placeholder = { Text("Contoh: Kopi & Camilan") },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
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
                text = "Jenis kategori",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            if (isEdit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (type == TransactionType.EXPENSE) Icons.Rounded.ArrowUpward
                        else Icons.Rounded.ArrowDownward,
                        contentDescription = null,
                        tint = if (type == TransactionType.EXPENSE) MaterialTheme.saku.expense
                        else MaterialTheme.saku.income,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = type.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "· jenis tidak dapat diubah",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(TransactionType.EXPENSE, TransactionType.INCOME).forEach { option ->
                        val selected = option == type
                        val accent = if (option == TransactionType.EXPENSE) MaterialTheme.saku.expense
                        else MaterialTheme.saku.income
                        Surface(
                            onClick = { typeName = option.name },
                            shape = RoundedCornerShape(50),
                            color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                            contentColor = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.saku.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (option == TransactionType.EXPENSE) Icons.Rounded.ArrowUpward
                                    else Icons.Rounded.ArrowDownward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(option.label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Ikon",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            val iconTint = MaterialTheme.colorScheme.primary
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 6
            ) {
                pickerIcons.forEach { key ->
                    val selected = key == iconKey
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) iconTint.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                            .then(
                                if (selected) Modifier.border(1.5.dp, iconTint, RoundedCornerShape(14.dp))
                                else Modifier
                            )
                            .clickable {
                                iconKey = key
                                errorMessage = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIconFor(key),
                            contentDescription = key,
                            tint = if (selected) iconTint else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Warna",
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
                                if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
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

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryBadge(
                    category = Category(
                        id = 0,
                        name = name.ifBlank { "Pratinjau" },
                        type = type,
                        iconKey = iconKey,
                        colorHex = colorHex
                    ),
                    size = 40.dp,
                    iconSize = 20.dp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Pratinjau tampilan kategori",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Nama kategori tidak boleh kosong."
                        return@Button
                    }
                    isSaving = true
                    errorMessage = null
                    val updated = Category(
                        id = category?.id ?: 0L,
                        name = name.trim(),
                        type = type,
                        iconKey = iconKey,
                        colorHex = colorHex,
                        sortOrder = category?.sortOrder ?: 0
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
                Text(if (isEdit) "Simpan perubahan" else "Simpan kategori", style = MaterialTheme.typography.labelLarge)
            }

            if (isEdit && category != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hapus kategori",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteConfirm && category != null) {
        AlertDialog(
            onDismissRequest = { if (!isSaving) showDeleteConfirm = false },
            title = { Text("Hapus kategori?") },
            text = {
                Text("Kategori \"${category.name}\" akan dihapus. Anggaran untuk kategori ini juga ikut terhapus. Kategori yang masih dipakai transaksi tidak dapat dihapus.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isSaving = true
                        onDelete(category.id) { error ->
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
