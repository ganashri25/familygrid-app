package com.familygrid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.MeasurementEntity
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PeachTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SoftLavender
import java.time.LocalDate

private val measurementTypes = listOf(
    "Chest",
    "Bust",
    "Waist",
    "Hips",
    "Shoulder",
    "Sleeve",
    "Height",
    "Inseam",
    "Foot Length"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddMeasurementScreen(
    familyMembers: List<FamilyMemberEntity>,
    existingMeasurement: MeasurementEntity? = null,
    onSave: (MeasurementEntity) -> Unit,
    onCancel: () -> Unit,
    onAddFamilyMemberFirst: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val today = remember { LocalDate.now().toString() }

    var selectedMemberId by remember(existingMeasurement, familyMembers) {
        mutableIntStateOf(
            existingMeasurement?.memberId
                ?: familyMembers.firstOrNull()?.id
                ?: -1
        )
    }
    var measurementType by remember(existingMeasurement) {
        mutableStateOf(existingMeasurement?.measurementType ?: measurementTypes.first())
    }
    var valueText by remember(existingMeasurement) {
        mutableStateOf(existingMeasurement?.value.orEmpty())
    }
    var unit by remember(existingMeasurement) {
        mutableStateOf(existingMeasurement?.unit ?: "cm")
    }
    var dateText by remember(existingMeasurement) {
        mutableStateOf(existingMeasurement?.date?.ifBlank { today } ?: today)
    }
    var notes by remember(existingMeasurement) {
        mutableStateOf(existingMeasurement?.notes.orEmpty())
    }

    var memberError by remember { mutableStateOf<String?>(null) }
    var valueError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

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
        var valid = true
        val chosenMember = familyMembers.firstOrNull { it.id == selectedMemberId }
        if (chosenMember == null) {
            memberError = "Please select or add a family member first."
            valid = false
        } else {
            memberError = null
        }

        val parsedValue = valueText.trim().toDoubleOrNull()
        if (valueText.trim().isEmpty()) {
            valueError = "Measurement value is required."
            valid = false
        } else if (parsedValue == null || parsedValue <= 0.0 || parsedValue > 300.0) {
            valueError = "Enter a valid value between 0.1 and 300."
            valid = false
        } else {
            valueError = null
        }

        if (dateText.trim().isEmpty()) {
            dateError = "Date is required (YYYY-MM-DD)."
            valid = false
        } else {
            dateError = null
        }

        if (!valid || chosenMember == null) return

        onSave(
            MeasurementEntity(
                id = existingMeasurement?.id ?: 0,
                memberId = chosenMember.id,
                memberName = chosenMember.name,
                measurementType = measurementType,
                value = valueText.trim(),
                unit = unit,
                date = dateText.trim(),
                notes = notes.trim()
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
            if (familyMembers.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PeachTint)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Add a family member first",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalPlum
                        )
                        Text(
                            text = "Measurements are linked to a family member in Room Database. Create a profile first to save measurements.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalPlum
                        )
                        Button(
                            onClick = onAddFamilyMemberFirst,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalPlum,
                                contentColor = CreamWhite
                            )
                        ) {
                            Text("Add Family Member")
                        }
                    }
                }
            }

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
                    // Family Member selector
                    Text(
                        text = "Family Member *",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPlum
                    )
                    if (familyMembers.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            familyMembers.forEach { member ->
                                FilterChip(
                                    selected = selectedMemberId == member.id,
                                    onClick = {
                                        selectedMemberId = member.id
                                        memberError = null
                                    },
                                    label = { Text(member.name) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalPlum,
                                        selectedLabelColor = CreamWhite
                                    )
                                )
                            }
                        }
                    }
                    memberError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralPeach
                        )
                    }

                    // Measurement Type selector
                    Text(
                        text = "Measurement Type *",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPlum
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        measurementTypes.forEach { type ->
                            FilterChip(
                                selected = measurementType == type,
                                onClick = { measurementType = type },
                                label = { Text(type, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftLavender,
                                    selectedLabelColor = RoyalPlum
                                )
                            )
                        }
                    }

                    // Value + Unit row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = valueText,
                            onValueChange = { input ->
                                val cleaned = input.filter { it.isDigit() || it == '.' }
                                if (cleaned.count { it == '.' } <= 1) {
                                    valueText = cleaned
                                    valueError = null
                                }
                            },
                            label = { Text("Value *") },
                            placeholder = { Text(if (unit == "cm") "e.g. 91.5" else "e.g. 36") },
                            singleLine = true,
                            isError = valueError != null,
                            supportingText = valueError?.let { msg -> { Text(msg) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )

                        Column(
                            modifier = Modifier.weight(0.9f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Unit",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalPlum
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("cm", "in").forEach { option ->
                                    val isSelected = unit == option
                                    Button(
                                        onClick = { unit = option },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) RoyalPlum else LavenderTint,
                                            contentColor = if (isSelected) CreamWhite else RoyalPlum
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(0.dp)
                                    ) {
                                        Text(option, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    // Date field
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = {
                            dateText = it
                            dateError = null
                        },
                        label = { Text("Date * (YYYY-MM-DD)") },
                        singleLine = true,
                        isError = dateError != null,
                        supportingText = dateError?.let { msg -> { Text(msg) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    // Notes field
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (Optional)") },
                        placeholder = { Text("e.g. Measured over light cotton shirt") },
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
                    text = if (existingMeasurement == null) "Save Measurement" else "Update Measurement",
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
