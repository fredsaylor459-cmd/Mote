package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BackgroundApp
import com.example.data.MoteSeedData
import com.example.data.NextActionSuggestion
import com.example.data.NotePaperColor
import com.example.data.NoteType
import com.example.data.PlanTier
import com.example.ui.MoteUiState
import com.example.ui.components.AiConnectionLinesCanvas
import com.example.ui.components.DottedGridCanvasBackground
import com.example.ui.components.FloatingNoteCard
import com.example.ui.components.SimulatedBackgroundAppCard
import com.example.ui.theme.LocalMoteColors
import com.example.ui.theme.MoteMonoStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CanvasScreen(
    uiState: MoteUiState,
    onSwitchBgApp: (BackgroundApp) -> Unit,
    onOpenComposer: (NoteType) -> Unit,
    onOpenOverlay: () -> Unit,
    onOpenCheckout: () -> Unit,
    onBringToFront: (String) -> Unit,
    onUpdatePosition: (String, Float, Float) -> Unit,
    onUpdateTitle: (String, String) -> Unit,
    onUpdateBody: (String, String) -> Unit,
    onUpdateSecret: (String, String) -> Unit,
    onUpdateCommand: (String, String) -> Unit,
    onToggleRevealKey: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onMergeDuplicate: (String) -> Unit,
    onPromoteTasks: () -> Unit,
    onTriggerNextAction: (NextActionSuggestion) -> Unit,
    onSetColor: (String, NotePaperColor) -> Unit,
    onUnpin: (String) -> Unit,
    onAutoGroup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val moteColors = LocalMoteColors.current
    val count = uiState.notes.size
    val meterLabel = if (uiState.planTier == PlanTier.STARTER) {
        "$count/${MoteSeedData.FREE_NOTE_LIMIT} free"
    } else {
        "$count notes · Unlimited"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Editorial Tag + Live Stat Pill Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = moteColors.noteSage,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "AI watching $count note${if (count == 1) "" else "s"} · ${uiState.analysis.tasks.size} task${if (uiState.analysis.tasks.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = moteColors.noteInk
                    )
                }
            }

            Surface(
                onClick = onOpenCheckout,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("canvas_plan_pill")
            ) {
                Text(
                    text = "${uiState.planTier.displayName} · $meterLabel",
                    style = MoteMonoStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Quick Action Row
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenOverlay,
                shape = CircleShape,
                modifier = Modifier.testTag("open_live_overlay_button")
            ) {
                Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Live Overlay")
            }
            OutlinedButton(
                onClick = { onOpenComposer(NoteType.STANDARD) },
                shape = CircleShape,
                modifier = Modifier.testTag("new_sticky_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text("Sticky")
            }
            OutlinedButton(
                onClick = { onOpenComposer(NoteType.KEY) },
                shape = CircleShape,
                modifier = Modifier.testTag("new_key_button")
            ) {
                Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text("Key")
            }
            OutlinedButton(
                onClick = { onOpenComposer(NoteType.TERMINAL) },
                shape = CircleShape,
                modifier = Modifier.testTag("new_terminal_button")
            ) {
                Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text("Terminal")
            }
        }

        // Interactive Floating Stage Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 1.dp
        ) {
            Column {
                // Stage App Switcher Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BackgroundApp.entries.forEach { app ->
                            val active = uiState.activeBgApp == app
                            FilterChip(
                                selected = active,
                                onClick = { onSwitchBgApp(app) },
                                label = { Text(app.label, style = MaterialTheme.typography.labelSmall) },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("bg_app_chip_${app.name.lowercase()}")
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenOverlay,
                        modifier = Modifier.testTag("expand_stage_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = "Expand live overlay",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Draggable Floating Notes Stage
                FloatingNotesStage(
                    uiState = uiState,
                    stageHeightDp = 460.dp,
                    onBringToFront = onBringToFront,
                    onUpdatePosition = onUpdatePosition,
                    onUpdateTitle = onUpdateTitle,
                    onUpdateBody = onUpdateBody,
                    onUpdateSecret = onUpdateSecret,
                    onUpdateCommand = onUpdateCommand,
                    onToggleRevealKey = onToggleRevealKey,
                    onCopyText = onCopyText,
                    onMergeDuplicate = onMergeDuplicate,
                    onPromoteTasks = onPromoteTasks,
                    onTriggerNextAction = onTriggerNextAction,
                    onSetColor = onSetColor,
                    onUnpin = onUnpin
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Drag headers · Edit inline · Dashed = AI links",
                        style = MoteMonoStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onAutoGroup,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("stage_auto_group_button")
                    ) {
                        Icon(Icons.Default.Workspaces, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Auto-Group", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingNotesStage(
    uiState: MoteUiState,
    stageHeightDp: androidx.compose.ui.unit.Dp,
    onBringToFront: (String) -> Unit,
    onUpdatePosition: (String, Float, Float) -> Unit,
    onUpdateTitle: (String, String) -> Unit,
    onUpdateBody: (String, String) -> Unit,
    onUpdateSecret: (String, String) -> Unit,
    onUpdateCommand: (String, String) -> Unit,
    onToggleRevealKey: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onMergeDuplicate: (String) -> Unit,
    onPromoteTasks: () -> Unit,
    onTriggerNextAction: (NextActionSuggestion) -> Unit,
    onSetColor: (String, NotePaperColor) -> Unit,
    onUnpin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val livePositions = remember { mutableStateMapOf<String, Offset>() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(stageHeightDp)
    ) {
        val stageWidthPx = with(density) { maxWidth.toPx() }
        val stageHeightPx = with(density) { maxHeight.toPx() }
        val cardWidthDp = if (maxWidth < 420.dp) 232.dp else 264.dp
        val cardWidthPx = with(density) { cardWidthDp.toPx() }
        val approxCardHeightPx = with(density) { 172.dp.toPx() }

        DottedGridCanvasBackground()

        SimulatedBackgroundAppCard(
            activeApp = uiState.activeBgApp,
            modifier = Modifier.padding(14.dp)
        )

        AiConnectionLinesCanvas(
            notes = uiState.pinnedNotes,
            livePositions = livePositions,
            links = uiState.analysis.links,
            duplicates = uiState.analysis.duplicates,
            cardWidthPx = cardWidthPx,
            cardHeightPx = approxCardHeightPx
        )

        uiState.pinnedNotes.forEach { note ->
            val dup = uiState.analysis.duplicates.firstOrNull {
                it.primaryId == note.id || it.duplicateId == note.id
            }
            val noteTasks = uiState.analysis.tasks.filter { it.noteId == note.id }
            val actions = uiState.analysis.nextActions[note.id].orEmpty()
            val folder = uiState.analysis.folders[note.id] ?: "General"

            FloatingNoteCard(
                note = note,
                folderName = folder,
                duplicatePair = dup,
                noteTasks = noteTasks,
                nextActions = actions,
                isKeyRevealed = note.id in uiState.revealedKeyIds,
                cardWidth = cardWidthDp,
                stageWidthPx = stageWidthPx,
                stageHeightPx = stageHeightPx,
                cardWidthPx = cardWidthPx,
                cardHeightPx = approxCardHeightPx,
                onDragStart = { onBringToFront(note.id) },
                onDragLive = { x, y -> livePositions[note.id] = Offset(x, y) },
                onDragEnd = { x, y ->
                    livePositions[note.id] = Offset(x, y)
                    onUpdatePosition(note.id, x, y)
                },
                onTitleChange = { onUpdateTitle(note.id, it) },
                onBodyChange = { onUpdateBody(note.id, it) },
                onSecretChange = { onUpdateSecret(note.id, it) },
                onCommandChange = { onUpdateCommand(note.id, it) },
                onToggleRevealKey = { onToggleRevealKey(note.id) },
                onCopySecret = { onCopyText(it, "API key copied to clipboard") },
                onCopyCommand = { onCopyText(it, "Terminal command copied") },
                onMergeDuplicate = onMergeDuplicate,
                onPromoteTasks = onPromoteTasks,
                onTriggerNextAction = onTriggerNextAction,
                onSetColor = { onSetColor(note.id, it) },
                onUnpin = { onUnpin(note.id) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveOverlayModal(
    uiState: MoteUiState,
    onClose: () -> Unit,
    onSwitchBgApp: (BackgroundApp) -> Unit,
    onOpenComposer: (NoteType) -> Unit,
    onAutoGroup: () -> Unit,
    onToggleCopilot: (Boolean) -> Unit,
    onBringToFront: (String) -> Unit,
    onUpdatePosition: (String, Float, Float) -> Unit,
    onUpdateTitle: (String, String) -> Unit,
    onUpdateBody: (String, String) -> Unit,
    onUpdateSecret: (String, String) -> Unit,
    onUpdateCommand: (String, String) -> Unit,
    onToggleRevealKey: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onMergeDuplicate: (String) -> Unit,
    onPromoteTasks: () -> Unit,
    onTriggerNextAction: (NextActionSuggestion) -> Unit,
    onSetColor: (String, NotePaperColor) -> Unit,
    onUnpin: (String) -> Unit,
    onPinNote: (String) -> Unit,
    onToggleTaskDone: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onClose)

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // Overlay Dock Header
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    tonalElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Mote Live Overlay",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onToggleCopilot(true) },
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier.height(36.dp).testTag("overlay_copilot_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Copilot", style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier.testTag("close_overlay_button")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close overlay")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BackgroundApp.entries.forEach { app ->
                                FilterChip(
                                    selected = uiState.activeBgApp == app,
                                    onClick = { onSwitchBgApp(app) },
                                    label = { Text(app.label, style = MaterialTheme.typography.labelSmall) },
                                    shape = CircleShape
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Button(
                                onClick = { onOpenComposer(NoteType.STANDARD) },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Note", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = onAutoGroup,
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Workspaces, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Group", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    FloatingNotesStage(
                        uiState = uiState,
                        stageHeightDp = maxHeight,
                        onBringToFront = onBringToFront,
                        onUpdatePosition = onUpdatePosition,
                        onUpdateTitle = onUpdateTitle,
                        onUpdateBody = onUpdateBody,
                        onUpdateSecret = onUpdateSecret,
                        onUpdateCommand = onUpdateCommand,
                        onToggleRevealKey = onToggleRevealKey,
                        onCopyText = onCopyText,
                        onMergeDuplicate = onMergeDuplicate,
                        onPromoteTasks = onPromoteTasks,
                        onTriggerNextAction = onTriggerNextAction,
                        onSetColor = onSetColor,
                        onUnpin = onUnpin
                    )
                }
            }
        }

        if (uiState.isCopilotSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = { onToggleCopilot(false) }
            ) {
                OverlayCopilotSheetContent(
                    uiState = uiState,
                    onMergeDuplicate = onMergeDuplicate,
                    onToggleTaskDone = onToggleTaskDone,
                    onPinNote = onPinNote
                )
            }
        }
    }
}

@Composable
private fun OverlayCopilotSheetContent(
    uiState: MoteUiState,
    onMergeDuplicate: (String) -> Unit,
    onToggleTaskDone: (String) -> Unit,
    onPinNote: (String) -> Unit
) {
    val moteColors = LocalMoteColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("AI Synthesis Copilot", style = MaterialTheme.typography.titleLarge)
        }

        if (uiState.analysis.duplicates.isNotEmpty()) {
            Text(
                text = "DUPLICATES DETECTED",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            uiState.analysis.duplicates.forEach { dup ->
                val p = uiState.notes.find { it.id == dup.primaryId }
                val s = uiState.notes.find { it.id == dup.duplicateId }
                if (p != null && s != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = moteColors.noteRose,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(s.title, style = MaterialTheme.typography.titleMedium, color = moteColors.noteInk)
                                Text("${dup.score}% dup", style = MoteMonoStyle, color = moteColors.duplicateBadge)
                            }
                            Text(
                                text = "Matches \"${p.title}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = moteColors.noteInk.copy(alpha = 0.8f)
                            )
                            Button(
                                onClick = { onMergeDuplicate(dup.id) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = moteColors.duplicateBadge)
                            ) {
                                Text("Merge into primary")
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "AI CLUSTERS (${uiState.analysis.clusters.size})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        uiState.analysis.clusters.forEach { cluster ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(cluster.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = cluster.noteIds.mapNotNull { id -> uiState.notes.find { it.id == id }?.title }.joinToString(" · "),
                        style = MoteMonoStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Text(
            text = "EXTRACTED TASKS (${uiState.analysis.tasks.size})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        uiState.analysis.tasks.forEach { task ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = task.done,
                        onCheckedChange = { onToggleTaskDone(task.key) }
                    )
                    Text(
                        text = task.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        val unpinned = uiState.notes.filter { !it.pinned }
        Text(
            text = "SAVED IN FILE SYSTEM (${unpinned.size})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        unpinned.forEach { note ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = uiState.analysis.folders[note.id] ?: "General",
                            style = MoteMonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { onPinNote(note.id) },
                        shape = CircleShape
                    ) {
                        Text("Float")
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
