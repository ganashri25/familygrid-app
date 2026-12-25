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
import androidx.compose.ui.unit.dp
import com.familygrid.app.R
import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.SizeNoteEntity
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

private val fitPreferenceOptions = listOf(
    "True to size",
    "Size up",
    "Size down",
    "Relaxed fit",
    "Slim fit"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SizeNotesScreen(
    notes: List<SizeNoteEntity> = emptyList(),
    familyMembers: List<FamilyMemberEntity> = emptyList(),
    brands: List<BrandEntity> = emptyList(),
    onSaveNote: (SizeNoteEntity) -> Unit = {},
    onDeleteNote: (SizeNoteEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFitFilter by remember { mutableStateOf("All") }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<SizeNoteEntity?>(null) }
    var noteToDelete by remember { mutableStateOf<SizeNoteEntity?>(null) }

    val filteredNotes = remember(notes, searchQuery, selectedFitFilter) {
        val q = searchQuery.trim()
        notes.filter { note ->
            val matchesFit = selectedFitFilter == "All" ||
                note.fitPreference.equals(selectedFitFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                note.title.contains(q, ignoreCase = true) ||
                note.content.contains(q, ignoreCase = true) ||
                note.memberName.contains(q, ignoreCase = true) ||
                note.brandName.contains(q, ignoreCase = true) ||
                note.fitPreference.contains(q, ignoreCase = true)
            matchesFit && matchesQuery
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search + Add Note row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search notes, brands, members…") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Search notes",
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
                        editingNote = null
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
                        contentDescription = "Add Note",
                        tint = CreamWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Fit preference filter chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (listOf("All") + fitPreferenceOptions).forEach { pref ->
                    FilterChip(
                        selected = selectedFitFilter == pref,
                        onClick = { selectedFitFilter = pref },
                        label = { Text(pref, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SoftLavender,
                            selectedLabelColor = RoyalPlum
                        )
                    )
                }
            }

            Text(
                text = "${filteredNotes.size} note${if (filteredNotes.size == 1) "" else "s"} saved",
                style = MaterialTheme.typography.labelLarge,
                color = PlumMuted
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (notes.isEmpty()) {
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
                                    text = "No size notes yet",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = RoyalPlum
                                )
                                Text(
                                    text = "Save fitting preferences like \"Size up in Zara jackets\" or \"Prefers relaxed cotton tops.\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlumMuted
                                )
                                Button(
                                    onClick = {
                                        editingNote = null
                                        showAddEditDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalPlum,
                                        contentColor = CreamWhite
                                    )
                                ) {
                                    Text("Add First Note")
                                }
                            }
                        }
                    }
                } else if (filteredNotes.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamCard)
                        ) {
                            Text(
                                text = "No size notes match your search or filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlumMuted,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredNotes, key = { it.id }) { note ->
                        SizeNoteCard(
                            note = note,
                            onEdit = {
                                editingNote = note
                                showAddEditDialog = true
                            },
                            onDelete = { noteToDelete = note }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditSizeNoteDialog(
            initialNote = editingNote,
            familyMembers = familyMembers,
            brands = brands,
            onDismiss = { showAddEditDialog = false },
            onSave = { entity ->
                onSaveNote(entity)
                showAddEditDialog = false
            }
        )
    }

    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            containerColor = CreamWhite,
            titleContentColor = RoyalPlum,
            textContentColor = PlumMuted,
            title = { Text("Delete Size Note?") },
            text = {
                Text("Remove \"${note.title}\" from your saved size notes?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNote(note)
                        noteToDelete = null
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
                    onClick = { noteToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SizeNoteCard(
    note: SizeNoteEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val meta = buildList {
        if (note.memberName.isNotBlank()) add(note.memberName)
        if (note.brandName.isNotBlank()) add(note.brandName)
    }.joinToString(" · ")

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
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalPlum
                    )
                    if (meta.isNotBlank()) {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelMedium,
                            color = PlumMuted
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SageTint)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = note.fitPreference,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = RoyalPlum
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LavenderTint.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalPlum
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Updated ${note.updatedDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = PlumMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_edit),
                            contentDescription = "Edit note",
                            tint = RoyalPlum,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = PeachTint.copy(alpha = 0.6f),
                            contentColor = RoyalPlum
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_delete),
                            contentDescription = "Delete note",
                            tint = RoyalPlum,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditSizeNoteDialog(
    initialNote: SizeNoteEntity?,
    familyMembers: List<FamilyMemberEntity>,
    brands: List<BrandEntity>,
    onDismiss: () -> Unit,
    onSave: (SizeNoteEntity) -> Unit
) {
    val today = remember { LocalDate.now().toString() }

    var title by remember(initialNote) { mutableStateOf(initialNote?.title.orEmpty()) }
    var memberName by remember(initialNote) { mutableStateOf(initialNote?.memberName.orEmpty()) }
    var brandName by remember(initialNote) { mutableStateOf(initialNote?.brandName.orEmpty()) }
    var fitPreference by remember(initialNote) {
        mutableStateOf(initialNote?.fitPreference ?: fitPreferenceOptions.first())
    }
    var content by remember(initialNote) { mutableStateOf(initialNote?.content.orEmpty()) }

    var titleError by remember { mutableStateOf<String?>(null) }
    var contentError by remember { mutableStateOf<String?>(null) }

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
                text = if (initialNote == null) "Add Size Note" else "Edit Size Note",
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
                    label = { Text("Note Title *") },
                    placeholder = { Text("e.g. Zara winter jackets") },
                    singleLine = true,
                    isError = titleError != null,
                    supportingText = titleError?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = memberName,
                    onValueChange = { memberName = it },
                    label = { Text("Family Member (Optional)") },
                    singleLine = true,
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
                                onClick = { memberName = member.name },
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
                    onValueChange = { brandName = it },
                    label = { Text("Brand (Optional)") },
                    singleLine = true,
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
                                onClick = { brandName = brand.name },
                                label = { Text(brand.name, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftLavender,
                                    selectedLabelColor = RoyalPlum
                                )
                            )
                        }
                    }
                }

                Text("Fitting Preference", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fitPreferenceOptions.forEach { option ->
                        FilterChip(
                            selected = fitPreference == option,
                            onClick = { fitPreference = option },
                            label = { Text(option, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftLavender,
                                selectedLabelColor = RoyalPlum
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = content,
                    onValueChange = {
                        content = it
                        contentError = null
                    },
                    label = { Text("Fitting / Size Note *") },
                    placeholder = { Text("e.g. Sleeves run slightly long; medium fits best over sweaters.") },
                    minLines = 3,
                    maxLines = 5,
                    isError = contentError != null,
                    supportingText = contentError?.let { msg -> { Text(msg) } },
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
                    val trimmedContent = content.trim()
                    var valid = true
                    if (trimmedTitle.isEmpty()) {
                        titleError = "Title is required."
                        valid = false
                    }
                    if (trimmedContent.isEmpty()) {
                        contentError = "Note content is required."
                        valid = false
                    }
                    if (!valid) return@Button

                    onSave(
                        SizeNoteEntity(
                            id = initialNote?.id ?: 0,
                            title = trimmedTitle,
                            memberName = memberName.trim(),
                            brandName = brandName.trim(),
                            fitPreference = fitPreference,
                            content = trimmedContent,
                            updatedDate = today
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalPlum,
                    contentColor = CreamWhite
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (initialNote == null) "Save" else "Update")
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
