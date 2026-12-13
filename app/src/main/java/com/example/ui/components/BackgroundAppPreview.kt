package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.BackgroundApp
import com.example.data.DuplicatePair
import com.example.data.MoteNote
import com.example.data.NoteLink
import com.example.ui.theme.LocalMoteColors
import com.example.ui.theme.MoteMonoStyle
import kotlin.math.min

@Composable
fun DottedGridCanvasBackground(modifier: Modifier = Modifier) {
    val dotColor = LocalMoteColors.current.gridDot
    Canvas(modifier = modifier.fillMaxSize()) {
        val spacing = 20.dp.toPx()
        val radius = 1.1.dp.toPx()
        var x = spacing / 2f
        while (x < size.width) {
            var y = spacing / 2f
            while (y < size.height) {
                drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                y += spacing
            }
            x += spacing
        }
    }
}

@Composable
fun AiConnectionLinesCanvas(
    notes: List<MoteNote>,
    livePositions: Map<String, Offset>,
    links: Map<String, List<NoteLink>>,
    duplicates: List<DuplicatePair>,
    cardWidthPx: Float,
    cardHeightPx: Float,
    modifier: Modifier = Modifier
) {
    val primaryLinkColor = MaterialTheme.colorScheme.primary
    val duplicateLinkColor = LocalMoteColors.current.duplicateBadge
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val centers = notes.associate { note ->
            val pos = livePositions[note.id] ?: Offset(note.posX, note.posY)
            note.id to Offset(pos.x + cardWidthPx / 2f, pos.y + cardHeightPx / 2f)
        }
        val seenPairs = hashSetOf<String>()

        for ((idA, centerA) in centers) {
            for (link in links[idA].orEmpty()) {
                val idB = link.targetId
                val centerB = centers[idB] ?: continue
                val key = if (idA < idB) "${idA}__$idB" else "${idB}__$idA"
                if (!seenPairs.add(key)) continue

                val isDup = duplicates.any {
                    (it.primaryId == idA && it.duplicateId == idB) ||
                        (it.primaryId == idB && it.duplicateId == idA)
                }
                val strokeColor = if (isDup) duplicateLinkColor else primaryLinkColor
                val midX = (centerA.x + centerB.x) / 2f
                val ctrlY = min(centerA.y, centerB.y) - 36f

                val path = Path().apply {
                    moveTo(centerA.x, centerA.y)
                    quadraticTo(midX, ctrlY, centerB.x, centerB.y)
                }
                drawPath(
                    path = path,
                    color = strokeColor.copy(alpha = 0.65f),
                    style = Stroke(width = 3.5f, pathEffect = dashEffect)
                )
                drawCircle(
                    color = strokeColor.copy(alpha = 0.8f),
                    radius = 5.5f,
                    center = Offset(midX, (centerA.y + centerB.y) / 2f - 18f)
                )
            }
        }
    }
}

@Composable
fun SimulatedBackgroundAppCard(
    activeApp: BackgroundApp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (activeApp) {
                BackgroundApp.MAIL -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mail,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Inbox — Elena Vance",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Text(
                            text = "10:42 AM",
                            style = MoteMonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Re: Northstar Freight Q1 Rate Lock",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "We can hold the $4,280/container rate through Friday 4 PM EST if the signed addendum arrives today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniCell("Northstar", Modifier.weight(1f))
                        MiniCell("$42,800", Modifier.weight(1f))
                        MiniCell("Pending", Modifier.weight(1f), highlightAlert = true)
                    }
                }

                BackgroundApp.SHEETS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TableChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Q1_Freight_Rates.xlsx",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Text(
                            text = "Auto-saved",
                            style = MoteMonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniCell("Carrier", Modifier.weight(1f), bold = true)
                        MiniCell("Rate", Modifier.weight(1f), bold = true)
                        MiniCell("Deadline", Modifier.weight(1f), bold = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniCell("Northstar", Modifier.weight(1f))
                        MiniCell("$4,280", Modifier.weight(1f))
                        MiniCell("Fri 4 PM", Modifier.weight(1f), highlightAlert = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniCell("Pacific Line", Modifier.weight(1f))
                        MiniCell("$4,610", Modifier.weight(1f))
                        MiniCell("Next Tue", Modifier.weight(1f))
                    }
                }

                BackgroundApp.TERMINAL -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "mote-edge / webhook.ts",
                                style = MoteMonoStyle
                            )
                        }
                        Text(
                            text = "main · clean",
                            style = MoteMonoStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = """export async function verifyNorthstarEDI(req: Request) {
  const sig = req.headers.get("x-northstar-key");
  return sig ? Response.json({ ok: true }) : new Response("401");
}""",
                        style = MoteMonoStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniCell(
    text: String,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
    highlightAlert: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (bold) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Text(
            text = text,
            style = MoteMonoStyle,
            color = if (highlightAlert) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            maxLines = 1
        )
    }
}
