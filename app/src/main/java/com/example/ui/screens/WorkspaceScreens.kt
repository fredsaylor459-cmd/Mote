package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActionKind
import com.example.data.MoteNote
import com.example.data.NextActionSuggestion
import com.example.data.NotePaperColor
import com.example.data.NoteType
import com.example.data.PlanTier
import com.example.ui.MoteUiState
import com.example.ui.components.maskSecret
import com.example.ui.theme.LocalMoteColors
import com.example.ui.theme.MoteMonoStyle

@Composable
fun AiBoardScreen(
    uiState: MoteUiState,
    onRefreshSynthesis: () -> Unit,
    onMergeDuplicate: (String) -> Unit,
    onToggleRevealKey: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val moteColors = LocalMoteColors.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            FirebaseRequiredAiNoticeCard(
                noticeText = uiState.firebaseNoticeText,
                synthesisSummary = uiState.synthesisPreview?.summary,
                isSynthesizing = uiState.isSynthesizing,
                onRefresh = onRefreshSynthesis
            )
        }

        item {
            Text(
                text = "Duplicate Radar",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (uiState.analysis.duplicates.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "No duplicate notes detected across your workspace.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            items(uiState.analysis.duplicates, key = { it.id }) { dup ->
                val p = uiState.notes.find { it.id == dup.primaryId }
                val s = uiState.notes.find { it.id == dup.duplicateId }
                if (p != null && s != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = moteColors.noteRose,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("duplicate_pair_card_${dup.id}")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = moteColors.duplicateBadge
                                ) {
                                    Text(
                                        text = "${dup.score}% match",
                                        style = MoteMonoStyle,
                                        color = moteColors.onDuplicateBadge,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "\"${p.title}\" ↔ \"${s.title}\"",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = moteColors.noteInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "Shared keywords: ${dup.sharedTerms.joinToString(", ").ifEmpty { "overlapping intent" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = moteColors.noteInk.copy(alpha = 0.8f)
                            )
                            Button(
                                onClick = { onMergeDuplicate(dup.id) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = moteColors.duplicateBadge,
                                    contentColor = moteColors.onDuplicateBadge
                                ),
                                modifier = Modifier.testTag("board_merge_btn_${dup.id}")
                            ) {
                                Text("Merge duplicate")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Semantic AI Clusters (${uiState.analysis.clusters.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(uiState.analysis.clusters, key = { it.id }) { cluster ->
            val clusterNotes = cluster.noteIds.mapNotNull { id -> uiState.notes.find { it.id == id } }
            if (clusterNotes.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Workspaces, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(cluster.name, style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = "${clusterNotes.size} note${if (clusterNotes.size > 1) "s" else ""}",
                                style = MoteMonoStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        clusterNotes.forEach { note ->
                            BoardNoteMiniCard(
                                note = note,
                                folderName = uiState.analysis.folders[note.id] ?: "General",
                                showFolderBadge = false,
                                isRevealed = note.id in uiState.revealedKeyIds,
                                linkedTerms = uiState.analysis.links[note.id].orEmpty().firstOrNull()?.sharedTerms.orEmpty(),
                                onToggleRevealKey = { onToggleRevealKey(note.id) },
                                onCopyText = onCopyText,
                                onTogglePin = { onTogglePin(note.id) },
                                onDelete = { onDeleteNote(note.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TasksScreen(
    uiState: MoteUiState,
    onToggleTaskDone: (String) -> Unit,
    onTriggerNextAction: (NextActionSuggestion) -> Unit,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val moteColors = LocalMoteColors.current
    val allActions = uiState.notes.flatMap { note ->
        uiState.analysis.nextActions[note.id].orEmpty()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Extracted Tasks", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Auto-parsed from sticky notes with deadlines & source links",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (uiState.analysis.tasks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "Write action items (e.g. \"Send invoice tomorrow\") inside any sticky note to auto-extract tasks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.analysis.tasks, key = { it.key }) { task ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    onClick = { onToggleTaskDone(task.key) },
                    modifier = Modifier.testTag("task_item_${task.noteId}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = task.done,
                            onCheckedChange = { onToggleTaskDone(task.key) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Source: ${task.noteTitle}",
                                style = MoteMonoStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (task.deadline != null) {
                            Surface(
                                shape = CircleShape,
                                color = moteColors.noteSage
                            ) {
                                Text(
                                    text = task.deadline,
                                    style = MoteMonoStyle,
                                    color = moteColors.noteInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("AI Suggested Next Actions", style = MaterialTheme.typography.titleLarge)
            }
        }

        items(allActions, key = { it.id }) { action ->
            Surface(
                onClick = {
                    val note = uiState.notes.find { it.id == action.noteId }
                    when (action.kind) {
                        ActionKind.COPY_KEY -> if (note != null) onCopyText(note.secret, "API key copied to clipboard")
                        ActionKind.COPY_COMMAND -> if (note != null) onCopyText(note.command, "Terminal command copied")
                        else -> onTriggerNextAction(action)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                color = moteColors.noteSage.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("suggested_action_${action.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        val icon = when (action.kind) {
                            ActionKind.COPY_KEY -> Icons.Default.Key
                            ActionKind.COPY_COMMAND -> Icons.Default.Terminal
                            ActionKind.DRAFT_EMAIL -> Icons.Default.Mail
                            ActionKind.CALENDAR_BLOCK -> Icons.Default.AutoAwesome
                        }
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = action.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = moteColors.noteInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FilesScreen(
    uiState: MoteUiState,
    onSearchChange: (String) -> Unit,
    onSelectFolder: (String) -> Unit,
    onOpenComposer: (NoteType) -> Unit,
    onToggleRevealKey: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val folders = listOf("All", "Build", "Misc", "General", "Key Notes", "Terminal Notes")
    val query = uiState.searchQuery.trim().lowercase()
    val filteredNotes = uiState.notes.filter { note ->
        val folder = uiState.analysis.folders[note.id] ?: "General"
        val matchesFolder = uiState.activeFolder == "All" || folder == uiState.activeFolder
        val matchesQuery = query.isEmpty() ||
            "${note.title} ${note.body} ${note.command} $folder".lowercase().contains(query)
        matchesFolder && matchesQuery
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notes File System", style = MaterialTheme.typography.titleLarge)
                OutlinedButton(
                    onClick = { onOpenComposer(NoteType.STANDARD) },
                    shape = CircleShape,
                    modifier = Modifier.testTag("files_new_note_btn")
                ) {
                    Text("+ New")
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Filter notes, keys, commands...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().testTag("files_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                folders.forEach { folder ->
                    val count = if (folder == "All") {
                        uiState.notes.size
                    } else {
                        uiState.notes.count { uiState.analysis.folders[it.id] == folder }
                    }
                    FilterChip(
                        selected = uiState.activeFolder == folder,
                        onClick = { onSelectFolder(folder) },
                        label = { Text("$folder ($count)", style = MaterialTheme.typography.labelSmall) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LocalMoteColors.current.noteSage,
                            selectedLabelColor = LocalMoteColors.current.noteInk
                        ),
                        modifier = Modifier.testTag("folder_chip_$folder")
                    )
                }
            }
        }

        if (filteredNotes.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "No notes in ${uiState.activeFolder} matching your filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(20.dp)
                    )
                }
            }
        } else {
            items(filteredNotes, key = { it.id }) { note ->
                BoardNoteMiniCard(
                    note = note,
                    folderName = uiState.analysis.folders[note.id] ?: "General",
                    showFolderBadge = true,
                    isRevealed = note.id in uiState.revealedKeyIds,
                    linkedTerms = uiState.analysis.links[note.id].orEmpty().firstOrNull()?.sharedTerms.orEmpty(),
                    onToggleRevealKey = { onToggleRevealKey(note.id) },
                    onCopyText = onCopyText,
                    onTogglePin = { onTogglePin(note.id) },
                    onDelete = { onDeleteNote(note.id) }
                )
            }
        }
    }
}

@Composable
fun PlansScreen(
    uiState: MoteUiState,
    onOpenCheckout: (PlanTier) -> Unit,
    onOpenOverlay: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val moteColors = LocalMoteColors.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("First 5 notes free. Scale with Business.", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Try floating sticky notes free on your first 5 notes. Upgrade to Business for unlimited notes and full synthesis.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Starter Card
        item {
            PlanTierCard(
                title = "Starter",
                subtitle = "First 5 notes free",
                price = "$0",
                period = "/ first 5 notes",
                badge = if (uiState.planTier == PlanTier.STARTER) "Current" else null,
                highlighted = false,
                bullets = listOf(
                    "Up to 5 floating sticky notes free",
                    "AI grouping & duplicate alerts",
                    "Build, Misc & General folders"
                ),
                buttonLabel = "Start with 5 free notes",
                onClick = onOpenOverlay
            )
        }

        // Business ($10/mo) Card
        item {
            PlanTierCard(
                title = "Business",
                subtitle = "Full 2027 AI synthesis",
                price = "$10",
                period = "/ month",
                badge = if (uiState.planTier == PlanTier.BUSINESS) "Active Plan" else "Popular",
                highlighted = true,
                bullets = listOf(
                    "Unlimited notes & local vault",
                    "Auto-tasks, next-action drafts & links",
                    "One-click duplicate merge across apps",
                    "Unlimited AI-sorted file folders"
                ),
                buttonLabel = if (uiState.planTier == PlanTier.BUSINESS) "Business Active" else "Get Business — $10/mo",
                onClick = { onOpenCheckout(PlanTier.BUSINESS) }
            )
        }

        // Team Ops Card
        item {
            PlanTierCard(
                title = "Team Ops",
                subtitle = "Shared AI note graph",
                price = "$15",
                period = "/ seat / mo",
                badge = if (uiState.planTier == PlanTier.TEAM) "Active Plan" else null,
                highlighted = false,
                bullets = listOf(
                    "Everything in Business",
                    "Shared note clusters & task handoffs",
                    "Team duplicate detection"
                ),
                buttonLabel = if (uiState.planTier == PlanTier.TEAM) "Team Ops Active" else "Set up Team Ops",
                onClick = { onOpenCheckout(PlanTier.TEAM) }
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = moteColors.noteCream,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Restore initial 4 demo notes", style = MaterialTheme.typography.titleMedium, color = moteColors.noteInk)
                        Text("Resets plan, notes & tasks to defaults", style = MaterialTheme.typography.bodyMedium, color = moteColors.noteInk.copy(alpha = 0.7f))
                    }
                    OutlinedButton(
                        onClick = onResetDemo,
                        shape = CircleShape,
                        modifier = Modifier.testTag("reset_demo_button")
                    ) {
                        Text("Reset")
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanTierCard(
    title: String,
    subtitle: String,
    price: String,
    period: String,
    badge: String?,
    highlighted: Boolean,
    bullets: List<String>,
    buttonLabel: String,
    onClick: () -> Unit
) {
    val moteColors = LocalMoteColors.current
    val bg = if (highlighted) moteColors.noteSage else MaterialTheme.colorScheme.surfaceContainerLowest
    val ink = if (highlighted) moteColors.noteInk else MaterialTheme.colorScheme.onSurface
    val border = if (highlighted) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = border
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = ink)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = ink.copy(alpha = 0.75f))
                }
                if (badge != null) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(price, style = MaterialTheme.typography.displayLarge, color = ink)
                Text(
                    text = period,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink.copy(alpha = 0.75f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                bullets.forEach { bullet ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(bullet, style = MaterialTheme.typography.bodyMedium, color = ink)
                    }
                }
            }

            Button(
                onClick = onClick,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().testTag("plan_cta_${title.lowercase()}")
            ) {
                Text(buttonLabel)
            }
        }
    }
}

@Composable
private fun FirebaseRequiredAiNoticeCard(
    noticeText: String,
    synthesisSummary: String?,
    isSynthesizing: Boolean,
    onRefresh: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.firebase_notice_title), style = MaterialTheme.typography.titleMedium)
                }
                TextButton(
                    onClick = onRefresh,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.testTag("refresh_synthesis_button")
                ) {
                    if (isSynthesizing) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                    }
                    Spacer(Modifier.size(4.dp))
                    Text("Refresh", style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(
                text = noticeText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!synthesisSummary.isNullOrBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = synthesisSummary,
                    style = MoteMonoStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun BoardNoteMiniCard(
    note: MoteNote,
    folderName: String,
    showFolderBadge: Boolean,
    isRevealed: Boolean,
    linkedTerms: List<String>,
    onToggleRevealKey: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val moteColors = LocalMoteColors.current
    val bg = when (note.color) {
        NotePaperColor.ROSE -> moteColors.noteRose.copy(alpha = 0.65f)
        NotePaperColor.CREAM -> moteColors.noteCream
        NotePaperColor.SAGE -> moteColors.noteSage.copy(alpha = 0.65f)
    }

    Surface(
        modifier = modifier.fillMaxWidth().testTag("mini_note_card_${note.id}"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val icon = when (note.type) {
                        NoteType.KEY -> Icons.Default.Key
                        NoteType.TERMINAL -> Icons.Default.Terminal
                        NoteType.STANDARD -> Icons.Default.StickyNote2
                    }
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = moteColors.noteInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (showFolderBadge) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = folderName,
                            style = MoteMonoStyle,
                            color = moteColors.noteInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (note.type == NoteType.KEY) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isRevealed) note.secret else maskSecret(note.secret),
                        style = MoteMonoStyle,
                        color = moteColors.noteInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onToggleRevealKey,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(if (isRevealed) "Hide" else "Reveal", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = { onCopyText(note.secret, "API key copied to clipboard") },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Copy", style = MaterialTheme.typography.labelSmall)
                    }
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
                        text = "$ ${note.command}",
                        style = MoteMonoStyle,
                        color = moteColors.terminalText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onCopyText(note.command, "Terminal command copied") },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Copy", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (note.body.isNotBlank()) {
                Text(
                    text = note.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = moteColors.noteInk.copy(alpha = 0.85f)
                )
            }

            if (linkedTerms.isNotEmpty()) {
                Text(
                    text = "Linked: ${linkedTerms.joinToString(", ")}",
                    style = MoteMonoStyle,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onTogglePin,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (note.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = if (note.pinned) MaterialTheme.colorScheme.onPrimary else moteColors.noteInk
                    ),
                    border = if (!note.pinned) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                    modifier = Modifier.height(32.dp).testTag("pin_toggle_${note.id}")
                ) {
                    Icon(
                        imageVector = if (note.pinned) Icons.Default.PushPin else Icons.Default.Layers,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(if (note.pinned) "Floating" else "Float on Overlay", style = MaterialTheme.typography.labelSmall)
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_note_${note.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_note),
                        tint = moteColors.noteInk.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
