package com.familygrid.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.familygrid.app.R
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.MeasurementReminderEntity
import com.familygrid.app.notifications.ReminderNotificationHelper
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun MeasurementRemindersScreen(
    reminders: List<MeasurementReminderEntity> = emptyList(),
    familyMembers: List<FamilyMemberEntity> = emptyList(),
    onSaveReminder: (MeasurementReminderEntity) -> Unit = {},
    onToggleComplete: (MeasurementReminderEntity) -> Unit = {},
    onDeleteReminder: (MeasurementReminderEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<MeasurementReminderEntity?>(null) }
    var reminderToDelete by remember { mutableStateOf<MeasurementReminderEntity?>(null) }

    val activeCount = remember(reminders) { reminders.count { !it.isCompleted } }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Permission prompt on Android 13+ if disabled
            if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PeachTint)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = "Enable Notifications",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = RoyalPlum
                            )
                            Text(
                                text = "Allow notifications so measurement reminders alert you on time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalPlum
                            )
                        }
                        Button(
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalPlum,
                                contentColor = CreamWhite
                            )
                        ) {
                            Text("Allow", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Summary + Add button header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$activeCount active reminder${if (activeCount == 1) "" else "s"}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoyalPlum
                    )
                    Text(
                        text = "${reminders.size - activeCount} completed",
                        style = MaterialTheme.typography.labelMedium,
                        color = PlumMuted
                    )
                }
                Button(
                    onClick = {
                        editingReminder = null
                        showAddEditDialog = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalPlum,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = "Add Reminder",
                        tint = CreamWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Reminder", style = MaterialTheme.typography.labelLarge)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (reminders.isEmpty()) {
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
                                    text = "No measurement reminders yet",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = RoyalPlum
                                )
                                Text(
                                    text = "Schedule a notification reminder to re-measure growing kids or refresh seasonal sizes.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlumMuted
                                )
                                Button(
                                    onClick = {
                                        editingReminder = null
                                        showAddEditDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalPlum,
                                        contentColor = CreamWhite
                                    )
                                ) {
                                    Text("Create Reminder")
                                }
                            }
                        }
                    }
                } else {
                    items(reminders, key = { it.id }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            onToggleComplete = { onToggleComplete(reminder) },
                            onEdit = {
                                editingReminder = reminder
                                showAddEditDialog = true
                            },
                            onDelete = { reminderToDelete = reminder }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditReminderDialog(
            initialReminder = editingReminder,
            familyMembers = familyMembers,
            onDismiss = { showAddEditDialog = false },
            onSave = { entity ->
                if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                onSaveReminder(entity)
                showAddEditDialog = false
            }
        )
    }

    reminderToDelete?.let { reminder ->
        AlertDialog(
            onDismissRequest = { reminderToDelete = null },
            containerColor = CreamWhite,
            titleContentColor = RoyalPlum,
            textContentColor = PlumMuted,
            title = { Text("Delete Reminder?") },
            text = {
                Text("Remove the reminder for ${reminder.memberName} scheduled on ${reminder.date} at ${reminder.time}?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteReminder(reminder)
                        reminderToDelete = null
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
                    onClick = { reminderToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ReminderCard(
    reminder: MeasurementReminderEntity,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (reminder.isCompleted) SageTint.copy(alpha = 0.7f) else CreamCard
        ),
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
                verticalAlignment = Alignment.Top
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
                            .background(if (reminder.isCompleted) SageGreen else SoftLavender),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (reminder.isCompleted) R.drawable.ic_check else R.drawable.ic_calendar
                            ),
                            contentDescription = null,
                            tint = RoyalPlum,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = reminder.memberName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (reminder.isCompleted) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                }
                            ),
                            color = RoyalPlum
                        )
                        Text(
                            text = "${reminder.date} · ${reminder.time}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlumMuted
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (reminder.isCompleted) SageGreen else LavenderTint)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (reminder.isCompleted) "Done" else "Scheduled",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = RoyalPlum
                    )
                }
            }

            Text(
                text = reminder.message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (reminder.isCompleted) PlumMuted else RoyalPlum
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleComplete,
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (reminder.isCompleted) SoftLavender else RoyalPlum,
                        contentColor = if (reminder.isCompleted) RoyalPlum else CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (reminder.isCompleted) "Undo" else "Complete",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text("Edit", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PeachTint.copy(alpha = 0.6f),
                        contentColor = RoyalPlum
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text("Delete", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditReminderDialog(
    initialReminder: MeasurementReminderEntity?,
    familyMembers: List<FamilyMemberEntity>,
    onDismiss: () -> Unit,
    onSave: (MeasurementReminderEntity) -> Unit
) {
    val defaultDate = remember { LocalDate.now().plusDays(1).toString() }
    val defaultTime = remember {
        LocalTime.of(10, 0).format(DateTimeFormatter.ofPattern("HH:mm"))
    }

    var memberName by remember(initialReminder) {
        mutableStateOf(
            initialReminder?.memberName ?: familyMembers.firstOrNull()?.name.orEmpty()
        )
    }
    var date by remember(initialReminder) {
        mutableStateOf(initialReminder?.date ?: defaultDate)
    }
    var time by remember(initialReminder) {
        mutableStateOf(initialReminder?.time ?: defaultTime)
    }
    var message by remember(initialReminder) {
        mutableStateOf(initialReminder?.message.orEmpty())
    }

    var memberError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var messageError by remember { mutableStateOf<String?>(null) }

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
                text = if (initialReminder == null) "Add Reminder" else "Edit Reminder",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        familyMembers.forEach { m ->
                            FilterChip(
                                selected = memberName.equals(m.name, ignoreCase = true),
                                onClick = {
                                    memberName = m.name
                                    memberError = null
                                },
                                label = { Text(m.name, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPlum,
                                    selectedLabelColor = CreamWhite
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
                        value = date,
                        onValueChange = {
                            date = it
                            dateError = null
                        },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        isError = dateError != null,
                        supportingText = dateError?.let { msg -> { Text(msg) } },
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = {
                            time = it
                            timeError = null
                        },
                        label = { Text("Time (HH:mm)") },
                        singleLine = true,
                        isError = timeError != null,
                        supportingText = timeError?.let { msg -> { Text(msg) } },
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        message = it
                        messageError = null
                    },
                    label = { Text("Reminder Message *") },
                    placeholder = { Text("e.g. Measure height & shoe size for school") },
                    minLines = 2,
                    maxLines = 4,
                    isError = messageError != null,
                    supportingText = messageError?.let { msg -> { Text(msg) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedMember = memberName.trim()
                    val trimmedDate = date.trim()
                    val trimmedTime = time.trim()
                    val trimmedMessage = message.trim()

                    var valid = true
                    if (trimmedMember.isEmpty()) {
                        memberError = "Required"
                        valid = false
                    }
                    try {
                        LocalDate.parse(trimmedDate)
                    } catch (_: Exception) {
                        dateError = "Use YYYY-MM-DD"
                        valid = false
                    }
                    try {
                        LocalTime.parse(trimmedTime)
                    } catch (_: Exception) {
                        timeError = "Use HH:mm"
                        valid = false
                    }
                    if (trimmedMessage.isEmpty()) {
                        messageError = "Required"
                        valid = false
                    }
                    if (!valid) return@Button

                    onSave(
                        MeasurementReminderEntity(
                            id = initialReminder?.id ?: 0,
                            memberName = trimmedMember,
                            message = trimmedMessage,
                            date = trimmedDate,
                            time = trimmedTime,
                            isCompleted = initialReminder?.isCompleted ?: false
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalPlum,
                    contentColor = CreamWhite
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (initialReminder == null) "Schedule" else "Update")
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
