package com.familygrid.app.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.familygrid.app.R
import com.familygrid.app.ui.components.FamilygridLogo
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

data class SummaryMetric(
    val title: String,
    val count: String,
    val subtitle: String,
    @param:DrawableRes val iconRes: Int,
    val cardColor: Color,
    val badgeColor: Color,
    val iconTint: Color
)

data class RecentActivityItem(
    val title: String,
    val detail: String,
    val brandTag: String,
    val timeAgo: String,
    val tagColor: Color,
    val destination: String
)

@Composable
fun DashboardScreen(
    onSignOut: () -> Unit,
    userEmail: String? = null,
    familyMembersCount: Int = 0,
    measurementsCount: Int = 0,
    brandsCount: Int = 0,
    purchasesCount: Int = 0,
    recentActivities: List<RecentActivityItem> = emptyList(),
    onCardClick: (String) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onAddMemberClick: () -> Unit = {},
    onAddMeasurementClick: () -> Unit = {},
    onAddBrandClick: () -> Unit = {},
    onAddPurchaseClick: () -> Unit = {},
    onSeeAllActivitiesClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var searchQuery by remember { mutableStateOf("") }

    val summaryCards = listOf(
        SummaryMetric(
            title = "Family Members",
            count = familyMembersCount.toString(),
            subtitle = "Active profiles",
            iconRes = R.drawable.ic_person,
            cardColor = LavenderTint,
            badgeColor = SoftLavender,
            iconTint = RoyalPlum
        ),
        SummaryMetric(
            title = "Measurements",
            count = measurementsCount.toString(),
            subtitle = "Saved sizes",
            iconRes = R.drawable.ic_ruler,
            cardColor = SageTint,
            badgeColor = SageGreen,
            iconTint = RoyalPlum
        ),
        SummaryMetric(
            title = "Brands",
            count = brandsCount.toString(),
            subtitle = "Tracked labels",
            iconRes = R.drawable.ic_tag,
            cardColor = PeachTint,
            badgeColor = CoralPeach,
            iconTint = RoyalPlum
        ),
        SummaryMetric(
            title = "Purchases",
            count = purchasesCount.toString(),
            subtitle = "Logged items",
            iconRes = R.drawable.ic_shopping_bag,
            cardColor = CreamCard,
            badgeColor = RoyalPlum,
            iconTint = CreamWhite
        )
    )

    val filteredActivities = remember(searchQuery, recentActivities) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            recentActivities
        } else {
            recentActivities.filter { item ->
                item.title.contains(q, ignoreCase = true) ||
                    item.detail.contains(q, ignoreCase = true) ||
                    item.brandTag.contains(q, ignoreCase = true)
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = CreamWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Royal Plum Header Card with Profile & Sign Out icons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(RoyalPlum)
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 40.dp, y = (-40).dp)
                        .clip(CircleShape)
                        .background(SoftLavender.copy(alpha = 0.22f))
                )
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = (-16).dp, y = 32.dp)
                        .clip(CircleShape)
                        .background(CoralPeach.copy(alpha = 0.22f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            FamilygridLogo(size = 46.dp)
                            Column {
                                Text(
                                    text = "Familygrid",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CreamWhite
                                )
                                Text(
                                    text = userEmail ?: "Save family clothing sizes by brand.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftLavender,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Profile icon button -> navigates to Settings / Profile
                            IconButton(
                                onClick = onProfileClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SoftLavender.copy(alpha = 0.30f))
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_person),
                                    contentDescription = "Profile and Settings",
                                    tint = CreamWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CreamWhite.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_logout),
                                    contentDescription = "Sign Out",
                                    tint = CreamWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CreamWhite.copy(alpha = 0.10f))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Your Wardrobe Snapshot",
                                style = MaterialTheme.typography.labelLarge,
                                color = CreamWhite
                            )
                            Text(
                                text = "$familyMembersCount members · $brandsCount brands tracked",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftLavender
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(SoftLavender)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Synced",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = RoyalPlum
                            )
                        }
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search members, brands, or sizes…") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = "Search",
                        tint = RoyalPlum,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CreamCard,
                    unfocusedContainerColor = CreamCard,
                    focusedBorderColor = RoyalPlum,
                    unfocusedBorderColor = SoftLavender.copy(alpha = 0.65f),
                    cursorColor = RoyalPlum
                )
            )

            // 2x2 Summary Cards Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalPlum
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryMetricCard(
                        metric = summaryCards[0],
                        onClick = { onCardClick(summaryCards[0].title) },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        metric = summaryCards[1],
                        onClick = { onCardClick(summaryCards[1].title) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryMetricCard(
                        metric = summaryCards[2],
                        onClick = { onCardClick(summaryCards[2].title) },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        metric = summaryCards[3],
                        onClick = { onCardClick(summaryCards[3].title) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2x2 Quick Action Buttons
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalPlum
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        label = "Add Family Member",
                        iconRes = R.drawable.ic_person,
                        containerColor = RoyalPlum,
                        contentColor = CreamWhite,
                        onClick = onAddMemberClick,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Add Measurement",
                        iconRes = R.drawable.ic_ruler,
                        containerColor = SageGreen,
                        contentColor = RoyalPlum,
                        onClick = onAddMeasurementClick,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        label = "Add Brand",
                        iconRes = R.drawable.ic_tag,
                        containerColor = CoralPeach,
                        contentColor = RoyalPlum,
                        onClick = onAddBrandClick,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Add Purchase",
                        iconRes = R.drawable.ic_shopping_bag,
                        containerColor = SoftLavender,
                        contentColor = RoyalPlum,
                        onClick = onAddPurchaseClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent Activities Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Activities",
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalPlum
                    )
                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.labelLarge,
                        color = PlumMuted,
                        modifier = Modifier.clickable(onClick = onSeeAllActivitiesClick)
                    )
                }

                if (filteredActivities.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamCard)
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) {
                                "No recent activities yet. Add a family member, measurement, or purchase to get started."
                            } else {
                                "No activities match \"$searchQuery\"."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    filteredActivities.forEach { activity ->
                        RecentActivityRow(
                            item = activity,
                            onClick = { onCardClick(activity.destination) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    @DrawableRes iconRes: Int,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SummaryMetricCard(
    metric: SummaryMetric,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = metric.cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(metric.badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = metric.iconRes),
                    contentDescription = metric.title,
                    tint = metric.iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = metric.count,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = RoyalPlum
                )
                Text(
                    text = metric.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalPlum,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metric.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = PlumMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentActivityRow(
    item: RecentActivityItem,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CreamCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(item.tagColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.title.first().toString(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalPlum
                    )
                }
                Column {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalPlum,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.detail} · ${item.timeAgo}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlumMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(item.tagColor.copy(alpha = 0.45f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = item.brandTag,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = RoyalPlum
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    FamilygridTheme(darkTheme = false) {
        DashboardScreen(
            onSignOut = {},
            userEmail = "maya@familygrid.app"
        )
    }
}
