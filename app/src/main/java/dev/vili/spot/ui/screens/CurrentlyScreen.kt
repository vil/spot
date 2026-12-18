package dev.vili.spot.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vili.spot.data.model.SpotPrice
import dev.vili.spot.ui.viewmodel.SpotViewModel
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CurrentlyScreen(
    viewModel: SpotViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val current = uiState.currentPrice
    val isLoading = uiState.isLoading
    val showTaxIncluded = uiState.settings.showTaxIncluded
    val errorMessage = uiState.errorMessage
    val todayPrices = uiState.dayPrices
    val currentQuarterTime = rememberCurrentQuarterTime()

    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.settings.showElectricityEmojis) {
            FallingElectricityEmojis(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Currently",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "A little clarity for your energy costs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (current != null) {
                    val shownPrice = current.displayedPrice(showTaxIncluded)
                    val contextMessage = priceContextMessage(
                        currentPrice = shownPrice,
                        prices = todayPrices,
                        showTaxIncluded = showTaxIncluded
                    )

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
                    ) {
                        Text(
                            text = "PRICE FOR $currentQuarterTime",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = formatPriceInCents(shownPrice),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "snt per kWh",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (showTaxIncluded) "Including tax" else "Before tax",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (contextMessage != null) {
                        Spacer(Modifier.height(24.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
                        ) {
                            Text(
                                text = contextMessage,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Checking the latest price…",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Your update will be ready in a moment.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "We couldn't get the latest price just now.",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    if (errorMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (errorMessage != null && current != null) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private data class EmojiParticle(
    val emoji: String,
    val xFraction: Float,
    val startProgress: Float,
    val durationMillis: Int,
    val size: Int
)

@Composable
private fun FallingElectricityEmojis(modifier: Modifier = Modifier) {
    val particles = listOf(
        EmojiParticle("⚡", 0.08f, -0.15f, 8200, 22),
        EmojiParticle("💡", 0.76f, 0.12f, 10300, 20),
        EmojiParticle("🔌", 0.34f, 0.38f, 9000, 21),
        EmojiParticle("⚡", 0.91f, -0.04f, 11500, 18),
        EmojiParticle("🔋", 0.16f, 0.56f, 9800, 19),
        EmojiParticle("💡", 0.59f, -0.22f, 10800, 22),
        EmojiParticle("🔌", 0.84f, 0.72f, 9400, 18),
        EmojiParticle("⚡", 0.44f, 0.82f, 12000, 20)
    )
    val transition = rememberInfiniteTransition(label = "electricity emoji rain")

    BoxWithConstraints(modifier = modifier) {
        particles.forEachIndexed { index, particle ->
            val progress by transition.animateFloat(
                initialValue = particle.startProgress,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = particle.durationMillis,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "electricity emoji $index"
            )
            Text(
                text = particle.emoji,
                modifier = Modifier
                    .offset(
                        x = maxWidth * particle.xFraction,
                        y = maxHeight * progress
                    )
                    .graphicsLayer { alpha = 0.22f },
                fontSize = particle.size.sp
            )
        }
    }
}

private fun priceContextMessage(
    currentPrice: Double,
    prices: List<SpotPrice>,
    showTaxIncluded: Boolean
): String? {
    val average = prices
        .map { it.displayedPrice(showTaxIncluded) }
        .takeIf { it.isNotEmpty() }
        ?.average()
        ?: return null
    val difference = currentPrice - average

    return when {
        difference < -0.005 -> "Below today's average — a nice lower-price window."
        difference > 0.005 -> "Above today's average. Prices can change again soon."
        else -> "Around today's average. We'll keep this easy to check."
    }
}

private fun SpotPrice.displayedPrice(showTaxIncluded: Boolean): Double =
    if (showTaxIncluded) priceWithTax else priceNoTax

@Composable
private fun rememberCurrentQuarterTime(): String {
    val quarterStart by produceState(initialValue = currentQuarterStart(LocalDateTime.now())) {
        while (true) {
            val now = LocalDateTime.now()
            val secondsUntilNextQuarter = (15 - now.minute % 15) * 60 - now.second
            val millisecondsUntilNextQuarter = secondsUntilNextQuarter * 1_000L - now.nano / 1_000_000
            delay(millisecondsUntilNextQuarter.coerceAtLeast(1L).milliseconds)
            value = currentQuarterStart(LocalDateTime.now())
        }
    }

    return quarterStart.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
}

private fun currentQuarterStart(time: LocalDateTime): LocalDateTime =
    time.withMinute(time.minute / 15 * 15)
        .withSecond(0)
        .withNano(0)

private fun formatPriceInCents(valueInEuros: Double): String =
    String.format(Locale.getDefault(), "%.3f", valueInEuros * 100.0)
