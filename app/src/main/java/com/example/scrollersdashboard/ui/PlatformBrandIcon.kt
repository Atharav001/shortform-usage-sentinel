package com.example.scrollersdashboard.ui

import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.scrollersdashboard.R

/** Show the installed app's launcher icon, including ReVanced/Vanced when applicable. */
@Composable
fun PlatformBrandIcon(platform: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val instagram = platform.equals("Instagram", ignoreCase = true)
    val packages = if (instagram) listOf("com.instagram.android") else listOf(
        "com.google.android.youtube",
        "app.revanced.android.youtube",
        "com.google.android.apps.youtube.revanced",
        "com.vanced.android.youtube"
    )
    val installedIcon = remember(context, platform) {
        packages.firstNotNullOfOrNull { packageName ->
            try {
                context.packageManager.getApplicationIcon(packageName)
                    .toBitmap(width = 144, height = 144).asImageBitmap()
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        }
    }
    val iconModifier = modifier.clip(RoundedCornerShape(10.dp))
    if (installedIcon != null) {
        Image(bitmap = installedIcon, contentDescription = "$platform app", modifier = iconModifier)
    } else {
        Image(
            painter = painterResource(if (instagram) R.drawable.instagram_brand else R.drawable.youtube_brand),
            contentDescription = "$platform app",
            modifier = iconModifier
        )
    }
}
