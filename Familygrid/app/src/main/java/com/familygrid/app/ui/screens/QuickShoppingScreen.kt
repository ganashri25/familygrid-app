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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.familygrid.app.R
import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.data.local.BrandSizeEntity
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.MeasurementEntity
import com.familygrid.app.data.local.PurchaseEntity
import com.familygrid.app.data.local.SizeNoteEntity
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamCard
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.LavenderTint
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SageGreen
import com.familygrid.app.ui.theme.SageTint
import com.familygrid.app.ui.theme.SoftLavender
import java.util.Locale

private val quickShoppingCategories = listOf(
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
fun QuickShoppingScreen(
    familyMembers: List<FamilyMemberEntity> = emptyList(),
    brands: List<BrandEntity> = emptyList(),
    brandSizes: List<BrandSizeEntity> = emptyList(),
    measurements: List<MeasurementEntity> = emptyList(),
    purchases: List<PurchaseEntity> = emptyList(),
    sizeNotes: List<SizeNoteEntity> = emptyList(),
    onOpenBrandSizes: () -> Unit = {},
    onOpenMeasurements: () -> Unit = {},
    onAddMemberFirst: () -> Unit = {},
    onAddBrandFirst: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    var selectedMemberId by remember(familyMembers) {
        mutableIntStateOf(familyMembers.firstOrNull()?.id ?: -1)
    }
    var selectedBrandId by remember(brands) {
        mutableIntStateOf(brands.firstOrNull()?.id ?: -1)
    }
    var selectedCategory by remember { mutableStateOf(quickShoppingCategories.first()) }

    val selectedMember = familyMembers.firstOrNull { it.id == selectedMemberId }
    val selectedBrand = brands.firstOrNull { it.id == selectedBrandId }

    // Real saved size for exact (member, brand, category)
    val savedBrandSize = remember(brandSizes, selectedMemberId, selectedBrandId, selectedCategory) {
        brandSizes.firstOrNull {
            it.memberId == selectedMemberId &&
                it.brandId == selectedBrandId &&
                it.category.equals(selectedCategory, ignoreCase = true)
        }
    }

    // Real body measurements for the selected member
    val memberMeasurements = remember(measurements, selectedMemberId) {
        measurements.filter { it.memberId == selectedMemberId }
    }

    // Real previous purchases matching this member and (brand or category)
    val matchingPurchases = remember(purchases, selectedMember, selectedBrand, selectedCategory) {
        val mName = selectedMember?.name ?: return@remember emptyList()
        val bName = selectedBrand?.name ?: ""
        purchases.filter { p ->
            p.memberName.equals(mName, ignoreCase = true) &&
                (p.brandName.equals(bName, ignoreCase = true) ||
                    p.category.equals(selectedCategory, ignoreCase = true))
        }
    }

    // Real fitting notes matching this member or brand
    val matchingNotes = remember(sizeNotes, selectedMember, selectedBrand, savedBrandSize) {
        val mName = selectedMember?.name ?: ""
        val bName = selectedBrand?.name ?: ""
        sizeNotes.filter { note ->
            val memberMatch = mName.isNotBlank() && note.memberName.equals(mName, ignoreCase = true)
            val brandMatch = bName.isNotBlank() && note.brandName.equals(bName, ignoreCase = true)
            memberMatch || brandMatch
        }
    }

    // Transparent recommendation based purely on saved Room data
    val exactPurchase = matchingPurchases.firstOrNull {
        selectedBrand != null &&
            it.brandName.equals(selectedBrand.name, ignoreCase = true) &&
            it.category.equals(selectedCategory, ignoreCase = true)
    }

    val recommendationTitle: String
    val recommendationSubtitle: String
    val recommendationBadgeColor = when {
        savedBrandSize != null -> SageGreen
        exactPurchase != null -> SoftLavender
        else -> CoralPeach.copy(alpha = 0.7f)
    }

    when {
        savedBrandSize != null -> {
            val fitHint = when {
                exactPurchase?.fitStatus == "Slightly tight" ->
                    "Last purchase (${exactPurchase.size}) felt slightly tight — consider sizing up if between sizes."
                exactPurchase?.fitStatus == "Slightly loose" ->
                    "Last purchase (${exactPurchase.size}) felt slightly loose — consider sizing down if you prefer a snug fit."
                savedBrandSize.fitNote.isNotBlank() ->
                    "Based on saved size & fit note: ${savedBrandSize.fitNote}"
                else ->
                    "Based directly on your saved ${selectedBrand?.name ?: ""} $selectedCategory size."
            }
            recommendationTitle = "Recommended: ${savedBrandSize.sizeLabel}"
            recommendationSubtitle = fitHint
        }
        exactPurchase != null -> {
            val advice = when (exactPurchase.fitStatus) {
                "Slightly tight" -> "Past purchase fit slightly tight — consider one size up."
                "Slightly loose" -> "Past purchase fit slightly loose — consider one size down."
                else -> "Past purchase on ${exactPurchase.date} was a ${exactPurchase.fitStatus.lowercase()}."
            }
            recommendationTitle = "Based on History: ${exactPurchase.size}"
            recommendationSubtitle = advice
        }
        else -> {
            recommendationTitle = "No Saved Size Yet"
            recommendationSubtitle = "Save a size or purchase record for this combination to see a recommendation."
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
            Text(
                text = "Pick a family member, brand, and clothing category to see their exact saved size, measurements, history, and fit recommendation.",
                style = MaterialTheme.typography.bodyMedium,
                color = PlumMuted
            )

            // Prerequisites if members or brands are missing
            if (familyMembers.isEmpty() || brands.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderTint)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Add a family member and brand to start",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = RoyalPlum
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (familyMembers.isEmpty()) {
                                Button(
                                    onClick = onAddMemberFirst,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalPlum,
                                        contentColor = CreamWhite
                                    )
                                ) { Text("Add Member") }
                            }
                            if (brands.isEmpty()) {
                                Button(
                                    onClick = onAddBrandFirst,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalPlum,
                                        contentColor = CreamWhite
                                    )
                                ) { Text("Add Brand") }
                            }
                        }
                    }
                }
            } else {
                // Selectors Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Family Member", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        Text("Brand", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            brands.forEach { brand ->
                                FilterChip(
                                    selected = selectedBrandId == brand.id,
                                    onClick = { selectedBrandId = brand.id },
                                    label = { Text(brand.name) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SoftLavender,
                                        selectedLabelColor = RoyalPlum
                                    )
                                )
                            }
                        }

                        Text("Clothing Category", style = MaterialTheme.typography.labelLarge, color = RoyalPlum)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            quickShoppingCategories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SoftLavender,
                                        selectedLabelColor = RoyalPlum
                                    )
                                )
                            }
                        }
                    }
                }

                // Size Recommendation Hero Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalPlum)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(recommendationBadgeColor)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${selectedMember?.name ?: ""} · ${selectedBrand?.name ?: ""} · $selectedCategory",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalPlum
                            )
                        }
                        Text(
                            text = recommendationTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = CreamWhite
                        )
                        Text(
                            text = recommendationSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftLavender
                        )
                        if (savedBrandSize == null) {
                            Button(
                                onClick = onOpenBrandSizes,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CreamWhite,
                                    contentColor = RoyalPlum
                                )
                            ) {
                                Text("Save Size Now", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                // Body Measurements Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SageTint)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ruler),
                                contentDescription = "Measurements",
                                tint = RoyalPlum,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Body Measurements",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalPlum
                            )
                        }
                        if (memberMeasurements.isEmpty()) {
                            Text(
                                text = "No body measurements saved for ${selectedMember?.name ?: "this member"} yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlumMuted
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                memberMeasurements.forEach { m ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CreamWhite)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "${m.measurementType}: ${m.value} ${m.unit}",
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

                // Previous Purchases Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_shopping_bag),
                                contentDescription = "Previous Purchases",
                                tint = RoyalPlum,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Previous Purchases",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalPlum
                            )
                        }
                        if (matchingPurchases.isEmpty()) {
                            Text(
                                text = "No matching previous purchases found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlumMuted
                            )
                        } else {
                            matchingPurchases.forEach { p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CreamWhite)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = p.itemName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = RoyalPlum
                                        )
                                        Text(
                                            text = "${p.brandName} · ${p.category} · ${p.date}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PlumMuted
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Size ${p.size}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RoyalPlum
                                        )
                                        Text(
                                            text = if (p.price > 0) String.format(Locale.US, "₹%.0f · %s", p.price, p.fitStatus) else p.fitStatus,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PlumMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Fitting Notes Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderTint)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Fitting Notes",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = RoyalPlum
                        )
                        val memberProfileNote = selectedMember?.notes.orEmpty()
                        val brandSizeNote = savedBrandSize?.fitNote.orEmpty()
                        val brandGeneralNote = selectedBrand?.notes.orEmpty()

                        if (brandSizeNote.isNotBlank()) {
                            Text("Size note: $brandSizeNote", style = MaterialTheme.typography.bodyMedium, color = RoyalPlum)
                        }
                        if (brandGeneralNote.isNotBlank()) {
                            Text("Brand note: $brandGeneralNote", style = MaterialTheme.typography.bodyMedium, color = RoyalPlum)
                        }
                        if (memberProfileNote.isNotBlank()) {
                            Text("Member note: $memberProfileNote", style = MaterialTheme.typography.bodyMedium, color = RoyalPlum)
                        }
                        matchingNotes.forEach { n ->
                            Text(
                                text = "• ${n.title} (${n.fitPreference}): ${n.content}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoyalPlum
                            )
                        }
                        if (brandSizeNote.isBlank() && brandGeneralNote.isBlank() && memberProfileNote.isBlank() && matchingNotes.isEmpty()) {
                            Text(
                                text = "No fitting notes saved yet for this selection.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlumMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
