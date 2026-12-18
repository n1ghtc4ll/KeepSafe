package com.example.cardioproject.workout.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardioproject.core.ui.theme.HeartRateZoneContainers
import com.example.cardioproject.settings.domain.model.HeartRateZone
import com.example.cardioproject.workout.presentation.util.getZoneColorForBpm

@Composable
fun HeartRateCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    heartRate: Int?,
    zones: List<HeartRateZone>
) {
    val zoneColor = getZoneColorForBpm(heartRate, zones)
    val targetColor = HeartRateZoneContainers[zoneColor] ?: MaterialTheme.colorScheme.surfaceContainer
    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(500)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = animatedColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val rateText = heartRate?.toString() ?: "–"
            val rateStyle = MaterialTheme.typography.displayLarge.copy(
                fontSize = 120.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 110.sp
            )
            val outlineWidth = with(LocalDensity.current) { 4.dp.toPx() }

            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = rateText,
                    modifier = Modifier.clearAndSetSemantics {},
                    color = Color.Black,
                    style = rateStyle.copy(
                        drawStyle = Stroke(width = outlineWidth, join = StrokeJoin.Round)
                    )
                )
                Text(text = rateText, color = Color.White, style = rateStyle)
            }

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .padding(vertical = 4.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
            )

            Text(
                text = "уд/мин",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
