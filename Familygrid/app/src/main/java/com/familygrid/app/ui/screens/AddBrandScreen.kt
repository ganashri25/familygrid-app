package com.familygrid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SoftLavender

private val formBrandCategories = listOf(
    "Casual",
    "Tops & Shirts",
    "Denim",
    "Footwear",
    "Activewear",
    "Kids",
    "Formal"
)

private val formSizeSystems = listOf(
    "International",
    "US",
    "UK",
    "EU",
    "IN"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddBrandScreen(
    existingBrands: List<BrandEntity>,
    editingBrand: BrandEntity? = null,
    onSave: (BrandEntity) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    var brandName by remember(editingBrand) { mutableStateOf(editingBrand?.name.orEmpty()) }
    var category by remember(editingBrand) { mutableStateOf(editingBrand?.category ?: "Casual") }
    var description by remember(editingBrand) { mutableStateOf(editingBrand?.description.orEmpty()) }
    var sizeSystem by remember(editingBrand) {
        mutableStateOf(editingBrand?.sizeSystem ?: "International")
    }
    var notes by remember(editingBrand) { mutableStateOf(editingBrand?.notes.orEmpty()) }
    var accentIndex by remember(editingBrand) {
        mutableIntStateOf(editingBrand?.accentColorIndex ?: 0)
    }

    var nameError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = CreamWhite,
        unfocusedContainerColor = CreamWhite,
        focusedBorderColor = RoyalPlum,
        unfocusedBorderColor = SoftLavender,
        focusedLabelColor = RoyalPlum,
        cursorColor = RoyalPlum,
        errorBorderColor = CoralPeach,
        errorLabelColor = CoralPeach
    )

    fun validateAndSave() {
        val trimmed = brandName.trim()
        if (trimmed.isEmpty()) {
            nameError = "Brand name is required."
            return
        }

        // Case-insensitive duplicate check excluding the currently edited brand
        val duplicateExists = existingBrands.any { brand ->
            brand.name.trim().equals(trimmed, ignoreCase = true) &&
                brand.id != (editingBrand?.id ?: -1)
        }
        if (duplicateExists) {
            nameError = "\"$trimmed\" already exists. Duplicate brands are not allowed."
            return
        }

        nameError = null
        onSave(
            BrandEntity(
                id = editingBrand?.id ?: 0,
                name = trimmed,
                category = category,
                description = description.trim(),
                sizeSystem = sizeSystem,
                notes = notes.trim(),
                savedSizeCount = editingBrand?.savedSizeCount ?: 0,
                accentColorIndex = accentIndex
            )
        )
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CreamCard)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = brandName,
                        onValueChange = {
                            brandName = it
                            if (nameError != null) nameError = null
                        },
                        label = { Text("Brand Name *") },
                        placeholder = { Text("e.g. Zara, Nike, Uniqlo") },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = nameError?.let { msg -> { Text(msg) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    Text(
                        text = "Clothing Category *",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPlum
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        formBrandCategories.forEach { cat ->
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

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        placeholder = { Text("e.g. Everyday essentials and seasonal outerwear") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    Text(
                        text = "Size System *",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPlum
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        formSizeSystems.forEach { system ->
                            FilterChip(
                                selected = sizeSystem == system,
                                onClick = { sizeSystem = system },
                                label = { Text(system, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPlum,
                                    selectedLabelColor = CreamWhite
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (Optional)") },
                        placeholder = { Text("e.g. Runs slightly slim; size up for jackets") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                }
            }

            Button(
                onClick = { validateAndSave() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalPlum,
                    contentColor = CreamWhite
                )
            ) {
                Text(
                    text = if (editingBrand == null) "Save Brand" else "Update Brand",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum)
            ) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
