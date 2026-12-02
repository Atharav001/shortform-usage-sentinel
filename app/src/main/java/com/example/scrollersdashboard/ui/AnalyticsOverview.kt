package com.example.scrollersdashboard.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.scrollersdashboard.ui.theme.YouTubeGradient

@Composable
fun AnalyticsMetricStrip(total: Int, active: Int, peak: Int, unit: String) {
    Row(
        modifier = Modifier.fillMaxWidth().quietSurface(16.dp).padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnalyticsMetric("Total scrolls", total.toString(), Modifier.weight(1f))
        Box(Modifier.width(1.dp).height(36.dp).background(GlassBorder))
        AnalyticsMetric("Active $unit", active.toString(), Modifier.weight(1f))
        Box(Modifier.width(1.dp).height(36.dp).background(GlassBorder))
        AnalyticsMetric("Peak / ${unit.dropLast(1)}", peak.toString(), Modifier.weight(1f))
    }
}

@Composable
private fun AnalyticsMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 10.dp)) {
        Text(label, color = AppSubtle, fontSize = 10.sp, maxLines = 1)
        Spacer(Modifier.height(5.dp))
        Text(value, color = AppInk, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AnalyticsSourceRow(platform: String, count: Int, total: Int) {
    val color = if (platform == "Instagram") InstagramGradient.first() else YouTubeGradient.first()
    val fraction = if (total > 0) (count.toFloat() / total).coerceIn(0f, 1f) else 0f
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlatformBrandIcon(platform, Modifier.width(28.dp).height(28.dp))
        Spacer(Modifier.width(10.dp))
        Text(platform, color = AppInk, fontSize = 12.sp, modifier = Modifier.width(72.dp))
        Box(
            Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        ) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(color.copy(alpha = 0.85f)))
        }
        Spacer(Modifier.width(12.dp))
        Text(count.toString(), color = AppInk, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
