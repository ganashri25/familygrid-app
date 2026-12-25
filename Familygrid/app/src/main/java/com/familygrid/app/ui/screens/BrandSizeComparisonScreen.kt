package com.familygrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.data.local.BrandSizeEntity
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SoftLavender

private val comparisonBaseCategories = listOf(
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
fun BrandSizeComparisonScreen(
    familyMembers: List<FamilyMemberEntity> = emptyList(),
    brands: List<BrandEntity> = emptyList(),
    brandSizes: List<BrandSizeEntity> = emptyList(),
    onOpenBrandSizes: () -> Unit = {},
    onAddMemberFirst: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    var selectedMemberId by remember(familyMembers) {
        mutableIntStateOf(familyMembers.firstOrNull()?.id ?: -1)
    }

    val selectedMember = familyMembers.firstOrNull { it.id == selectedMemberId }

    // Only real saved sizes belonging to the selected family member
    val memberSizes = remember(brandSizes, selectedMemberId) {
        brandSizes.filter { it.memberId == selectedMemberId }
    }

    // Brands that actually have saved sizes for this member (or all tracked brands as columns with "—")
    val comparedBrands = remember(brands, memberSizes) {
        val brandIdsWithData = memberSizes.map { it.brandId }.toSet()
        val withData = brands.filter { it.id in brandIdsWithData }
        withData.ifEmpty { brands }
    }

    // Lookup map: (brandId, categoryLower) -> exact saved sizeLabel
    val sizeLookup = remember(memberSizes) {
        memberSizes.associate { (it.brandId to it.category.lowercase()) to it.sizeLabel }
    }

    val categories = remember(memberSizes) {
        val extra = memberSizes.map { it.category }
            .filter { c -> comparisonBaseCategories.none { it.equals(c, ignoreCase = true) } }
            .distinct()
            .sorted()
        comparisonBaseCategories + extra
    }

    Surface(modifier = modifier.fillMaxSize(), color = CreamWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(verticalScroll)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Compare real saved clothing sizes across brands for any family member. Missing entries are shown as \"—\".",
                style = MaterialTheme.typography.bodyMedium,
                color = PlumMuted
            )

            if (familyMembers.isEmpty()) {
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
                            text = "No family members yet",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalPlum
                        )
                        Text(
                            text = "Add a family member and save their brand sizes to compare them here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted
                        )
                        Button(
                            onClick = onAddMemberFirst,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalPlum,
                                contentColor = CreamWhite
                            )
                        ) {
                            Text("Add Family Member")
                        }
                    }
                }
            } else {
                // Member selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Family Member",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPlum
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        familyMembers.forEach { member ->
                            FilterChip(
                                selected = selectedMemberId == member.id,
                                onClick = { selectedMemberId = member.id },
                                label = { Text(member.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPlum,
                                    selectedLabelColor = CreamWhite
                                )
                            )
                        }
                    }
                }

                // Summary card showing exact count of saved records
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderTint)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = selectedMember?.name ?: "Member",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = RoyalPlum
                            )
                            Text(
                                text = "${memberSizes.size} saved size${if (memberSizes.size == 1) "" else "s"} across ${comparedBrands.size} brand${if (comparedBrands.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PlumMuted
                            )
                        }
                        Button(
                            onClick = onOpenBrandSizes,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalPlum,
                                contentColor = CreamWhite
                            )
                        ) {
                            Text("Add Sizes", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (comparedBrands.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamCard)
                    ) {
                        Text(
                            text = "No brands tracked yet. Add brands and save clothing sizes to see the comparison table.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    // Comparison Table Card (horizontally scrollable for many brands)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamCard),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Frozen first column: Category labels
                            Column(modifier = Modifier.width(108.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .background(RoyalPlum)
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = "Item",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CreamWhite
                                    )
                                }

                                categories.forEachIndexed { index, category ->
                                    val rowBg = if (index % 2 == 0) CreamWhite else CreamCard
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                            .background(rowBg)
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = category,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = RoyalPlum,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (index < categories.lastIndex) {
                                        HorizontalDivider(
                                            color = SoftLavender.copy(alpha = 0.35f),
                                            thickness = 0.8.dp
                                        )
                                    }
                                }
                            }

                            // Scrollable brand columns
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(horizontalScroll)
                            ) {
                                comparedBrands.forEach { brand ->
                                    Column(modifier = Modifier.width(104.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .background(RoyalPlum)
                                                .padding(horizontal = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = brand.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CreamWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }

                                        categories.forEachIndexed { index, category ->
                                            val rowBg = if (index % 2 == 0) CreamWhite else CreamCard
                                            val savedSize = sizeLookup[brand.id to category.lowercase()]
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(46.dp)
                                                    .background(rowBg)
                                                    .padding(horizontal = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = savedSize ?: "—",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = if (savedSize != null) {
                                                            FontWeight.Bold
                                                        } else {
                                                            FontWeight.Normal
                                                        }
                                                    ),
                                                    color = if (savedSize != null) {
                                                        RoyalPlum
                                                    } else {
                                                        PlumMuted.copy(alpha = 0.55f)
                                                    },
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                            if (index < categories.lastIndex) {
                                                HorizontalDivider(
                                                    color = SoftLavender.copy(alpha = 0.35f),
                                                    thickness = 0.8.dp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (memberSizes.isEmpty()) {
                        Text(
                            text = "No saved sizes recorded yet for ${selectedMember?.name ?: "this member"}. Tap \"Add Sizes\" to populate this table with real data.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
