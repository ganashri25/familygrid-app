package com.familygrid.app.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.ui.components.MemberPhotoAvatar
import com.familygrid.app.ui.components.memberAccentColor
import com.familygrid.app.ui.components.memberAccentPalette
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SoftLavender

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddFamilyMemberScreen(
    existingMember: FamilyMemberEntity? = null,
    onSave: (FamilyMemberEntity) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var name by remember(existingMember) { mutableStateOf(existingMember?.name.orEmpty()) }
    var relationship by remember(existingMember) {
        mutableStateOf(existingMember?.relationship.orEmpty())
    }
    var ageText by remember(existingMember) {
        mutableStateOf(existingMember?.age?.toString().orEmpty())
    }
    var selectedGender by remember(existingMember) {
        mutableStateOf(existingMember?.gender)
    }
    var photoUri by remember(existingMember) {
        mutableStateOf(existingMember?.photoUri)
    }
    var savedSizesCsv by remember(existingMember) {
        mutableStateOf(existingMember?.savedSizesCsv.orEmpty())
    }
    var notes by remember(existingMember) {
        mutableStateOf(existingMember?.notes.orEmpty())
    }
    var accentIndex by remember(existingMember) {
        mutableIntStateOf(existingMember?.accentColorIndex ?: 0)
    }

    var nameError by remember { mutableStateOf<String?>(null) }
    var relationshipError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Best effort; still display the picked URI in this session.
            }
            photoUri = uri.toString()
        }
    }

    val relationshipSuggestions = listOf("Mom", "Dad", "Son", "Daughter", "Sibling", "Grandparent")
    val genderOptions = listOf("Female", "Male", "Non-binary", "Prefer not to say")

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

    val previewInitials = name.trim()
        .split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "FG" }

    fun validateAndSave() {
        val trimmedName = name.trim()
        val trimmedRel = relationship.trim()
        val trimmedAge = ageText.trim()

        var valid = true
        if (trimmedName.isEmpty()) {
            nameError = "Name is required."
            valid = false
        } else {
            nameError = null
        }

        if (trimmedRel.isEmpty()) {
            relationshipError = "Relationship is required."
            valid = false
        } else {
            relationshipError = null
        }

        val parsedAge: Int? = if (trimmedAge.isEmpty()) {
            ageError = null
            null
        } else {
            val number = trimmedAge.toIntOrNull()
            if (number == null || number !in 0..120) {
                ageError = "Enter a valid age (0–120)."
                valid = false
                null
            } else {
                ageError = null
                number
            }
        }

        if (!valid) return

        val entity = FamilyMemberEntity(
            id = existingMember?.id ?: 0,
            name = trimmedName,
            relationship = trimmedRel,
            age = parsedAge,
            gender = selectedGender,
            photoUri = photoUri,
            notes = notes.trim(),
            savedSizesCsv = savedSizesCsv.trim(),
            accentColorIndex = accentIndex
        )
        onSave(entity)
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
            // Profile photo picker card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CreamCard)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MemberPhotoAvatar(
                        initials = previewInitials,
                        photoUri = photoUri,
                        accentColor = memberAccentColor(accentIndex),
                        size = 88.dp,
                        modifier = Modifier.clickable {
                            photoPickerLauncher.launch(arrayOf("image/*"))
                        }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { photoPickerLauncher.launch(arrayOf("image/*")) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum)
                        ) {
                            Text(if (photoUri == null) "Choose Photo" else "Change Photo")
                        }
                        if (photoUri != null) {
                            TextButton(
                                onClick = { photoUri = null },
                                colors = ButtonDefaults.textButtonColors(contentColor = PlumMuted)
                            ) {
                                Text("Remove")
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Badge color:",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlumMuted
                        )
                        memberAccentPalette.forEachIndexed { index, color ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (accentIndex == index) 3.dp else 1.dp,
                                        color = if (accentIndex == index) RoyalPlum else CreamWhite,
                                        shape = CircleShape
                                    )
                                    .clickable { accentIndex = index }
                            )
                        }
                    }
                }
            }

            // Form fields card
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
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (nameError != null) nameError = null
                        },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = nameError?.let { msg -> { Text(msg) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    OutlinedTextField(
                        value = relationship,
                        onValueChange = {
                            relationship = it
                            if (relationshipError != null) relationshipError = null
                        },
                        label = { Text("Relationship *") },
                        placeholder = { Text("e.g. Mom, Dad, Son, Daughter") },
                        singleLine = true,
                        isError = relationshipError != null,
                        supportingText = relationshipError?.let { msg -> { Text(msg) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        relationshipSuggestions.forEach { suggestion ->
                            FilterChip(
                                selected = relationship.equals(suggestion, ignoreCase = true),
                                onClick = {
                                    relationship = suggestion
                                    relationshipError = null
                                },
                                label = { Text(suggestion, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftLavender,
                                    selectedLabelColor = RoyalPlum
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { input ->
                            ageText = input.filter { it.isDigit() }
                            if (ageError != null) ageError = null
                        },
                        label = { Text("Age") },
                        placeholder = { Text("e.g. 28") },
                        singleLine = true,
                        isError = ageError != null,
                        supportingText = ageError?.let { msg -> { Text(msg) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    Text(
                        text = "Gender (Optional)",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPlum
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        genderOptions.forEach { option ->
                            val isSelected = selectedGender == option
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedGender = if (isSelected) null else option
                                },
                                label = { Text(option, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftLavender,
                                    selectedLabelColor = RoyalPlum
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = savedSizesCsv,
                        onValueChange = { savedSizesCsv = it },
                        label = { Text("Saved Brand Sizes (Optional)") },
                        placeholder = { Text("Zara: M, Nike: UK 8") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (Optional)") },
                        placeholder = { Text("Fit preferences, favorite colors, etc.") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                }
            }

            // Action Buttons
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
                    text = if (existingMember == null) "Save Member" else "Update Member",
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
