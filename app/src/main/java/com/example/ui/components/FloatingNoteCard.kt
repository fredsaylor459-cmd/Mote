package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.DuplicatePair
import com.example.data.ExtractedTask
import com.example.data.MoteNote
import com.example.data.NextActionSuggestion
import com.example.data.NotePaperColor
import com.example.data.NoteType
import com.example.ui.theme.LocalMoteColors
import com.example.ui.theme.MoteMonoStyle
import kotlin.math.roundToInt

fun maskSecret(secret: String): String {
    return if (secret.length <= 6) "••••••"
    else "${secret.take(8)}••••${secret.takeLast(4)}"
}

fun formatRelativeTime(timestampMs: Long): String {
    val diffSec = ((System.currentTimeMillis() - timestampMs) / 1000L).coerceAtLeast(1L)
    return when {
        diffSec < 60 -> "just now"
        diffSec < 3600 -> "${diffSec / 60}m ago"
        diffSec < 86400 -> "${diffSec / 3600}h ago"
        else -> "${diffSec / 86400}d ago"
    }
}

@Composable
fun paperHeaderColor(color: NotePaperColor) = when (color) {
    NotePaperColor.SAGE -> LocalMoteColors.current.noteSage
    NotePaperColor.CREAM -> LocalMoteColors.current.noteCream
    NotePaperColor.ROSE -> LocalMoteColors.current.noteRose
}

@Composable
fun FloatingNoteCard(
    note: MoteNote,
    folderName: String,
    duplicatePair: DuplicatePair?,
    noteTasks: List<ExtractedTask>,
    nextActions: List<NextActionSuggestion>,
    isKeyRevealed: Boolean,
    cardWidth: Dp,
    stageWidthPx: Float,
    stageHeightPx: Float,
    cardWidthPx: Float,
    cardHeightPx: Float,
    onDragStart: () -> Unit,
    onDragLive: (Float, Float) -> Unit,
    onDragEnd: (Float, Float) -> Unit,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onSecretChange: (String) -> Unit,
    onCommandChange: (String) -> Unit,
    onToggleRevealKey: () -> Unit,
    onCopySecret: (String) -> Unit,
    onCopyCommand: (String) -> Unit,
    onMergeDuplicate: (String) -> Unit,
    onPromoteTasks: () -> Unit,
    onTriggerNextAction: (NextActionSuggestion) -> Unit,
    onSetColor: (NotePaperColor) -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val moteColors = LocalMoteColors.current
    var liveX by remember(note.id, note.posX) { mutableFloatStateOf(note.posX) }
    var liveY by remember(note.id, note.posY) { mutableFloatStateOf(note.posY) }

    val maxX = (stageWidthPx - cardWidthPx).coerceAtLeast(0f)
    val maxY = (stageHeightPx - cardHeightPx).coerceAtLeast(0f)
    val clampedX = liveX.coerceIn(0f, maxX)
    val clampedY = liveY.coerceIn(0f, maxY)

    Surface(
        modifier = modifier
            .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
            .width(cardWidth)
            .zIndex(note.zIndex.toFloat())
            .testTag("floating_note_${note.id}"),
        shape = RoundedCornerShape(12.dp),
        color = moteColors.noteCream.copy(alpha = 0.95f),
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            // Draggable Paper Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(paperHeaderColor(note.color))
                    .pointerInput(note.id, maxX, maxY) {
                        detectDragGestures(
                            onDragStart = { onDragStart() },
                            onDragEnd = { onDragEnd(liveX, liveY) },
                            onDragCancel = { onDragEnd(liveX, liveY) }
                        ) { change, dragAmount ->
                            change.consume()
                            liveX = (liveX + dragAmount.x).coerceIn(0f, maxX)
                            liveY = (liveY + dragAmount.y).coerceIn(0f, maxY)
                            onDragLive(liveX, liveY)
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DragIndicator,
                    contentDescription = stringResource(R.string.cd_drag_note),
                    tint = moteColors.noteInk.copy(alpha = 0.55f),
                    modifier = Modifier.size(16.dp)
                )

                if (note.type == NoteType.KEY) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                } else if (note.type == NoteType.TERMINAL) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }

                BasicTextField(
                    value = note.title,
                    onValueChange = onTitleChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(color = moteColors.noteInk),
                    cursorBrush = SolidColor(moteColors.noteInk),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("note_title_input_${note.id}")
                )

                if (duplicatePair != null) {
                    Text(
                        text = "${duplicatePair.score}% dup",
                        style = MoteMonoStyle.copy(fontWeight = FontWeight.SemiBold),
                        color = moteColors.duplicateBadge
                    )
                } else {
                    Text(
                        text = folderName,
                        style = MoteMonoStyle,
                        color = moteColors.noteInk.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onUnpin,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("unpin_note_${note.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_unpin_note),
                        tint = moteColors.noteInk.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

            // Note Body & Specialty Rows
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (note.type == NoteType.KEY) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isKeyRevealed) {
                            BasicTextField(
                                value = note.secret,
                                onValueChange = onSecretChange,
                                singleLine = true,
                                textStyle = MoteMonoStyle.copy(color = moteColors.noteInk),
                                cursorBrush = SolidColor(moteColors.noteInk),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("note_secret_input_${note.id}")
                            )
                        } else {
                            Text(
                                text = maskSecret(note.secret),
                                style = MoteMonoStyle,
                                color = moteColors.noteInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        SmallPillButton(
                            label = if (isKeyRevealed) "Hide" else "Reveal",
                            filled = false,
                            onClick = onToggleRevealKey,
                            modifier = Modifier.testTag("reveal_key_${note.id}")
                        )
                        SmallPillButton(
                            label = "Copy",
                            filled = true,
                            onClick = { onCopySecret(note.secret) },
                            modifier = Modifier.testTag("copy_key_${note.id}")
                        )
                    }
                }

                if (note.type == NoteType.TERMINAL) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(moteColors.terminalBg)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$",
                            style = MoteMonoStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                        BasicTextField(
                            value = note.command,
                            onValueChange = onCommandChange,
                            singleLine = true,
                            textStyle = MoteMonoStyle.copy(color = moteColors.terminalText),
                            cursorBrush = SolidColor(moteColors.terminalText),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("note_cmd_input_${note.id}")
                        )
                        SmallPillButton(
                            label = "Copy",
                            filled = true,
                            onClick = { onCopyCommand(note.command) },
                            modifier = Modifier.testTag("copy_cmd_${note.id}")
                        )
                    }
                }

                BasicTextField(
                    value = note.body,
                    onValueChange = onBodyChange,
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = moteColors.noteInk),
                    cursorBrush = SolidColor(moteColors.noteInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_body_input_${note.id}")
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val primaryAction = nextActions.firstOrNull {
                        it.kind != com.example.data.ActionKind.COPY_KEY &&
                            it.kind != com.example.data.ActionKind.COPY_COMMAND
                    }
                    when {
                        duplicatePair != null -> {
                            SmallPillButton(
                                label = "Merge duplicate",
                                filled = true,
                                isAlert = true,
                                onClick = { onMergeDuplicate(duplicatePair.id) },
                                modifier = Modifier.testTag("merge_dup_${note.id}")
                            )
                        }
                        noteTasks.isNotEmpty() -> {
                            SmallPillButton(
                                label = "Create ${noteTasks.size} task${if (noteTasks.size > 1) "s" else ""}",
                                filled = true,
                                onClick = onPromoteTasks,
                                modifier = Modifier.testTag("promote_tasks_${note.id}")
                            )
                        }
                        primaryAction != null -> {
                            SmallPillButton(
                                label = primaryAction.label,
                                filled = false,
                                onClick = { onTriggerNextAction(primaryAction) },
                                modifier = Modifier.testTag("next_action_${note.id}")
                            )
                        }
                        else -> {
                            Text(
                                text = formatRelativeTime(note.updatedAt),
                                style = MoteMonoStyle,
                                color = moteColors.noteInk.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ColorDot(
                            color = moteColors.noteSage,
                            selected = note.color == NotePaperColor.SAGE,
                            onClick = { onSetColor(NotePaperColor.SAGE) }
                        )
                        ColorDot(
                            color = moteColors.noteCream,
                            selected = note.color == NotePaperColor.CREAM,
                            onClick = { onSetColor(NotePaperColor.CREAM) }
                        )
                        ColorDot(
                            color = moteColors.noteRose,
                            selected = note.color == NotePaperColor.ROSE,
                            onClick = { onSetColor(NotePaperColor.ROSE) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallPillButton(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAlert: Boolean = false
) {
    val moteColors = LocalMoteColors.current
    val container = when {
        isAlert -> moteColors.duplicateBadge
        filled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val content = when {
        isAlert -> moteColors.onDuplicateBadge
        filled -> MaterialTheme.colorScheme.onPrimary
        else -> moteColors.noteInk
    }
    Button(
        onClick = onClick,
        modifier = modifier.height(28.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        border = if (!filled && !isAlert) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ColorDot(
    color: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val moteColors = LocalMoteColors.current
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) moteColors.noteInk else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}
