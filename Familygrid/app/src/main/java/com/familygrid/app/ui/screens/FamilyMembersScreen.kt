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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.familygrid.app.R
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.ui.components.MemberPhotoAvatar
import com.familygrid.app.ui.components.memberAccentColor
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.FamilygridTheme
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PeachTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SoftLavender

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyMembersScreen(
    members: List<FamilyMemberEntity> = emptyList(),
    onAddMember: () -> Unit = {},
    onViewProfile: (FamilyMemberEntity) -> Unit = {},
    onEditMember: (FamilyMemberEntity) -> Unit = {},
    onDeleteMember: (FamilyMemberEntity) -> Unit = {},
    onOpenMeasurements: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var viewingMember by remember { mutableStateOf<FamilyMemberEntity?>(null) }
    var deletingMember by remember { mutableStateOf<FamilyMemberEntity?>(null) }

    val filteredMembers = remember(searchQuery, members) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            members
        } else {
            members.filter { member ->
                member.name.contains(q, ignoreCase = true) ||
                    member.relationship.contains(q, ignoreCase = true) ||
                    (member.gender?.contains(q, ignoreCase = true) == true) ||
                    member.notes.contains(q, ignoreCase = true) ||
                    member.savedSizesList().any { it.contains(q, ignoreCase = true) }
            }
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search + Add header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search members or sizes…") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Search",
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
                    onClick = onAddMember,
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
                        contentDescription = "Add Member",
                        tint = CreamWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add", style = MaterialTheme.typography.labelLarge)
                }
            }

            Text(
                text = "${filteredMembers.size} family member${if (filteredMembers.size == 1) "" else "s"} saved",
                style = MaterialTheme.typography.labelLarge,
                color = PlumMuted
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (members.isEmpty()) {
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
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "No family members yet",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = RoyalPlum
                                )
                                Text(
                                    text = "Tap below to add your first family member and save their details in Familygrid.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PlumMuted
                                )
                                Button(
                                    onClick = onAddMember,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalPlum,
                                        contentColor = CreamWhite
                                    )
                                ) {
                                    Text("Add First Member")
                                }
                            }
                        }
                    }
                } else if (filteredMembers.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamCard)
                        ) {
                            Text(
                                text = "No family members match \"$searchQuery\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlumMuted,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredMembers, key = { it.id }) { member ->
                        FamilyMemberCard(
                            member = member,
                            onViewProfile = { onViewProfile(member) },
                            onEdit = { onEditMember(member) },
                            onDelete = { deletingMember = member }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    // View Profile Dialog
    viewingMember?.let { member ->
        val accent = memberAccentColor(member.accentColorIndex)
        val detailsLine = buildList {
            add(member.relationship)
            member.age?.let { add("Age $it") }
            member.gender?.takeIf { it.isNotBlank() }?.let { add(it) }
        }.joinToString(" · ")

        AlertDialog(
            onDismissRequest = { viewingMember = null },
            containerColor = CreamWhite,
            titleContentColor = RoyalPlum,
            textContentColor = PlumMuted,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MemberPhotoAvatar(
                        initials = member.initials(),
                        photoUri = member.photoUri,
                        accentColor = accent,
                        size = 52.dp
                    )
                    Column {
                        Text(member.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            detailsLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Saved Brand Sizes",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPlum
                    )
                    val sizes = member.savedSizesList()
                    if (sizes.isEmpty()) {
                        Text(
                            text = "No saved sizes yet.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sizes.forEach { size ->
                                SizeChip(text = size, color = accent.copy(alpha = 0.45f))
                            }
                        }
                    }

                    if (member.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Notes",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalPlum
                        )
                        Text(
                            text = member.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewingMember = null
                        onOpenMeasurements()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalPlum,
                        contentColor = CreamWhite
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("View Measurements")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewingMember = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
                ) {
                    Text("Close")
                }
            }
        )
    }

    // Delete Confirmation Dialog
    deletingMember?.let { member ->
        val sizeCount = member.savedSizesList().size
        val hasNotes = member.notes.isNotBlank()
        val impactSummary = buildList {
            if (sizeCount > 0) add("$sizeCount saved brand size${if (sizeCount == 1) "" else "s"}")
            add("all linked body measurements")
            if (hasNotes) add("personal notes")
        }.joinToString(", ")

        AlertDialog(
            onDismissRequest = { deletingMember = null },
            containerColor = CreamWhite,
            titleContentColor = RoyalPlum,
            textContentColor = PlumMuted,
            title = { Text("Delete ${member.name}?") },
            text = {
                Text(
                    "Deleting ${member.name} will permanently remove their profile along with $impactSummary. This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMember(member)
                        deletingMember = null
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
                    onClick = { deletingMember = null },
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
private fun FamilyMemberCard(
    member: FamilyMemberEntity,
    onViewProfile: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = memberAccentColor(member.accentColorIndex)
    val sizes = member.savedSizesList()
    val subtitle = buildList {
        add(member.relationship)
        member.age?.let { add("Age $it") }
        member.gender?.takeIf { it.isNotBlank() }?.let { add(it) }
    }.joinToString(" · ")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CreamCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MemberPhotoAvatar(
                    initials = member.initials(),
                    photoUri = member.photoUri,
                    accentColor = accent,
                    size = 56.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalPlum,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlumMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.4f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${sizes.size} sizes",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = RoyalPlum
                    )
                }
            }

            if (sizes.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sizes.forEach { size ->
                        SizeChip(text = size, color = LavenderTint)
                    }
                }
            }

            if (member.notes.isNotBlank()) {
                Text(
                    text = member.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onViewProfile,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = RoyalPlum,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("View Profile", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPlum),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        contentDescription = "Edit ${member.name}",
                        tint = RoyalPlum,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PeachTint.copy(alpha = 0.6f),
                        contentColor = RoyalPlum
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete),
                        contentDescription = "Delete ${member.name}",
                        tint = RoyalPlum,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun SizeChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = RoyalPlum
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FamilyMembersScreenPreview() {
    FamilygridTheme(darkTheme = false) {
        FamilyMembersScreen(
            members = listOf(
                FamilyMemberEntity(
                    id = 1,
                    name = "Maya",
                    relationship = "Mom",
                    age = 34,
                    gender = "Female",
                    notes = "Prefers relaxed cotton tops.",
                    savedSizesCsv = "Zara: M, Levi's: 28",
                    accentColorIndex = 0
                )
            )
        )
    }
}
