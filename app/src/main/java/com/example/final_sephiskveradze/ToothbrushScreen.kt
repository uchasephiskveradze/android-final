package com.example.final_sephiskveradze

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.final_sephiskveradze.ui.theme.CompletedGreen

val zoneColors = listOf(
    Color(0xFF42A5F5),
    Color(0xFF66BB6A),
    Color(0xFFFFA726),
    Color(0xFFEF5350),
    Color(0xFFAB47BC),
    Color(0xFF26C6DA)
)

private val zoneShortLabels = listOf("UR", "UL", "LL", "LR", "Front", "Tongue")

@Composable
fun ToothbrushScreen(
    modifier: Modifier = Modifier,
    viewModel: ToothbrushViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    val progress by animateFloatAsState(
        targetValue = if (state.totalTimeRemaining == 0 && state.isComplete) 1f
        else if (state.totalSeconds > 0) state.elapsedSeconds / state.totalSeconds.toFloat() else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "progress"
    )

    val timerAlpha by animateFloatAsState(
        targetValue = if (state.isPaused) 0.45f else 1f,
        animationSpec = tween(300),
        label = "timerAlpha"
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val compact = maxHeight < 600.dp
        val diagramHeight = if (compact) 200.dp else 260.dp
        val timerSize = if (compact) 115.dp else 140.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(diagramHeight),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    TeethDiagram(
                        zoneStates = state.zoneStates,
                        currentZoneIndex = state.currentZoneIndex,
                        recentlyCompletedZone = state.recentlyCompletedZone,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = zoneColors[state.currentZoneIndex].copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = state.zoneNames[state.currentZoneIndex],
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = zoneColors[state.currentZoneIndex],
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    if (state.currentAnnouncement.isNotEmpty() && (state.isRunning || state.isPaused)) {
                        Text(
                            text = state.currentAnnouncement,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(start = 8.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = progress,
                        activeColor = zoneColors[state.currentZoneIndex],
                        modifier = Modifier
                            .size(timerSize)
                            .alpha(timerAlpha)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.alpha(timerAlpha)
                    ) {
                        val minutes = state.totalTimeRemaining / 60
                        val seconds = state.totalTimeRemaining % 60
                        Text(
                            text = "%d:%02d".format(minutes, seconds),
                            fontSize = if (compact) 30.sp else 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Zone ${state.currentZoneTimeRemaining}s",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (state.isPaused) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = "PAUSED",
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                ZoneProgressBar(zoneStates = state.zoneStates, currentZoneIndex = state.currentZoneIndex)

                AnimatedVisibility(
                    visible = state.isComplete,
                    enter = fadeIn() + slideInVertically { it / 2 }
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CompletedGreen.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = CompletedGreen, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Great job!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CompletedGreen)
                                Text("Full routine complete.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            ControlButtons(
                state = state,
                onStart = { viewModel.start() },
                onPause = { viewModel.pause() },
                onResume = { viewModel.resume() },
                onReset = { viewModel.reset() },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun ControlButtons(
    state: BrushingState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!state.isRunning && !state.isPaused && !state.isComplete) {
            Button(onClick = onStart, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Text(" Start", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (state.isRunning) {
            FilledTonalButton(onClick = onPause, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Text("Pause", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (state.isPaused) {
            Button(onClick = onResume, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Text("Resume", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (state.isRunning || state.isPaused || state.isComplete) {
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Reset", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun CircularProgressIndicator(
    progress: Float,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Canvas(modifier = modifier) {
        val strokeWidth = 12f
        val radius = (size.minDimension - strokeWidth) / 2f
        val topLeft = Offset((size.width - 2f * radius) / 2f, (size.height - 2f * radius) / 2f)
        val arcSize = Size(2f * radius, 2f * radius)
        drawArc(trackColor, -90f, 360f, false, topLeft, arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
        drawArc(activeColor, -90f, 360f * progress.coerceIn(0f, 1f), false, topLeft, arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
    }
}

@Composable
fun ZoneProgressBar(zoneStates: List<ZoneState>, currentZoneIndex: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().height(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            zoneStates.forEachIndexed { index, zoneState ->
                val color = when (zoneState) {
                    ZoneState.COMPLETED -> CompletedGreen
                    ZoneState.ACTIVE -> zoneColors[index]
                    ZoneState.PENDING -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }
                Box(modifier = Modifier.weight(1f).height(8.dp)) {
                    Surface(shape = RoundedCornerShape(4.dp), color = color, modifier = Modifier.fillMaxSize()) {}
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            zoneShortLabels.forEachIndexed { index, label ->
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = if (index == currentZoneIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (index == currentZoneIndex) zoneColors[index] else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
