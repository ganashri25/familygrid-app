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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.familygrid.app.data.local.MeasurementEntity
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PeachTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SageGreen
import com.familygrid.app.ui.theme.SageTint
import com.familygrid.app.ui.theme.SoftLavender
import java.util.Locale

private fun convertMeasurement(valueStr: String, fromUnit: String, toUnit: String): Double? {
    val raw = valueStr.toDoubleOrNull() ?: return null
    return when {
        fromUnit.equals(toUnit, ignoreCase = true) -> raw
        fromUnit.equals("cm", ignoreCase = true) && toUnit.equals("in", ignoreCase = true) -> raw / 2.54
        fromUnit.equals("in", ignoreCase = true) && toUnit.equals("cm", ignoreCase = true) -> raw * 2.54
        else -> raw
    }
}

private fun fmtNum(v: Double): String =
    String.format(Locale.US, "%.1f", v).removeSuffix(".0")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeasurementHistoryScreen(
    measurements: List<MeasurementEntity>,
    onEditMeasurement: (MeasurementEntity) -> Unit,
    onDeleteMeasurement: (MeasurementEntity) -> Unit,
    onAddMeasurement: () -> Unit,
    modifier: Modifier = Modifier
) {
    var displayUnit by remember { mutableStateOf("cm") }
    var selectedType by remember { mutableStateOf("All") }
    var recordToDelete by remember { mutableStateOf<MeasurementEntity?>(null) }

    val availableTypes = remember(measurements) {
        listOf("All") + measurements.map { it.measurementType }.distinct().sorted()
    }

    val filteredRecords = remember(measurements, selectedType) {
        val list = if (selectedType == "All") {
            measurements
        } else {
            measurements.filter { it.measurementType == selectedType }
        }
        list.sortedByDescending { it.date }
    }

    // Comparison pair: latest vs previous within the current filter (same measurementType)
    val comparisonData = remember(filteredRecords, displayUnit) {
        val grouped = filteredRecords.groupBy { "${it.memberId}-${it.measurementType}" }
        val pair = grouped.values.firstOrNull { it.size >= 2 }
        if (pair != null) {
            val latest = pair[0]
            val previous = pair[1]
            val latestVal = convertMeasurement(latest.value, latest.unit, displayUnit)
            val prevVal = convertMeasurement(previous.value, previous.unit, displayUnit)
            if (latestVal != null && prevVal != null) {
                Triple(latest, previous, latestVal - prevVal)
            } else {
                null
            }
        } else {
            null
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Compare previous measurements over time and convert between cm and inches.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumMuted
                )
            }

            // Unit toggle bar
            item {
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
                        listOf("cm" to "Centimeters (cm)", "in" to "Inches (in)").forEach { (code, label) ->
                            val selected = displayUnit == code
                            Button(
                                onClick = { displayUnit = code },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) RoyalPlum else LavenderTint,
                                    contentColor = if (selected) CreamWhite else RoyalPlum
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp)
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Measurement Type filter chips
            if (availableTypes.size > 1) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableTypes.forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftLavender,
                                    selectedLabelColor = RoyalPlum
                                )
                            )
                        }
                    }
                }
            }

            // Comparison highlight card
            comparisonData?.let { (latest, previous, delta) ->
                item {
                    val latestConverted = convertMeasurement(latest.value, latest.unit, displayUnit) ?: 0.0
                    val prevConverted = convertMeasurement(previous.value, previous.unit, displayUnit) ?: 0.0
                    val deltaSign = when {
                        delta > 0.05 -> "+"
                        else -> ""
                    }
                    val deltaBadgeColor = when {
                        kotlin.math.abs(delta) < 0.05 -> SoftLavender
                        delta > 0 -> SageGreen
                        else -> CoralPeach
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalPlum)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Comparison · ${latest.memberName.ifBlank { "Member" }} (${latest.measurementType})",
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftLavender
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${fmtNum(latestConverted)} $displayUnit",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = CreamWhite
                                    )
                                    Text(
                                        text = "Previous: ${fmtNum(prevConverted)} $displayUnit (${previous.date})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SoftLavender
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(deltaBadgeColor)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "$deltaSign${fmtNum(delta)} $displayUnit",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RoyalPlum
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filteredRecords.isEmpty()) {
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
                                text = "No measurement history yet",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = RoyalPlum
                            )
                            Text(
                                text = "Add measurement records to start tracking changes over time.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlumMuted
                            )
                            Button(
                                onClick = onAddMeasurement,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalPlum,
                                    contentColor = CreamWhite
                                )
                            ) {
                                Text("Add Measurement")
                            }
                        }
                    }
                }
            } else {
                items(filteredRecords, key = { it.id }) { record ->
                    val converted = convertMeasurement(record.value, record.unit, displayUnit)
                    val displayStr = if (converted != null) {
                        "${fmtNum(converted)} $displayUnit"
                    } else {
                        "${record.value} ${record.unit}"
                    }
                    val origStr = if (!record.unit.equals(displayUnit, ignoreCase = true)) {
                        " (saved: ${record.value} ${record.unit})"
                    } else {
                        ""
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamCard)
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
                                        text = "${record.memberName.ifBlank { "Member" }} · ${record.measurementType}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RoyalPlum
                                    )
                                    Text(
                                        text = "${record.date}$origStr",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PlumMuted
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SageTint)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = displayStr,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RoyalPlum
                                    )
                                }
                            }

                            if (record.notes.isNotBlank()) {
                                Text(
                                    text = record.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlumMuted
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onEditMeasurement(record) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum)
                                ) {
                                    Text("Edit")
                                }
                                OutlinedButton(
                                    onClick = { recordToDelete = record },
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
                        "${record.memberName.ifBlank { "this member" }} dated ${record.date}?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMeasurement(record)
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
