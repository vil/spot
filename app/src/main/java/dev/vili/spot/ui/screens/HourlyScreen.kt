package dev.vili.spot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vili.spot.R
import dev.vili.spot.data.model.SpotPrice
import dev.vili.spot.ui.viewmodel.SpotViewModel
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@Composable
fun HourlyScreen(
    viewModel: SpotViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prices = uiState.dayPrices
    val isLoading = uiState.isLoading
    val errorMessage = uiState.errorMessage
    val showTaxIncluded = uiState.settings.showTaxIncluded

    val listState = rememberLazyListState()
    val currentIndex = rememberCurrentQuarterIndex(prices)

    LaunchedEffect(currentIndex, prices.size) {
        if (prices.isNotEmpty() && currentIndex in prices.indices) {
            listState.scrollToItem(currentIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Today", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "A clearer look at the day's prices",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (prices.isNotEmpty()) {
                Text(
                    "${prices.size} intervals",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (prices.isNotEmpty()) {
            DayPriceRange(prices = prices, showTaxIncluded = showTaxIncluded)
        }

        if (errorMessage != null && prices.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(prices, key = { _, price -> "${price.dateTime}-${price.rank}" }) { index, price ->
                    PriceRowCard(
                        price = price,
                        previousPrice = prices.getOrNull(index - 1),
                        showTaxIncluded = showTaxIncluded,
                        highlighted = index == currentIndex
                    )
                }

                if (isLoading && prices.isEmpty()) {
                    item {
                        Text(
                            text = "Getting today's prices ready…",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (errorMessage != null && prices.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                text = errorMessage,
                                modifier = Modifier.padding(14.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayPriceRange(prices: List<SpotPrice>, showTaxIncluded: Boolean) {
    val values = prices.map { it.displayedPrice(showTaxIncluded) }
    val low = values.minOrNull() ?: return
    val high = values.maxOrNull() ?: return

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RangeValue(label = "Lowest", value = low, alignEnd = false)
            Spacer(Modifier.width(12.dp))
            RangeValue(label = "Highest", value = high, alignEnd = true)
        }
    }
}

@Composable
private fun RangeValue(label: String, value: Double, alignEnd: Boolean) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "${formatPriceInCents(value)} snt/kWh",
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
private fun PriceRowCard(
    price: SpotPrice,
    previousPrice: SpotPrice?,
    showTaxIncluded: Boolean,
    highlighted: Boolean
) {
    val parsed = runCatching { OffsetDateTime.parse(price.dateTime) }.getOrNull()
    val timeText = parsed?.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())) ?: price.dateTime
    val shownValue = price.displayedPrice(showTaxIncluded)
    val previousValue = previousPrice?.displayedPrice(showTaxIncluded)
    val difference = previousValue?.let { shownValue - it }
    val isLightTheme = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val trendColor = when {
        difference == null || abs(difference) < 0.000001 -> MaterialTheme.colorScheme.onSurfaceVariant
        difference < 0.0 -> if (isLightTheme) Color(0xFF1B5E20) else Color(0xFF81C784)
        else -> if (isLightTheme) Color(0xFFB3261E) else Color(0xFFFFB4AB)
    }
    val trendText = when {
        difference == null -> "First interval"
        abs(difference) < 0.000001 -> "– Steady"
        difference < 0.0 -> "${formatPriceInCents(abs(difference))} snt cheaper"
        else -> "${formatPriceInCents(difference)} snt higher"
    }
    val backgroundColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = trendColor.copy(alpha = 0.12f)
                ) {
                    if (difference != null && abs(difference) >= 0.000001) {
                        val isDropping = difference < 0.0
                        Icon(
                            painter = painterResource(
                                id = if (isDropping) {
                                    R.drawable.ic_price_arrow_down
                                } else {
                                    R.drawable.ic_price_arrow_up
                                }
                            ),
                            contentDescription = if (isDropping) "Price went down" else "Price went up",
                            modifier = Modifier
                                .padding(7.dp)
                                .size(22.dp),
                            tint = trendColor
                        )
                    } else {
                        Text(
                            text = if (difference == null) "•" else "–",
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.titleMedium,
                            color = trendColor
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(timeText, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (highlighted) "Now" else trendText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (highlighted) MaterialTheme.colorScheme.primary else trendColor
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatPriceInCents(shownValue),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "snt/kWh",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun rememberCurrentQuarterIndex(prices: List<SpotPrice>): Int {
    if (prices.isEmpty()) return -1

    val now = OffsetDateTime.now()
    val todayDate = now.toLocalDate()
    val nowMin = now.hour * 60 + now.minute
    var bestIndex = 0
    var bestDistance = Int.MAX_VALUE

    prices.forEachIndexed { index, price ->
        val dateTime = runCatching { OffsetDateTime.parse(price.dateTime) }.getOrNull()
            ?: return@forEachIndexed
        if (dateTime.toLocalDate() != todayDate) return@forEachIndexed

        val itemMin = dateTime.hour * 60 + dateTime.minute
        val distance = abs(itemMin - nowMin)
        if (distance < bestDistance) {
            bestDistance = distance
            bestIndex = index
        }
    }

    return bestIndex
}

private fun SpotPrice.displayedPrice(showTaxIncluded: Boolean): Double =
    if (showTaxIncluded) priceWithTax else priceNoTax

private fun formatPriceInCents(valueInEuros: Double): String =
    String.format(Locale.getDefault(), "%.3f", valueInEuros * 100.0)
