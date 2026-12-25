package com.familygrid.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.familygrid.app.ui.theme.CoralPeach
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SageGreen
import com.familygrid.app.ui.theme.SoftLavender

/**
 * The Familygrid 2x2 grid emblem matching the launcher icon palette:
 * Soft Lavender, Coral Peach, Sage Green, and Cream White inside a Royal Plum badge.
 */
@Composable
fun FamilygridLogo(
    size: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val containerRadius = size * 0.28f
    val padding = size * 0.22f
    val gap = size * 0.08f
    val tileSize = (size - padding * 2 - gap) / 2
    val tileRadius = tileSize * 0.28f

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(containerRadius),
                ambientColor = RoyalPlum.copy(alpha = 0.28f),
                spotColor = RoyalPlum.copy(alpha = 0.28f)
            )
            .clip(RoundedCornerShape(containerRadius))
            .background(RoyalPlum)
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                LogoTile(size = tileSize, radius = tileRadius, color = SoftLavender)
                LogoTile(size = tileSize, radius = tileRadius, color = CoralPeach)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                LogoTile(size = tileSize, radius = tileRadius, color = SageGreen)
                LogoTile(size = tileSize, radius = tileRadius, color = CreamWhite)
            }
        }
    }
}

@Composable
private fun LogoTile(
    size: Dp,
    radius: Dp,
    color: Color
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(radius))
            .background(color)
    )
}
