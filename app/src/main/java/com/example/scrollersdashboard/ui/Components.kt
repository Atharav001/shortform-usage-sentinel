package com.example.scrollersdashboard.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scrollersdashboard.ui.theme.*
import kotlin.random.Random

@Composable
@Suppress("UNUSED_PARAMETER")
fun SectionTitle(title: String, icon: ImageVector) {
    Text(
        text = title,
        color = AppInk,
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 18.dp, bottom = 10.dp)
    )
}

@Composable
fun AlertLimitCardReplica(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: Brush,
    borderColor: Color,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    instruction: String,
    footer: String,
    onDone: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().quietSurface(14.dp).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlatformBrandIcon(if (title.startsWith("Instagram")) "Instagram" else "YouTube", Modifier.size(36.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = AppInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(instruction, color = AppMuted, fontSize = 11.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = { input ->
                if (input.length <= 5 && input.all { it.isDigit() }) onValueChange(input)
            },
            textStyle = TextStyle(
                color = AppInk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.End
            ),
            modifier = Modifier.width(58.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            cursorBrush = Brush.verticalGradient(listOf(AppInk, AppInk))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(unit, color = AppMuted, fontSize = 11.sp)
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    depth: GlassDepthLevel = GlassDepthLevel.Mid,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassmorphicCard(
        modifier = modifier.fillMaxWidth(),
        depth = depth,
        style = GlassStyle.Plain,
        cornerRadius = cornerRadius,
        padding = PaddingValues(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun UsageCard(
    platform: String,
    screenTime: String,
    scrollCount: Int,
    percentage: Int,
    dailyGoal: Int,
    isDarkMode: Boolean,
    totalScrollsForGlow: Int = scrollCount
) {
    val platformLabel = platform.replaceFirstChar { it.uppercase() }

    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        depth = GlassDepthLevel.Mid,
        style = GlassStyle.Plain,
        cornerRadius = 10.dp,
        padding = PaddingValues(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
            UsageProgressRing(
                platform = platform,
                scrollCount = scrollCount,
                dailyGoal = dailyGoal,
                screenTime = screenTime
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                platformLabel,
                color = AppInk.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                screenTime,
                color = AppMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun MetricCard(
    platform: String,
    scrollCount: Int,
    dailyGoal: Int,
    screenTime: String,
    gradient: List<Color>,
    isDarkMode: Boolean
) {
    val percentage = (scrollCount.toFloat() / dailyGoal * 100).coerceAtMost(100f)
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 150f),
        label = "MetricProgress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassCard(isDarkMode)
            .padding(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val radius = (size.width - strokeWidth) / 2
                    
                    // Background Track
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = radius,
                        style = Stroke(width = strokeWidth)
                    )

                    // Progress
                    drawArc(
                        brush = Brush.linearGradient(gradient),
                        startAngle = -90f,
                        sweepAngle = 360f * (animatedPercentage / 100f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = scrollCount.toString(),
                        color = AppInk,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "/$dailyGoal",
                        color = AppSubtle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                platform.replaceFirstChar { it.uppercase() },
                color = AppInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
            
            Text(
                screenTime,
                color = AppMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

fun Modifier.liquidGlassCard(
    isDarkMode: Boolean,
    cornerRadius: Dp = 28.dp,
    elevation: Dp = 1.5.dp,
    alpha: Float = 0.15f
): Modifier = this.then(
    Modifier.liquidGlassSurface(cornerRadius)
)

fun Modifier.marbleBackground(): Modifier = this.liquidBackdrop()

fun Modifier.liquidGlassButton(
    isDarkMode: Boolean,
    isPressed: Boolean,
    cornerRadius: Dp = 16.dp
): Modifier = this.then(
    if (isPressed) {
        Modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.Black.copy(alpha = 0.4f))
            .border(1.dp, GlassBorder, RoundedCornerShape(cornerRadius))
    } else {
        Modifier.liquidGlassCard(isDarkMode, cornerRadius, alpha = 0.12f)
    }
)

@Composable
fun PremiumScalingButton(
    onClick: (Offset) -> Unit,
    modifier: Modifier = Modifier,
    isDarkMode: Boolean = true,
    cornerRadius: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "ButtonScale"
    )
    var center by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .onGloballyPositioned {
                val windowPos = it.positionInWindow()
                center = windowPos + Offset(it.size.width.toFloat() / 2f, it.size.height.toFloat() / 2f)
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassButton(isDarkMode, isPressed, cornerRadius = cornerRadius)
            .clickable(interactionSource = interactionSource, indication = null) { onClick(center) },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun OverlayQuickSummaryCard(
    igCount: Int,
    ytCount: Int,
    igTime: String,
    ytTime: String,
    igLimit: Int,
    ytLimit: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UsageProgressRing(
                platform = "instagram",
                scrollCount = igCount,
                dailyGoal = igLimit,
                screenTime = igTime,
                modifier = Modifier.size(88.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UsageProgressRing(
                platform = "youtube",
                scrollCount = ytCount,
                dailyGoal = ytLimit,
                screenTime = ytTime,
                modifier = Modifier.size(88.dp)
            )
        }
    }
}

@Composable
fun ActivityRingCard(label: String, count: Int, target: Int, gradients: List<Color>, textColor: Color, isDarkMode: Boolean) {
    val subTextColor = Color.White.copy(alpha = 0.5f)
    val progress = if (target > 0) (count.toFloat() / target).coerceIn(0f, 1.2f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 80f),
        label = "RingProgress"
    )
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
            .padding(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    val radius = (size.width - strokeWidth) / 2
                    
                    // Track
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = radius,
                        style = Stroke(width = strokeWidth)
                    )
                    
                    // Progress
                    drawArc(
                        brush = Brush.linearGradient(gradients),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$count", 
                        color = AppInk,
                        fontSize = 28.sp, 
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        "/$target", 
                        color = subTextColor, 
                        fontSize = 12.sp, 
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                label.uppercase(), 
                color = AppInk,
                fontSize = 11.sp, 
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
        }
    }
}

@Composable
fun AppleStyleRing(progress: Float, gradients: List<Color>, isDarkMode: Boolean) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 100f),
        label = "RingProgress"
    )

    Canvas(modifier = Modifier.size(140.dp).aspectRatio(1f)) {
        val strokeWidth = 16.dp.toPx()
        val radius = (size.width - strokeWidth) / 2
        
        // Background Track
        drawCircle(
            color = RingTrack,
            radius = radius,
            style = Stroke(width = strokeWidth)
        )
        
        // Progress Arc with Gradient
        drawArc(
            brush = Brush.linearGradient(gradients), 
            startAngle = -90f, 
            sweepAngle = 360f * animatedProgress, 
            useCenter = false, 
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun BentoLegendItem(color: Color, label: String, count: Int, textColor: Color, subTextColor: Color, isDarkMode: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassCard(isDarkMode, cornerRadius = 24.dp)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.6f))))
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, color = AppInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.weight(1f))
        Text("$count", color = AppInk, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Text(" scrolls", color = AppSubtle, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 4.dp))
    }
}

@Composable
@Suppress("UNUSED_PARAMETER")
fun NeumorphicTabSwitcher(
    tabs: List<String>,
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    isDarkMode: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .quietSurface(14.dp)
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        tabs.forEach { tab ->
            val isSelected = selectedTab == tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .then(
                        if (isSelected) Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        else Modifier
                    )
                    .clickable { onTabSelected(tab) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tab,
                    color = if (isSelected) AppInk else AppMuted,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}

fun formatTotalTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

fun formatMillisToTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}
