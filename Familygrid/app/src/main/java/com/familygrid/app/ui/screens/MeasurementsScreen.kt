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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.MeasurementEntity
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.FamilygridTheme
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PeachTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SageTint
import com.familygrid.app.ui.theme.SoftLavender
import java.util.Locale

private enum class MeasurementUnit(val suffix: String, val label: String) {
    CM("cm", "Centimeters (cm)"),
    IN("in", "Inches (in)")
}

private data class MeasurementFieldSpec(
    val key: String,
    val label: String,
    val defaultCm: String
)

private val bodyMeasurementSpecs = listOf(
    MeasurementFieldSpec("chest", "Chest", "91.5"),
    MeasurementFieldSpec("bust", "Bust", "89.0"),
    MeasurementFieldSpec("waist", "Waist", "71.0"),
    MeasurementFieldSpec("hips", "Hips", "96.5"),
    MeasurementFieldSpec("shoulder", "Shoulder", "40.5"),
    MeasurementFieldSpec("sleeve", "Sleeve", "60.0"),
    MeasurementFieldSpec("height", "Height", "168.0"),
    MeasurementFieldSpec("inseam", "Inseam", "76.0"),
    MeasurementFieldSpec("foot_length", "Foot Length", "24.5")
)

private fun cmToInches(cmValue: Double): Double = cmValue / 2.54
private fun inchesToCm(inValue: Double): Double = inValue * 2.54

private fun formatMeasure(value: Double): String =
    String.format(Locale.US, "%.1f", value).removeSuffix(".0")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeasurementsScreen(
    familyMembers: List<FamilyMemberEntity> = emptyList(),
    savedMeasurements: List<MeasurementEntity> = emptyList(),
    onAddMeasurementClick: () -> Unit = {},
    onOpenHistoryClick: () -> Unit = {},
    onEditMeasurementClick: (MeasurementEntity) -> Unit = {},
    onDeleteMeasurementClick: (MeasurementEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var unit by remember { mutableStateOf(MeasurementUnit.CM) }
    var isEditing by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf<String?>(null) }
    var recordToDelete by remember { mutableStateOf<MeasurementEntity?>(null) }

    val memberNames = remember(familyMembers) {
        if (familyMembers.isNotEmpty()) {
            familyMembers.map { it.name }
        } else {
            listOf("Maya", "Rohan", "Aarav", "Diya")
        }
    }
    var selectedMemberName by remember(memberNames) {
        mutableStateOf(memberNames.firstOrNull().orEmpty())
    }

    // Store canonical values in centimeters
    val valuesCm = remember {
        mutableStateMapOf<String, String>().apply {
            bodyMeasurementSpecs.forEach { put(it.key, it.defaultCm) }
        }
    }

    // Draft strings in the currently active unit while editing
    val draftValues = remember { mutableStateMapOf<String, String>() }

    fun displayValueFor(key: String, targetUnit: MeasurementUnit): String {
        val raw = valuesCm[key]?.toDoubleOrNull() ?: return "—"
        val converted = if (targetUnit == MeasurementUnit.CM) raw else cmToInches(raw)
        return "${formatMeasure(converted)} ${targetUnit.suffix}"
    }

    fun startEditing() {
        savedBanner = null
        bodyMeasurementSpecs.forEach { spec ->
            val rawCm = valuesCm[spec.key]?.toDoubleOrNull()
            draftValues[spec.key] = when {
                rawCm == null -> ""
                unit == MeasurementUnit.CM -> formatMeasure(rawCm)
                else -> formatMeasure(cmToInches(rawCm))
            }
        }
        isEditing = true
    }

    fun saveEdits() {
        bodyMeasurementSpecs.forEach { spec ->
            val parsed = draftValues[spec.key]?.trim()?.toDoubleOrNull()
            if (parsed != null && parsed >= 0) {
                val cm = if (unit == MeasurementUnit.CM) parsed else inchesToCm(parsed)
                valuesCm[spec.key] = formatMeasure(cm)
            }
        }
        isEditing = false
        savedBanner = "Measurements saved for $selectedMemberName."
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = CreamWhite,
        unfocusedContainerColor = CreamWhite,
        focusedBorderColor = RoyalPlum,
        unfocusedBorderColor = SoftLavender,
        focusedLabelColor = RoyalPlum,
        cursorColor = RoyalPlum
    )

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Track accurate body measurements for every family member in centimeters or inches.",
                style = MaterialTheme.typography.bodyMedium,
                color = PlumMuted
            )

            // Member selector chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                memberNames.forEach { name ->
                    FilterChip(
                        selected = selectedMemberName == name,
                        onClick = {
                            selectedMemberName = name
                            savedBanner = null
                        },
                        label = { Text(name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalPlum,
                            selectedLabelColor = CreamWhite
                        )
                    )
                }
            }

            // Unit toggle bar (cm / in)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LavenderTint)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MeasurementUnit.entries.forEach { option ->
                        val selected = unit == option
                        Button(
                            onClick = {
                                if (isEditing && unit != option) {
                                    // Convert draft inputs live when toggling units
                                    bodyMeasurementSpecs.forEach { spec ->
                                        val current = draftValues[spec.key]?.toDoubleOrNull()
                                        if (current != null) {
                                            val converted = if (option == MeasurementUnit.IN) {
                                                cmToInches(current)
                                            } else {
                                                inchesToCm(current)
                                            }
                                            draftValues[spec.key] = formatMeasure(converted)
                                        }
                                    }
                                }
                                unit = option
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) RoyalPlum else LavenderTint,
                                contentColor = if (selected) CreamWhite else RoyalPlum
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }

            // Saved confirmation banner
            savedBanner?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SageTint)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalPlum
                    )
                }
            }

            if (isEditing) {
                // Edit all 9 measurement fields
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Edit Measurements (${unit.suffix})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalPlum
                        )

                        bodyMeasurementSpecs.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { spec ->
                                    OutlinedTextField(
                                        value = draftValues[spec.key].orEmpty(),
                                        onValueChange = { input ->
                                            val cleaned = input.filter { it.isDigit() || it == '.' }
                                            if (cleaned.count { it == '.' } <= 1) {
                                                draftValues[spec.key] = cleaned
                                            }
                                        },
                                        label = { Text("${spec.label} (${unit.suffix})") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal
                                        ),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { isEditing = false },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = RoyalPlum
                                )
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = { saveEdits() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalPlum,
                                    contentColor = CreamWhite
                                )
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            } else {
                // Clean Measurement Table
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RoyalPlum)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Measurement",
                                style = MaterialTheme.typography.labelLarge,
                                color = CreamWhite,
                                modifier = Modifier.weight(1.4f)
                            )
                            Text(
                                text = "cm",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (unit == MeasurementUnit.CM) CreamWhite else SoftLavender,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f)
                            )
                            Text(
                                text = "in",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (unit == MeasurementUnit.IN) CreamWhite else SoftLavender,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f)
                            )
                        }

                        bodyMeasurementSpecs.forEachIndexed { index, spec ->
                            val rowBg = if (index % 2 == 0) CreamWhite else CreamCard
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(rowBg)
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = spec.label,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = RoyalPlum,
                                    modifier = Modifier.weight(1.4f)
                                )
                                Text(
                                    text = displayValueFor(spec.key, MeasurementUnit.CM),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (unit == MeasurementUnit.CM) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    ),
                                    color = if (unit == MeasurementUnit.CM) RoyalPlum else PlumMuted,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )
                                Text(
                                    text = displayValueFor(spec.key, MeasurementUnit.IN),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (unit == MeasurementUnit.IN) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    ),
                                    color = if (unit == MeasurementUnit.IN) RoyalPlum else PlumMuted,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                            if (index < bodyMeasurementSpecs.lastIndex) {
                                HorizontalDivider(
                                    color = SoftLavender.copy(alpha = 0.35f),
                                    thickness = 0.8.dp
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onAddMeasurementClick,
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
                        text = "+ Add Measurement Record",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { startEditing() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum)
                    ) {
                        Text("Quick Edit Table", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onOpenHistoryClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = LavenderTint,
                            contentColor = RoyalPlum
                        )
                    ) {
                        Text("View History", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (savedMeasurements.isNotEmpty()) {
                    Text(
                        text = "Saved Measurement Records",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalPlum
                    )
                    savedMeasurements.forEach { record ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamCard)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${record.memberName.ifBlank { "Member" }} · ${record.measurementType}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalPlum
                                    )
                                    Text(
                                        text = "${record.value} ${record.unit} · ${record.date}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PlumMuted
                                    )
                                    if (record.notes.isNotBlank()) {
                                        Text(
                                            text = record.notes,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PlumMuted
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { onEditMeasurementClick(record) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum)
                                    ) {
                                        Text("Edit", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = { recordToDelete = record },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = PeachTint.copy(alpha = 0.6f),
                                            contentColor = RoyalPlum
                                        )
                                    ) {
                                        Text("Delete", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // Delete confirmation popup for a single measurement record
    recordToDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            containerColor = CreamWhite,
            titleContentColor = RoyalPlum,
            textContentColor = PlumMuted,
            title = { Text("Delete Measurement?") },
            text = {
                Text(
                    "Remove ${record.measurementType} (${record.value} ${record.unit}) for " +
                        "${record.memberName.ifBlank { "this member" }} dated ${record.date}? " +
                        "Only this record will be deleted."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMeasurementClick(record)
                        recordToDelete = null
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
                    onClick = { recordToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MeasurementsScreenPreview() {
    FamilygridTheme(darkTheme = false) {
        MeasurementsScreen()
    }
}
