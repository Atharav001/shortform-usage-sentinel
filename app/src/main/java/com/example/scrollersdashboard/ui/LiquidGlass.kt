package com.example.scrollersdashboard.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.scrollersdashboard.ui.theme.GlassAccent

/** A restrained glass material with a lit rim and a soft refraction pool. */
fun Modifier.liquidGlassSurface(
    radius: Dp = 10.dp,
    emphasized: Boolean = false,
    accent: Color = GlassAccent
): Modifier = this
    .clip(RoundedCornerShape(radius.coerceAtMost(12.dp)))
    .drawWithCache {
        val corner = CornerRadius(radius.coerceAtMost(12.dp).toPx())
        val rim = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (emphasized) 0.25f else 0.15f),
                Color.White.copy(alpha = 0.09f),
                accent.copy(alpha = if (emphasized) 0.20f else 0.09f),
                Color.White.copy(alpha = 0.07f)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
        val face = Brush.verticalGradient(listOf(Color(0xFF242B34), Color(0xFF1B2129), Color(0xFF181D24)))
        val caustic = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = if (emphasized) 0.11f else 0.035f), Color.Transparent),
            center = Offset(size.width * 0.82f, size.height * 0.08f),
            radius = size.width.coerceAtLeast(1f) * 0.68f
        )
        val light = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = if (emphasized) 0.035f else 0.015f), Color.Transparent),
            startY = 0f,
            endY = (size.height * 0.55f).coerceAtLeast(1f)
        )
        val fluidEdge = Path().apply {
            moveTo(0f, size.height * 0.17f)
            cubicTo(
                size.width * 0.20f, size.height * 0.05f,
                size.width * 0.52f, size.height * 0.20f,
                size.width, size.height * 0.08f
            )
            lineTo(size.width, 0f)
            lineTo(0f, 0f)
            close()
        }
        onDrawWithContent {
            drawRoundRect(face, cornerRadius = corner)
            drawRoundRect(caustic, cornerRadius = corner)
            drawRoundRect(light, cornerRadius = corner)
            if (emphasized) drawPath(fluidEdge, Color.White.copy(alpha = 0.025f))
            drawContent()
            drawRoundRect(rim, cornerRadius = corner, style = Stroke(1.dp.toPx()))
            // The short specular edge gives the surface depth without a bright outline.
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = if (emphasized) 0.46f else 0.22f), Color.Transparent),
                    startX = size.width * 0.06f,
                    endX = size.width * 0.76f
                ),
                start = Offset(size.width * 0.07f, 1.dp.toPx()),
                end = Offset(size.width * 0.76f, 1.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
