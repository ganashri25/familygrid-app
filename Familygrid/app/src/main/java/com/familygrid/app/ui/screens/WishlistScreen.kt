package com.familygrid.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.familygrid.app.R
import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.WishlistItemEntity
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PeachTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SoftLavender
import java.util.Locale

@Composable
fun WishlistScreen(
    wishlistItems: List<WishlistItemEntity> = emptyList(),
    familyMembers: List<FamilyMemberEntity> = emptyList(),
    brands: List<BrandEntity> = emptyList(),
    onSaveWishlistItem: (WishlistItemEntity) -> Unit = {},
    onDeleteWishlistItem: (WishlistItemEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WishlistItemEntity?>(null) }
    var itemToDelete by remember { mutableStateOf<WishlistItemEntity?>(null) }

    val filtered = remember(wishlistItems, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            wishlistItems
        } else {
            wishlistItems.filter { item ->
                item.title.contains(q, ignoreCase = true) ||
                    item.memberName.contains(q, ignoreCase = true) ||
                    item.brandName.contains(q, ignoreCase = true) ||
                    item.preferredSize.contains(q, ignoreCase = true) ||
                    item.store.contains(q, ignoreCase = true)
            }
        }
    }

    val totalEstimate = remember(filtered) {
        filtered.sumOf { it.estimatedPrice }
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search wishlist items…") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Search wishlist",
                            tint = RoyalPlum,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CreamCard,
                        unfocusedContainerColor = CreamCard,
                        focusedBorderColor = RoyalPlum,
                        unfocusedBorderColor = SoftLavender.copy(alpha = 0.65f),
                        cursorColor = RoyalPlum
                    )
                )

                Button(
                    onClick = {
                        editingItem = null
                        showAddEditDialog = true
                    },
                    modifier = Modifier.height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalPlum,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = "Add Wishlist Item",
                        tint = CreamWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Estimated total banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LavenderTint)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${filtered.size} wishlist item${if (filtered.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalPlum
                        )
                        Text(
                            text = "Estimated total budget",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlumMuted
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "₹%.2f", totalEstimate),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalPlum
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (wishlistItems.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamCard)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Your wishlist is empty",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = RoyalPlum
                                )
                                Text(
                                    text = "Save upcoming clothing items with preferred sizes and estimated prices.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlumMuted
                                )
                                Button(
                                    onClick = {
                                        editingItem = null
                                        showAddEditDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalPlum,
                                        contentColor = CreamWhite
                                    )
                                ) {
                                    Text("Add First Item")
                                }
                            }
                        }
                    }
                } else if (filtered.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamCard)
                        ) {
                            Text(
                                text = "No wishlist items match \"$searchQuery\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlumMuted,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamCard),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(PeachTint),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_heart),
                                                contentDescription = item.title,
                                                tint = CoralPeach,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = RoyalPlum
                                            )
                                            val subtitle = buildList {
                                                if (item.memberName.isNotBlank()) add("For ${item.memberName}")
                                                if (item.brandName.isNotBlank()) add(item.brandName)
                                                if (item.store.isNotBlank()) add(item.store)
                                            }.joinToString(" · ")
                                            if (subtitle.isNotBlank()) {
                                                Text(
                                                    text = subtitle,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = PlumMuted
                                                )
                                            }
                                        }
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = String.format(Locale.US, "₹%.2f", item.estimatedPrice),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = RoyalPlum
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(CoralPeach.copy(alpha = 0.25f))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "Size ${item.preferredSize}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = RoyalPlum
                                            )
                                        }
                                    }
                                }

                                if (item.notes.isNotBlank()) {
                                    Text(
                                        text = item.notes,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PlumMuted
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            editingItem = item
                                            showAddEditDialog = true
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_edit),
                                            contentDescription = "Edit",
                                            tint = RoyalPlum,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Edit", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = { itemToDelete = item },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = PeachTint.copy(alpha = 0.6f),
                                            contentColor = RoyalPlum
                                        )
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_delete),
                                            contentDescription = "Delete",
                                            tint = RoyalPlum,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Delete", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditWishlistDialog(
            initialItem = editingItem,
            familyMembers = familyMembers,
            brands = brands,
            onDismiss = { showAddEditDialog = false },
            onSave = { entity ->
                onSaveWishlistItem(entity)
                showAddEditDialog = false
            }
        )
    }

    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = CreamWhite,
            titleContentColor = RoyalPlum,
            textContentColor = PlumMuted,
            title = { Text("Remove Wishlist Item?") },
            text = {
                Text("Remove \"${item.title}\" (Size ${item.preferredSize}) from your Wishlist?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteWishlistItem(item)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralPeach,
                        contentColor = RoyalPlum
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { itemToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditWishlistDialog(
    initialItem: WishlistItemEntity?,
    familyMembers: List<FamilyMemberEntity>,
    brands: List<BrandEntity>,
    onDismiss: () -> Unit,
    onSave: (WishlistItemEntity) -> Unit
) {
    var title by remember(initialItem) { mutableStateOf(initialItem?.title.orEmpty()) }
    var memberName by remember(initialItem) {
        mutableStateOf(
            initialItem?.memberName
                ?: familyMembers.firstOrNull()?.name.orEmpty()
        )
    }
    var brandName by remember(initialItem) {
        mutableStateOf(
            initialItem?.brandName
                ?: brands.firstOrNull()?.name.orEmpty()
        )
    }
    var preferredSize by remember(initialItem) {
        mutableStateOf(initialItem?.preferredSize.orEmpty())
    }
    var priceText by remember(initialItem) {
        mutableStateOf(
            if (initialItem != null && initialItem.estimatedPrice > 0.0) {
                initialItem.estimatedPrice.toString()
            } else {
                ""
            }
        )
    }
    var store by remember(initialItem) { mutableStateOf(initialItem?.store.orEmpty()) }
    var notes by remember(initialItem) { mutableStateOf(initialItem?.notes.orEmpty()) }

    var titleError by remember { mutableStateOf<String?>(null) }
    var sizeError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RoyalPlum,
        unfocusedBorderColor = SoftLavender,
        focusedLabelColor = RoyalPlum,
        cursorColor = RoyalPlum,
        errorBorderColor = CoralPeach,
        errorLabelColor = CoralPeach
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamWhite,
        titleContentColor = RoyalPlum,
        textContentColor = PlumMuted,
        title = {
            Text(
                text = if (initialItem == null) "Add Wishlist Item" else "Edit Wishlist Item",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                    },
                    label = { Text("Item Name *") },
                    singleLine = true,
                    isError = titleError != null,
                    supportingText = titleError?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = memberName,
                    onValueChange = { memberName = it },
                    label = { Text("Family Member") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (familyMembers.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        familyMembers.forEach { m ->
                            FilterChip(
                                selected = memberName.equals(m.name, ignoreCase = true),
                                onClick = { memberName = m.name },
                                label = { Text(m.name, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPlum,
                                    selectedLabelColor = CreamWhite
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = brandName,
                    onValueChange = { brandName = it },
                    label = { Text("Brand") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (brands.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        brands.forEach { b ->
                            FilterChip(
                                selected = brandName.equals(b.name, ignoreCase = true),
                                onClick = { brandName = b.name },
                                label = { Text(b.name, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftLavender,
                                    selectedLabelColor = RoyalPlum
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = preferredSize,
                        onValueChange = {
                            preferredSize = it
                            sizeError = null
                        },
                        label = { Text("Preferred Size *") },
                        singleLine = true,
                        isError = sizeError != null,
                        supportingText = sizeError?.let { msg -> { Text(msg) } },
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { input ->
                            val cleaned = input.filter { it.isDigit() || it == '.' }
                            if (cleaned.count { it == '.' } <= 1) priceText = cleaned
                        },
                        label = { Text("Est. Price (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = store,
                    onValueChange = { store = it },
                    label = { Text("Store (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    val trimmedSize = preferredSize.trim()
                    var valid = true
                    if (trimmedTitle.isEmpty()) {
                        titleError = "Required"
                        valid = false
                    }
                    if (trimmedSize.isEmpty()) {
                        sizeError = "Required"
                        valid = false
                    }
                    if (!valid) return@Button

                    onSave(
                        WishlistItemEntity(
                            id = initialItem?.id ?: 0,
                            title = trimmedTitle,
                            memberName = memberName.trim(),
                            brandName = brandName.trim(),
                            preferredSize = trimmedSize,
                            estimatedPrice = priceText.toDoubleOrNull() ?: 0.0,
                            store = store.trim(),
                            notes = notes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalPlum,
                    contentColor = CreamWhite
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (initialItem == null) "Save" else "Update")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
            ) {
                Text("Cancel")
            }
        }
    )
}
