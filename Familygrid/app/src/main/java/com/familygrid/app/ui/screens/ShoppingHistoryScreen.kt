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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.familygrid.app.R
import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.PurchaseEntity
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PeachTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SageTint
import com.familygrid.app.ui.theme.SoftLavender
import java.time.LocalDate
import java.util.Locale

private val purchaseCategories = listOf(
    "T-shirt",
    "Shirt",
    "Jeans",
    "Trousers",
    "Dress",
    "Jacket",
    "Shoe",
    "Casual"
)

private val fitStatusOptions = listOf(
    "Perfect fit",
    "Slightly loose",
    "Slightly tight"
)

@Composable
fun ShoppingHistoryScreen(
    purchases: List<PurchaseEntity> = emptyList(),
    familyMembers: List<FamilyMemberEntity> = emptyList(),
    brands: List<BrandEntity> = emptyList(),
    onSavePurchase: (PurchaseEntity) -> Unit = {},
    onDeletePurchase: (PurchaseEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingPurchase by remember { mutableStateOf<PurchaseEntity?>(null) }
    var purchaseToDelete by remember { mutableStateOf<PurchaseEntity?>(null) }

    val filteredPurchases = remember(searchQuery, purchases) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            purchases
        } else {
            purchases.filter { item ->
                item.itemName.contains(q, ignoreCase = true) ||
                    item.memberName.contains(q, ignoreCase = true) ||
                    item.brandName.contains(q, ignoreCase = true) ||
                    item.category.contains(q, ignoreCase = true) ||
                    item.store.contains(q, ignoreCase = true) ||
                    item.size.contains(q, ignoreCase = true)
            }
        }
    }

    val totalSpend = remember(filteredPurchases) {
        filteredPurchases.sumOf { it.price }
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search + Add Purchase row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search product, brand, store…") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Search purchases",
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
                        editingPurchase = null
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
                        contentDescription = "Add Purchase",
                        tint = CreamWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Summary banner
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
                            text = "${filteredPurchases.size} purchase${if (filteredPurchases.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalPlum
                        )
                        Text(
                            text = "Track sizes, stores & prices",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlumMuted
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "₹%.2f", totalSpend),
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
                if (purchases.isEmpty()) {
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
                                    text = "No purchases logged yet",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = RoyalPlum
                                )
                                Text(
                                    text = "Record clothing purchases with size, price, store, and date so you always remember what fit best.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlumMuted
                                )
                                Button(
                                    onClick = {
                                        editingPurchase = null
                                        showAddEditDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalPlum,
                                        contentColor = CreamWhite
                                    )
                                ) {
                                    Text("Add First Purchase")
                                }
                            }
                        }
                    }
                } else if (filteredPurchases.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamCard)
                        ) {
                            Text(
                                text = "No purchases match \"$searchQuery\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlumMuted,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredPurchases, key = { it.id }) { purchase ->
                        PurchaseCard(
                            purchase = purchase,
                            onEdit = {
                                editingPurchase = purchase
                                showAddEditDialog = true
                            },
                            onDelete = { purchaseToDelete = purchase }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditPurchaseDialog(
            initialPurchase = editingPurchase,
            familyMembers = familyMembers,
            brands = brands,
            onDismiss = { showAddEditDialog = false },
            onSave = { entity ->
                onSavePurchase(entity)
                showAddEditDialog = false
            }
        )
    }

    purchaseToDelete?.let { purchase ->
        AlertDialog(
            onDismissRequest = { purchaseToDelete = null },
            containerColor = CreamWhite,
            titleContentColor = RoyalPlum,
            textContentColor = PlumMuted,
            title = { Text("Delete Purchase?") },
            text = {
                Text(
                    "Remove \"${purchase.itemName}\" (${purchase.brandName} · ${purchase.size}) " +
                        "purchased on ${purchase.date}?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePurchase(purchase)
                        purchaseToDelete = null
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
                    onClick = { purchaseToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PurchaseCard(
    purchase: PurchaseEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                verticalAlignment = Alignment.Top,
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
                            .clip(RoundedCornerShape(14.dp))
                            .background(SoftLavender.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_shopping_bag),
                            contentDescription = purchase.itemName,
                            tint = RoyalPlum,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = purchase.itemName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalPlum,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${purchase.memberName} · ${purchase.brandName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted
                        )
                        Text(
                            text = "${purchase.category} · Size ${purchase.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalPlum
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "₹%.2f", purchase.price),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalPlum
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SageTint)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = purchase.fitStatus,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = RoyalPlum
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (purchase.store.isNotBlank()) "Store: ${purchase.store}" else "Store: —",
                    style = MaterialTheme.typography.labelMedium,
                    color = PlumMuted
                )
                Text(
                    text = purchase.date,
                    style = MaterialTheme.typography.labelMedium,
                    color = PlumMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        contentDescription = "Edit purchase",
                        tint = RoyalPlum,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PeachTint.copy(alpha = 0.6f),
                        contentColor = RoyalPlum
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete),
                        contentDescription = "Delete purchase",
                        tint = RoyalPlum,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditPurchaseDialog(
    initialPurchase: PurchaseEntity?,
    familyMembers: List<FamilyMemberEntity>,
    brands: List<BrandEntity>,
    onDismiss: () -> Unit,
    onSave: (PurchaseEntity) -> Unit
) {
    val today = remember { LocalDate.now().toString() }

    var productName by remember(initialPurchase) {
        mutableStateOf(initialPurchase?.itemName.orEmpty())
    }
    var memberName by remember(initialPurchase) {
        mutableStateOf(
            initialPurchase?.memberName
                ?: familyMembers.firstOrNull()?.name.orEmpty()
        )
    }
    var brandName by remember(initialPurchase) {
        mutableStateOf(
            initialPurchase?.brandName
                ?: brands.firstOrNull()?.name.orEmpty()
        )
    }
    var category by remember(initialPurchase) {
        mutableStateOf(initialPurchase?.category ?: "Casual")
    }
    var size by remember(initialPurchase) {
        mutableStateOf(initialPurchase?.size.orEmpty())
    }
    var priceText by remember(initialPurchase) {
        mutableStateOf(
            if (initialPurchase != null && initialPurchase.price > 0.0) {
                initialPurchase.price.toString()
            } else {
                ""
            }
        )
    }
    var store by remember(initialPurchase) {
        mutableStateOf(initialPurchase?.store.orEmpty())
    }
    var date by remember(initialPurchase) {
        mutableStateOf(initialPurchase?.date?.ifBlank { today } ?: today)
    }
    var fitStatus by remember(initialPurchase) {
        mutableStateOf(initialPurchase?.fitStatus ?: fitStatusOptions.first())
    }

    var productError by remember { mutableStateOf<String?>(null) }
    var memberError by remember { mutableStateOf<String?>(null) }
    var brandError by remember { mutableStateOf<String?>(null) }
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
                text = if (initialPurchase == null) "Add Purchase" else "Edit Purchase",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = productName,
                    onValueChange = {
                        productName = it
                        productError = null
                    },
                    label = { Text("Product Name *") },
                    singleLine = true,
                    isError = productError != null,
                    supportingText = productError?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = memberName,
                    onValueChange = {
                        memberName = it
                        memberError = null
                    },
                    label = { Text("Family Member *") },
                    singleLine = true,
                    isError = memberError != null,
                    supportingText = memberError?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (familyMembers.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        familyMembers.forEach { member ->
                            FilterChip(
                                selected = memberName.equals(member.name, ignoreCase = true),
                                onClick = {
                                    memberName = member.name
                                    memberError = null
                                },
                                label = { Text(member.name, style = MaterialTheme.typography.labelMedium) },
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
                    onValueChange = {
                        brandName = it
                        brandError = null
                    },
                    label = { Text("Brand *") },
                    singleLine = true,
                    isError = brandError != null,
                    supportingText = brandError?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (brands.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        brands.forEach { brand ->
                            FilterChip(
                                selected = brandName.equals(brand.name, ignoreCase = true),
                                onClick = {
                                    brandName = brand.name
                                    brandError = null
                                },
                                label = { Text(brand.name, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftLavender,
                                    selectedLabelColor = RoyalPlum
                                )
                            )
                        }
                    }
                }

                Text("Clothing Category", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    purchaseCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftLavender,
                                selectedLabelColor = RoyalPlum
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = size,
                        onValueChange = {
                            size = it
                            sizeError = null
                        },
                        label = { Text("Size *") },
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
                        label = { Text("Price (₹)") },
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
                    label = { Text("Store") },
                    placeholder = { Text("e.g. Myntra, Zara Mall, Ajio") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Purchase Date (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Fit Status", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fitStatusOptions.forEach { option ->
                        FilterChip(
                            selected = fitStatus == option,
                            onClick = { fitStatus = option },
                            label = { Text(option, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftLavender,
                                selectedLabelColor = RoyalPlum
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedProduct = productName.trim()
                    val trimmedMember = memberName.trim()
                    val trimmedBrand = brandName.trim()
                    val trimmedSize = size.trim()

                    var valid = true
                    if (trimmedProduct.isEmpty()) {
                        productError = "Required"
                        valid = false
                    }
                    if (trimmedMember.isEmpty()) {
                        memberError = "Required"
                        valid = false
                    }
                    if (trimmedBrand.isEmpty()) {
                        brandError = "Required"
                        valid = false
                    }
                    if (trimmedSize.isEmpty()) {
                        sizeError = "Required"
                        valid = false
                    }
                    if (!valid) return@Button

                    val matchedBrandId = brands.firstOrNull {
                        it.name.equals(trimmedBrand, ignoreCase = true)
                    }?.id

                    onSave(
                        PurchaseEntity(
                            id = initialPurchase?.id ?: 0,
                            brandId = matchedBrandId,
                            brandName = trimmedBrand,
                            memberName = trimmedMember,
                            itemName = trimmedProduct,
                            category = category,
                            size = trimmedSize,
                            price = priceText.toDoubleOrNull() ?: 0.0,
                            store = store.trim(),
                            date = date.trim().ifBlank { today },
                            fitStatus = fitStatus
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalPlum,
                    contentColor = CreamWhite
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (initialPurchase == null) "Save" else "Update")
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
