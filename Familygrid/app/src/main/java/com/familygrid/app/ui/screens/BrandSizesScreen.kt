package com.familygrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.data.local.BrandSizeEntity
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PeachTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SageTint
import com.familygrid.app.ui.theme.SoftLavender

private val clothingCategories = listOf(
    "T-shirt",
    "Shirt",
    "Jeans",
    "Trousers",
    "Dress",
    "Jacket",
    "Shoe"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrandSizesScreen(
    familyMembers: List<FamilyMemberEntity>,
    brands: List<BrandEntity>,
    brandSizes: List<BrandSizeEntity>,
    onSaveBrandSize: (BrandSizeEntity) -> Unit,
    onDeleteBrandSize: (BrandSizeEntity) -> Unit,
    onAddMemberFirst: () -> Unit = {},
    onAddBrandFirst: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingSize by remember { mutableStateOf<BrandSizeEntity?>(null) }
    var sizeToDelete by remember { mutableStateOf<BrandSizeEntity?>(null) }

    val memberNamesById = remember(familyMembers) {
        familyMembers.associate { it.id to it.name }
    }
    val brandNamesById = remember(brands) {
        brands.associate { it.id to it.name }
    }

    val filteredSizes = remember(brandSizes, selectedCategoryFilter) {
        if (selectedCategoryFilter == "All") {
            brandSizes
        } else {
            brandSizes.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Save exact T-shirt, shirt, jeans, trousers, dress, jacket, and shoe sizes for each family member and brand.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumMuted
                )
            }

            // Prerequisites notice if members or brands are missing
            if (familyMembers.isEmpty() || brands.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PeachTint)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Add a member & brand first",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = RoyalPlum
                            )
                            Text(
                                text = "Brand sizes connect a family member to a clothing brand in Room Database.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoyalPlum
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (familyMembers.isEmpty()) {
                                    Button(
                                        onClick = onAddMemberFirst,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = RoyalPlum,
                                            contentColor = CreamWhite
                                        )
                                    ) { Text("Add Member") }
                                }
                                if (brands.isEmpty()) {
                                    Button(
                                        onClick = onAddBrandFirst,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = RoyalPlum,
                                            contentColor = CreamWhite
                                        )
                                    ) { Text("Add Brand") }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Button(
                        onClick = {
                            editingSize = null
                            showAddEditDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalPlum,
                            contentColor = CreamWhite
                        )
                    ) {
                        Text(
                            text = "+ Save Clothing Size",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // Category filter chips
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (listOf("All") + clothingCategories).forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat,
                            onClick = { selectedCategoryFilter = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftLavender,
                                selectedLabelColor = RoyalPlum
                            )
                        )
                    }
                }
            }

            if (filteredSizes.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamCard)
                    ) {
                        Text(
                            text = if (selectedCategoryFilter == "All") {
                                "No clothing sizes saved yet. Tap \"+ Save Clothing Size\" above to add one."
                            } else {
                                "No saved sizes for $selectedCategoryFilter yet."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(filteredSizes, key = { it.id }) { item ->
                    val memberName = memberNamesById[item.memberId] ?: "Family Member"
                    val brandName = brandNamesById[item.brandId] ?: "Brand"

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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "$memberName · $brandName",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RoyalPlum
                                    )
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PlumMuted
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SageTint)
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = item.sizeLabel,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RoyalPlum
                                    )
                                }
                            }

                            if (item.fitNote.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(LavenderTint)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Fit note: ${item.fitNote}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RoyalPlum
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        editingSize = item
                                        showAddEditDialog = true
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = RoyalPlum
                                    )
                                ) {
                                    Text("Edit")
                                }
                                OutlinedButton(
                                    onClick = { sizeToDelete = item },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = PeachTint.copy(alpha = 0.6f),
                                        contentColor = RoyalPlum
                                    )
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showAddEditDialog && familyMembers.isNotEmpty() && brands.isNotEmpty()) {
        AddEditBrandSizeDialog(
            familyMembers = familyMembers,
            brands = brands,
            initialSize = editingSize,
            onDismiss = { showAddEditDialog = false },
            onSave = { entity ->
                onSaveBrandSize(entity)
                showAddEditDialog = false
            }
        )
    }

    sizeToDelete?.let { item ->
        val mName = memberNamesById[item.memberId] ?: "this member"
        val bName = brandNamesById[item.brandId] ?: "this brand"
        AlertDialog(
            onDismissRequest = { sizeToDelete = null },
            containerColor = CreamWhite,
            titleContentColor = RoyalPlum,
            textContentColor = PlumMuted,
            title = { Text("Delete Saved Size?") },
            text = {
                Text("Remove ${item.category} size \"${item.sizeLabel}\" for $mName at $bName?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBrandSize(item)
                        sizeToDelete = null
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
                    onClick = { sizeToDelete = null },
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
private fun AddEditBrandSizeDialog(
    familyMembers: List<FamilyMemberEntity>,
    brands: List<BrandEntity>,
    initialSize: BrandSizeEntity?,
    onDismiss: () -> Unit,
    onSave: (BrandSizeEntity) -> Unit
) {
    var selectedMemberId by remember(initialSize) {
        mutableIntStateOf(initialSize?.memberId ?: familyMembers.first().id)
    }
    var selectedBrandId by remember(initialSize) {
        mutableIntStateOf(initialSize?.brandId ?: brands.first().id)
    }
    var selectedCategory by remember(initialSize) {
        mutableStateOf(initialSize?.category ?: clothingCategories.first())
    }
    var sizeLabel by remember(initialSize) {
        mutableStateOf(initialSize?.sizeLabel.orEmpty())
    }
    var fitNote by remember(initialSize) {
        mutableStateOf(initialSize?.fitNote.orEmpty())
    }
    var sizeError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RoyalPlum,
        unfocusedBorderColor = SoftLavender,
        focusedLabelColor = RoyalPlum,
        cursorColor = RoyalPlum
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamWhite,
        titleContentColor = RoyalPlum,
        textContentColor = PlumMuted,
        title = {
            Text(
                text = if (initialSize == null) "Save Clothing Size" else "Edit Clothing Size",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Family Member", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    familyMembers.forEach { member ->
                        FilterChip(
                            selected = selectedMemberId == member.id,
                            onClick = { selectedMemberId = member.id },
                            label = { Text(member.name, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalPlum,
                                selectedLabelColor = CreamWhite
                            )
                        )
                    }
                }

                Text("Brand", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    brands.forEach { brand ->
                        FilterChip(
                            selected = selectedBrandId == brand.id,
                            onClick = { selectedBrandId = brand.id },
                            label = { Text(brand.name, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftLavender,
                                selectedLabelColor = RoyalPlum
                            )
                        )
                    }
                }

                Text("Item Type", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    clothingCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftLavender,
                                selectedLabelColor = RoyalPlum
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = sizeLabel,
                    onValueChange = {
                        sizeLabel = it
                        sizeError = null
                    },
                    label = { Text("Size * (e.g. M, 32/30, UK 8)") },
                    singleLine = true,
                    isError = sizeError != null,
                    supportingText = sizeError?.let { msg -> { Text(msg) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = fitNote,
                    onValueChange = { fitNote = it },
                    label = { Text("Fitting Notes (Optional)") },
                    placeholder = { Text("e.g. Slim fit, size up for comfort") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = sizeLabel.trim()
                    if (trimmed.isEmpty()) {
                        sizeError = "Size is required."
                        return@Button
                    }
                    onSave(
                        BrandSizeEntity(
                            id = initialSize?.id ?: 0,
                            brandId = selectedBrandId,
                            memberId = selectedMemberId,
                            category = selectedCategory,
                            sizeLabel = trimmed,
                            fitNote = fitNote.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalPlum,
                    contentColor = CreamWhite
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (initialSize == null) "Save" else "Update")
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
