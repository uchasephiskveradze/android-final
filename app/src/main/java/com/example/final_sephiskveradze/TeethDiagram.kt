package com.example.final_sephiskveradze

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.final_sephiskveradze.ui.theme.CompletedGreen

/**
 * Zone overlay positions tuned for [R.drawable.mouth_front].
 * Mirror view: UR = screen right, UL = screen left.
 */
private data class MouthLayout(
    val cx: Float,
    val archWidth: Float,
    val upperY: Float,
    val lowerY: Float,
    val frontY: Float,
    val tongueY: Float,
    val archCurve: Float
)

private fun mouthLayout(width: Float, height: Float): MouthLayout {
    val cx = width / 2f
    val archWidth = width * 0.76f
    return MouthLayout(
        cx = cx,
        archWidth = archWidth,
        upperY = height * 0.305f,
        lowerY = height * 0.695f,
        frontY = height * 0.485f,
        tongueY = height * 0.615f,
        archCurve = height * 0.035f
    )
}

@Composable
fun TeethDiagram(
    zoneStates: List<ZoneState>,
    currentZoneIndex: Int,
    recentlyCompletedZone: Int? = null,
    modifier: Modifier = Modifier
) {
    val isActive = zoneStates.getOrElse(currentZoneIndex) { ZoneState.PENDING } == ZoneState.ACTIVE
    val pulse by animateFloatAsState(
        targetValue = if (isActive) 0.42f else 1.0f,
        animationSpec = tween(durationMillis = 900),
        label = "pulse"
    )
    val flash by animateFloatAsState(
        targetValue = if (recentlyCompletedZone != null) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "zoneFlash"
    )

    Box(modifier = modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(R.drawable.mouth_front),
            contentDescription = "Mouth and teeth diagram",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val layout = mouthLayout(size.width, size.height)
            drawZoneGlows(layout, zoneStates, currentZoneIndex, pulse)
            drawZoneCompletionFlash(layout, recentlyCompletedZone, flash)
        }

        ZoneBadge(
            label = "UR",
            zone = 0,
            zoneStates = zoneStates,
            currentZoneIndex = currentZoneIndex,
            pulse = pulse,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 6.dp)
        )
        ZoneBadge(
            label = "UL",
            zone = 1,
            zoneStates = zoneStates,
            currentZoneIndex = currentZoneIndex,
            pulse = pulse,
            modifier = Modifier.align(Alignment.TopStart).padding(top = 8.dp, start = 6.dp)
        )
        ZoneBadge(
            label = "LL",
            zone = 2,
            zoneStates = zoneStates,
            currentZoneIndex = currentZoneIndex,
            pulse = pulse,
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 4.dp, start = 4.dp)
        )
        ZoneBadge(
            label = "LR",
            zone = 3,
            zoneStates = zoneStates,
            currentZoneIndex = currentZoneIndex,
            pulse = pulse,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 4.dp, end = 6.dp)
        )
    }
}

@Composable
private fun ZoneBadge(
    label: String,
    zone: Int,
    zoneStates: List<ZoneState>,
    currentZoneIndex: Int,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    val state = zoneStates.getOrElse(zone) { ZoneState.PENDING }
    if (state == ZoneState.PENDING) return

    val isCurrent = zone == currentZoneIndex && state == ZoneState.ACTIVE
    val color = when (state) {
        ZoneState.COMPLETED -> CompletedGreen
        ZoneState.ACTIVE -> zoneColors[zone]
        ZoneState.PENDING -> Color.Gray
    }
    val scale = if (isCurrent) 1f + (1f - pulse) * 0.18f else 1f
    val sizeDp = (26f * scale).dp

    Surface(
        modifier = modifier.size(sizeDp),
        shape = CircleShape,
        color = color.copy(alpha = if (isCurrent) 0.96f else 0.85f),
        shadowElevation = if (isCurrent) 6.dp else 2.dp,
        tonalElevation = if (isCurrent) 4.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

private data class ZoneGlow(val center: Offset, val radius: Float, val zone: Int)

private fun MouthLayout.zoneGlows(): List<ZoneGlow> {
    val upperSideX = archWidth * 0.27f
    val lowerSideX = archWidth * 0.31f
    val lowerDown = archWidth * 0.045f

    return listOf(
        // UR — nudged right
        ZoneGlow(Offset(cx + upperSideX, upperY + archCurve), archWidth * 0.24f, 0),
        // UL — nudged left (same distance as UR)
        ZoneGlow(Offset(cx - upperSideX, upperY + archCurve), archWidth * 0.24f, 1),
        // LL — further left and down
        ZoneGlow(Offset(cx - lowerSideX, lowerY - archCurve + lowerDown), archWidth * 0.24f, 2),
        // LR — further right and slightly down
        ZoneGlow(Offset(cx + lowerSideX, lowerY - archCurve + lowerDown * 0.75f), archWidth * 0.24f, 3),
        // Front — much larger center highlight
        ZoneGlow(Offset(cx, frontY), archWidth * 0.26f, 4),
        ZoneGlow(Offset(cx, tongueY), archWidth * 0.16f, 5)
    )
}

private fun DrawScope.drawZoneGlows(
    layout: MouthLayout,
    zoneStates: List<ZoneState>,
    currentZoneIndex: Int,
    pulse: Float
) {
    layout.zoneGlows().forEach { glow ->
        val state = zoneStates.getOrElse(glow.zone) { ZoneState.PENDING }
        if (state == ZoneState.PENDING) return@forEach

        val isCurrent = glow.zone == currentZoneIndex && state == ZoneState.ACTIVE
        val color = when (state) {
            ZoneState.COMPLETED -> CompletedGreen
            ZoneState.ACTIVE -> zoneColors[glow.zone]
            ZoneState.PENDING -> Color.Transparent
        }
        val alpha = when {
            isCurrent -> 0.38f + 0.30f * (1f - pulse)
            state == ZoneState.COMPLETED -> 0.22f
            else -> 0.15f
        }
        val radius = glow.radius * if (isCurrent) 1.2f else 1f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.25f), Color.Transparent),
                center = glow.center,
                radius = radius
            ),
            radius = radius,
            center = glow.center
        )

        if (isCurrent) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.14f * (1f - pulse)), Color.Transparent),
                    center = glow.center,
                    radius = radius * 0.45f
                ),
                radius = radius * 0.45f,
                center = glow.center
            )
            drawCircle(
                color = color.copy(alpha = 0.55f * (1f - pulse * 0.5f)),
                radius = radius * 0.92f,
                center = glow.center,
                style = Stroke(width = 2.5f)
            )
        }
    }
}

private fun DrawScope.drawZoneCompletionFlash(
    layout: MouthLayout,
    completedZone: Int?,
    flash: Float
) {
    if (completedZone == null || flash <= 0f) return
    val center = layout.zoneGlows().firstOrNull { it.zone == completedZone }?.center ?: return

    drawCircle(
        CompletedGreen.copy(alpha = 0.45f * flash),
        layout.archWidth * 0.22f * (0.75f + 0.5f * flash),
        center
    )
    drawCircle(Color.White.copy(alpha = 0.7f * flash), 12f, center)
    drawCircle(
        CompletedGreen.copy(alpha = 0.18f * flash),
        layout.archWidth * 0.30f * (0.55f + 0.45f * flash),
        center,
        style = Stroke(2.5f)
    )
}
