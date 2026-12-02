package com.example.scrollersdashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scrollersdashboard.ui.theme.AppInk
import com.example.scrollersdashboard.ui.theme.AppMuted
import com.example.scrollersdashboard.ui.theme.AppSubtle
import com.example.scrollersdashboard.ui.theme.CobaltPremium
import com.example.scrollersdashboard.ui.theme.GlassBorder
import com.example.scrollersdashboard.ui.theme.Gray400
import com.example.scrollersdashboard.ui.theme.Gray500
import com.example.scrollersdashboard.ui.theme.InstagramGradient
import com.example.scrollersdashboard.ui.theme.RosePremium
import com.example.scrollersdashboard.ui.theme.YouTubeGradient

@Composable
fun DashboardOverviewCard(
    totalScrolls: Int,
    totalTimeMillis: Long,
    yesterdayTimeMillis: Long,
    sevenDayCounts: List<Int>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(12.dp, emphasized = true)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(RoundedCornerShape(2.dp)).background(CobaltPremium))
            Spacer(Modifier.width(8.dp))
            Text("TODAY / REELS + SHORTS", color = AppMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp)
        }

        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text(totalScrolls.toString(), color = AppInk, fontSize = 48.sp, fontWeight = FontWeight.SemiBold, lineHeight = 52.sp)
                Text("scrolls", color = AppMuted, fontSize = 13.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatMillisToTime(totalTimeMillis), color = AppInk, fontSize = 24.sp, fontWeight = FontWeight.Medium)
                Text("app time", color = AppMuted, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        HorizontalDivider(color = GlassBorder)
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("LAST 7 DAYS", color = AppSubtle, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp)
            Text(
                if (yesterdayTimeMillis > 0) "Yesterday  ${formatMillisToTime(yesterdayTimeMillis)}" else "Building your history",
                color = AppMuted,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        WeeklySparkline(sevenDayCounts, modifier = Modifier.fillMaxWidth().height(44.dp))
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = GlassBorder)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrainLottieLayer(brainStateForScrollCount(totalScrolls), Modifier.size(30.dp))
            Spacer(Modifier.width(8.dp))
            Text(brainStateForScrollCount(totalScrolls).message, color = AppMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun WeeklySparkline(values: List<Int>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas
        val baseline = size.height - 2.dp.toPx()
        drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, baseline), Offset(size.width, baseline), 1.dp.toPx())
        val peak = values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val step = if (values.size > 1) size.width / (values.size - 1) else 0f
        val path = Path()
        values.forEachIndexed { index, value ->
            val x = step * index
            val y = baseline - (value.toFloat() / peak) * (size.height - 8.dp.toPx())
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, CobaltPremium, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        val last = values.last()
        val endY = baseline - (last.toFloat() / peak) * (size.height - 8.dp.toPx())
        drawCircle(CobaltPremium, radius = 3.dp.toPx(), center = Offset(size.width, endY))
    }
}

@Composable
fun DashboardPlatformRow(
    platform: String,
    count: Int,
    goal: Int,
    timeMillis: Long,
    modifier: Modifier = Modifier
) {
    val isInstagram = platform == "Instagram"
    val platformColor = if (isInstagram) InstagramGradient.first() else YouTubeGradient.first()
    val overGoal = goal > 0 && count >= goal
    val progress = if (goal > 0) (count.toFloat() / goal).coerceIn(0f, 1f) else 0f
    Column(modifier = modifier.fillMaxWidth().liquidGlassSurface(10.dp).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(7.dp)).background(platformColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isInstagram) Icons.Default.PhotoCamera else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = platformColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(platform, color = AppInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(formatMillisToTime(timeMillis), color = AppSubtle, fontSize = 11.sp)
            }
            Text(count.toString(), color = if (overGoal) RosePremium else AppInk, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(" / $goal", color = AppSubtle, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.08f))) {
            Box(
                Modifier.fillMaxWidth(progress).fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (overGoal) RosePremium else CobaltPremium)
            )
        }
    }
}
