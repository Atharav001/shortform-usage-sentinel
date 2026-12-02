package com.example.scrollersdashboard.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppGradients {
    val WarmBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF142830),
            Color(0xFF101F26),
            Color(0xFF09151A)
        )
    )

    val EmberGlow = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF284038),
            Color(0xFF132B2A),
            Color(0xFF09151A)
        )
    )

    val HeroCard = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.10f),
            Color.White.copy(alpha = 0.05f)
        )
    )

    val InstagramRing = Brush.sweepGradient(
        colors = listOf(
            Color(0xFFD0A3B7),
            Color(0xFFC47D91),
            Color(0xFFD0A3B7)
        )
    )

    val YouTubeRing = Brush.sweepGradient(
        colors = listOf(
            Color(0xFFD98D89),
            Color(0xFFC57573),
            Color(0xFFD98D89)
        )
    )

    val HabitsAccent = Brush.linearGradient(
        colors = listOf(Color(0xFFA6DEC9), Color(0xFF78C6AD))
    )

    val TasksAccent = Brush.linearGradient(
        colors = listOf(Color(0xFFB8CEC1), Color(0xFF91B9AD))
    )

    val SoftDelete = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF78716C).copy(alpha = 0.35f),
            Color(0xFFA8A29E).copy(alpha = 0.55f)
        )
    )
}
