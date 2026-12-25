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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.familygrid.app.R
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.MeasurementEntity
import com.familygrid.app.data.local.PurchaseEntity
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
import com.familygrid.app.ui.theme.SageGreen
import com.familygrid.app.ui.theme.SageTint
import com.familygrid.app.ui.theme.SoftLavender

private data class ProfileMeasurement(
    val label: String,
    val value: String
)

private data class ProfilePurchase(
    val itemName: String,
    val brand: String,
    val size: String,
    val date: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyMemberProfileScreen(
    member: FamilyMemberEntity,
    measurements: List<MeasurementEntity> = emptyList(),
    purchases: List<PurchaseEntity> = emptyList(),
    onEditProfile: (FamilyMemberEntity) -> Unit,
    onDeleteMember: (FamilyMemberEntity) -> Unit,
    onOpenMeasurements: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val accent = memberAccentColor(member.accentColorIndex)
    val brandSizes = member.savedSizesList()

    val bodyMeasurements = remember(measurements) {
        measurements.take(4).map {
            ProfileMeasurement(it.measurementType, "${it.value} ${it.unit}")
        }
    }

    val shoppingHistory = remember(purchases) {
        purchases.map {
            ProfilePurchase(it.itemName, it.brandName, "Size ${it.size}", it.date)
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Profile Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(RoyalPlum)
            ) {
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 36.dp, y = (-36).dp)
                        .clip(CircleShape)
                        .background(SoftLavender.copy(alpha = 0.24f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MemberPhotoAvatar(
                            initials = member.initials(),
                            photoUri = member.photoUri,
                            accentColor = accent,
                            size = 76.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CreamWhite
                            )
                            Text(
                                text = member.relationship,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SoftLavender
                            )
                        }
                    }

                    // Personal details pill row
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileHeaderPill(text = "Relationship: ${member.relationship}")
                        member.age?.let { ProfileHeaderPill(text = "Age: $it") }
                        member.gender?.takeIf { it.isNotBlank() }?.let {
                            ProfileHeaderPill(text = it)
                        }
                    }
                }
            }

            // Edit Profile & Delete Member action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onEditProfile(member) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalPlum,
                        contentColor = CreamWhite
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        contentDescription = "Edit Profile",
                        tint = CreamWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Profile", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PeachTint,
                        contentColor = RoyalPlum
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete),
                        contentDescription = "Delete Member",
                        tint = RoyalPlum,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete Member", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Body Measurements Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SageTint)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ruler),
                                contentDescription = "Measurements",
                                tint = RoyalPlum,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Body Measurements",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = RoyalPlum
                            )
                        }
                        TextButton(
                            onClick = onOpenMeasurements,
                            colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
                        ) {
                            Text("Manage")
                        }
                    }

                    if (bodyMeasurements.isEmpty()) {
                        Text(
                            text = "No body measurements saved for ${member.name} yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            bodyMeasurements.forEach { metric ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CreamWhite)
                                        .padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = metric.value,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RoyalPlum
                                    )
                                    Text(
                                        text = metric.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PlumMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Brand Sizes Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = LavenderTint)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_tag),
                            contentDescription = "Brand Sizes",
                            tint = RoyalPlum,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Brand Sizes",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalPlum
                        )
                    }

                    if (brandSizes.isEmpty()) {
                        Text(
                            text = "No brand sizes saved yet. Tap Edit Profile to add some.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            brandSizes.forEach { size ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(CreamWhite)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = size,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = RoyalPlum
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Shopping History Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CreamCard)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_shopping_bag),
                            contentDescription = "Shopping History",
                            tint = RoyalPlum,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Shopping History",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalPlum
                        )
                    }

                    if (shoppingHistory.isEmpty()) {
                        Text(
                            text = "No purchases logged for ${member.name} yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted
                        )
                    } else {
                        shoppingHistory.forEach { purchase ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CreamWhite)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = purchase.itemName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalPlum
                                    )
                                    Text(
                                        text = "${purchase.brand} · ${purchase.date}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PlumMuted
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(SageGreen.copy(alpha = 0.45f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = purchase.size,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = RoyalPlum
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Notes Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CreamCard)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Notes",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalPlum
                    )
                    Text(
                        text = if (member.notes.isNotBlank()) {
                            member.notes
                        } else {
                            "No personal fit notes added yet."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlumMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showDeleteDialog) {
        val sizeCount = brandSizes.size
        val hasNotes = member.notes.isNotBlank()
        val impactSummary = buildList {
            if (sizeCount > 0) add("$sizeCount saved brand size${if (sizeCount == 1) "" else "s"}")
            add("all linked body measurements")
            if (hasNotes) add("personal notes")
        }.joinToString(", ")

        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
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
                        showDeleteDialog = false
                        onDeleteMember(member)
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
                    onClick = { showDeleteDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = RoyalPlum)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileHeaderPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(CreamWhite.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = CreamWhite
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FamilyMemberProfileScreenPreview() {
    FamilygridTheme(darkTheme = false) {
        FamilyMemberProfileScreen(
            member = FamilyMemberEntity(
                id = 1,
                name = "Maya",
                relationship = "Mom",
                age = 34,
                gender = "Female",
                notes = "Prefers relaxed cotton tops and mid-rise jeans.",
                savedSizesCsv = "Zara: M, Levi's: 28, Mango: M",
                accentColorIndex = 0
            ),
            onEditProfile = {},
            onDeleteMember = {}
        )
    }
}
