package com.example.scrollersdashboard.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.scrollersdashboard.ui.theme.GlassAccent

/** Quiet, borderless surface for ordinary controls and rows. */
fun Modifier.quietSurface(radius: Dp = 16.dp): Modifier = composed {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val fill = if (dark) Color(0xFF202A35) else Color(0xFFF8FBFD)
    this.clip(RoundedCornerShape(radius)).background(fill)
}

/**
 * Native counterpart of rdev/liquid-glass-react's edge refraction: the backdrop
 * and glass share a world-space field, with edge displacement and RGB separation.
 */
private val backdropFunction = """
float3 backdrop(float2 p, float2 viewport, float dark) {
    float2 uv = p / max(viewport, float2(1.0));
    float2 a = (uv - float2(0.78, 0.08)) * float2(1.0, 1.28);
    float2 b = (uv - float2(0.05, 0.85)) * float2(1.3, 1.0);
    float sky = exp(-dot(a, a) * 3.8);
    float tide = exp(-dot(b, b) * 3.5);
    float3 night = mix(float3(0.085, 0.122, 0.169), float3(0.039, 0.058, 0.079), clamp(uv.y, 0.0, 1.0));
    night += float3(0.060, 0.086, 0.133) * sky;
    night += float3(0.018, 0.082, 0.086) * tide;
    float3 day = mix(float3(0.917, 0.946, 0.964), float3(0.868, 0.910, 0.936), clamp(uv.y, 0.0, 1.0));
    day += float3(0.024, 0.030, 0.042) * sky;
    day += float3(-0.050, 0.012, 0.024) * tide;
    return mix(day, night, dark);
}
""".trimIndent()

private val backgroundSource = """
uniform float2 origin;
uniform float2 viewport;
uniform float dark;
""" + backdropFunction + """
half4 main(float2 xy) {
    return half4(backdrop(xy + origin, viewport, dark), 1.0);
}
"""

private val glassSource = """
uniform float2 origin;
uniform float2 viewport;
uniform float2 panelSize;
uniform float radius;
uniform float dark;
uniform float emphasis;
""" + backdropFunction + """
half4 main(float2 xy) {
    float2 centre = panelSize * 0.5;
    float2 q = abs(xy - centre) - (centre - radius);
    float signedDistance = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
    float rim = 1.0 - smoothstep(0.0, 38.0, -signedDistance);
    float2 direction = normalize(xy - centre + float2(0.001));
    float2 bend = direction * rim * (10.0 + 6.0 * emphasis);
    float2 world = xy + origin;
    float3 centreSample = backdrop(world + bend, viewport, dark);
    float chroma = rim * 2.4;
    float red = backdrop(world + bend + direction * chroma, viewport, dark).r;
    float blue = backdrop(world + bend - direction * chroma, viewport, dark).b;
    float3 refracted = float3(red, centreSample.g, blue);
    float top = 1.0 - smoothstep(0.0, panelSize.y * 0.65, xy.y);
    float bottom = smoothstep(panelSize.y * 0.45, panelSize.y, xy.y);
    float3 liquid = mix(refracted, float3(1.0), (dark > 0.5 ? 0.070 : 0.115) + top * (dark > 0.5 ? 0.028 : 0.045));
    liquid += rim * (dark > 0.5 ? 0.060 : 0.035);
    liquid += top * rim * (dark > 0.5 ? 0.055 : 0.028);
    liquid -= bottom * rim * (dark > 0.5 ? 0.028 : 0.016);
    return half4(clamp(liquid, 0.0, 1.0), 1.0);
}
"""

/** Continuous backdrop with contours that reveal the optical edge bend. */
fun Modifier.liquidBackdrop(): Modifier = composed {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val viewport = with(density) {
        Offset(configuration.screenWidthDp.dp.toPx(), configuration.screenHeightDp.dp.toPx())
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) RuntimeShader(backgroundSource) else null
    }
    val shaderBrush = remember(shader) { shader?.let(::ShaderBrush) }
    this.onGloballyPositioned { origin = it.positionInWindow() }
        .drawWithCache {
            if (shader != null && shaderBrush != null) {
                onDrawBehind {
                    shader.setFloatUniform("origin", origin.x, origin.y)
                    shader.setFloatUniform("viewport", viewport.x, viewport.y)
                    shader.setFloatUniform("dark", if (dark) 1f else 0f)
                    drawRect(shaderBrush)
                }
            } else {
                val colors = if (dark) listOf(Color(0xFF18222F), Color(0xFF0A1016))
                    else listOf(Color(0xFFEAF2F7), Color(0xFFDDEAF1))
                val brush = Brush.verticalGradient(colors)
                onDrawBehind { drawRect(brush) }
            }
        }
}

fun Modifier.liquidGlassSurface(
    radius: Dp = 10.dp,
    emphasized: Boolean = false,
    accent: Color = GlassAccent
): Modifier = composed {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cornerDp = radius.coerceAtMost(18.dp)
    val shape = RoundedCornerShape(cornerDp)
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val viewport = with(density) {
        Offset(configuration.screenWidthDp.dp.toPx(), configuration.screenHeightDp.dp.toPx())
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) RuntimeShader(glassSource) else null
    }
    val shaderBrush = remember(shader) { shader?.let(::ShaderBrush) }
    this.onGloballyPositioned { origin = it.positionInWindow() }
        .clip(shape)
        .drawWithCache {
            val corner = CornerRadius(cornerDp.toPx())
            val face: Brush = shaderBrush ?: Brush.verticalGradient(
                if (dark) listOf(Color(0xFF263544), Color(0xFF18232D))
                else listOf(Color(0xFFEAF3F8), Color(0xFFDCEAF1))
            )
            val rim = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (dark) 0.40f else 0.58f),
                    Color.White.copy(alpha = if (dark) 0.14f else 0.30f),
                    accent.copy(alpha = if (dark) 0.13f else 0.15f),
                    Color.White.copy(alpha = if (dark) 0.06f else 0.24f)
                ), Offset.Zero, Offset(size.width, size.height)
            )
            onDrawWithContent {
                if (shader != null) {
                    shader.setFloatUniform("origin", origin.x, origin.y)
                    shader.setFloatUniform("viewport", viewport.x, viewport.y)
                    shader.setFloatUniform("panelSize", size.width, size.height)
                    shader.setFloatUniform("radius", corner.x)
                    shader.setFloatUniform("dark", if (dark) 1f else 0f)
                    shader.setFloatUniform("emphasis", if (emphasized) 1f else 0f)
                }
                drawRoundRect(face, cornerRadius = corner)
                drawContent()
                drawRoundRect(rim, cornerRadius = corner, style = Stroke(0.6.dp.toPx()))
                drawLine(
                    Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.10f), Color.Transparent)),
                    Offset(size.width * 0.07f, 1.dp.toPx()),
                    Offset(size.width * 0.72f, 1.dp.toPx()),
                    0.75.dp.toPx()
                )
            }
        }
}
