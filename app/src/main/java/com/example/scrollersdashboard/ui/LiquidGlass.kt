package com.example.scrollersdashboard.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.scrollersdashboard.ui.theme.GlassAccent

/** Transparent face, edge color split and glare inspired by deepika-builds/liquid-glass. */
fun Modifier.liquidGlassSurface(
    radius: Dp = 10.dp,
    emphasized: Boolean = false,
    accent: Color = GlassAccent
): Modifier = composed {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val shape = RoundedCornerShape(radius.coerceAtMost(12.dp))
    this.clip(shape).drawWithCache {
        val corner = CornerRadius(radius.coerceAtMost(12.dp).toPx())
        val face = if (dark) {
            Brush.verticalGradient(listOf(Color(0xFF4A5666).copy(alpha = 0.34f), Color(0xFF202B38).copy(alpha = 0.42f)))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.70f), Color(0xFFEAF1F8).copy(alpha = 0.58f)))
        }
        val glare = Brush.radialGradient(
            listOf(Color.White.copy(alpha = if (dark) 0.20f else 0.72f), Color.Transparent),
            center = Offset(size.width * 0.14f, -size.height * 0.28f),
            radius = (size.width * 0.9f).coerceAtLeast(1f)
        )
        val rim = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (dark) 0.45f else 0.98f),
                Color(0xFFB9E9FB).copy(alpha = if (dark) 0.34f else 0.72f),
                accent.copy(alpha = if (dark) 0.24f else 0.30f),
                Color.White.copy(alpha = if (dark) 0.08f else 0.54f)
            ), Offset.Zero, Offset(size.width, size.height)
        )
        val lowerRim = Brush.horizontalGradient(
            listOf(Color.Transparent, Color(0xFF9FC6E5).copy(alpha = if (dark) 0.20f else 0.48f), Color.Transparent)
        )
        onDrawWithContent {
            drawRoundRect(face, cornerRadius = corner)
            drawRoundRect(glare, cornerRadius = corner)
            drawContent()
            // A restrained blue edge offset recalls the reference's RGB displacement.
            drawRoundRect(Color(0xFF80CDE4).copy(alpha = if (dark) 0.12f else 0.26f),
                topLeft = Offset(0.7.dp.toPx(), 1.dp.toPx()),
                size = Size((size.width - 1.4.dp.toPx()).coerceAtLeast(0f), (size.height - 2.dp.toPx()).coerceAtLeast(0f)),
                cornerRadius = corner, style = Stroke(1.dp.toPx()))
            drawRoundRect(rim, cornerRadius = corner, style = Stroke(1.dp.toPx()))
            drawLine(lowerRim, Offset(size.width * 0.14f, size.height - 1.5.dp.toPx()),
                Offset(size.width * 0.86f, size.height - 1.5.dp.toPx()), 1.dp.toPx())
            drawLine(
                Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = if (emphasized) 0.84f else 0.58f), Color.Transparent)),
                Offset(size.width * 0.07f, 1.3.dp.toPx()),
                Offset(size.width * 0.74f, 1.3.dp.toPx()), 1.2.dp.toPx()
            )
        }
    }
}
