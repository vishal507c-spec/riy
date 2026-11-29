package com.vishal.riy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Shared visual tokens — one source of truth for spacing and radii. */
object AppUI {
    val ScreenPadding = 20.dp
    val SectionGap = 14.dp
    val CardRadius = RoundedCornerShape(18.dp)
    val PillRadius = RoundedCornerShape(999.dp)
}

/** A standard elevated surface used by every section. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    container: Color = colorScheme.surfaceVariant,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AppUI.CardRadius,
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            content = content,
        )
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        style = typography.labelLarge,
        color = colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
    )
}

/** A single honest status line: dot + label + supporting text. */
@Composable
fun StatusLine(label: String, detail: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = detail, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
        }
    }
}

/** A metric tile for the tracker's four real numbers. */
@Composable
fun MetricTile(label: String, value: Int, caption: String, accent: Color) {
    SectionCard {
        MetricCell(label = label, value = value, caption = caption, accent = accent)
    }
}

/**
 * Borderless metric cell — used inside a single grouped card so the dashboard
 * shows four numbers as ONE calm surface instead of four competing cards.
 */
@Composable
fun MetricCell(label: String, value: Int, caption: String, accent: Color) {
    Text(text = label, style = typography.labelMedium, color = colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    Text(
        text = value.toString(),
        style = typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = accent,
    )
    Spacer(Modifier.height(2.dp))
    Text(text = caption, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
}
