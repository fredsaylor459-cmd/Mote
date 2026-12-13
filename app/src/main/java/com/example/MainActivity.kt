package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.NoteType
import com.example.data.PlanTier
import com.example.data.WorkspaceDestination
import com.example.ui.MoteUiState
import com.example.ui.MoteViewModel
import com.example.ui.screens.ActionDraftDialog
import com.example.ui.screens.AiBoardScreen
import com.example.ui.screens.CanvasScreen
import com.example.ui.screens.CheckoutUpgradeDialog
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.LiveOverlayModal
import com.example.ui.screens.NoteComposerDialog
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.MoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoteAppRoot()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoteAppRoot() {
    val context = LocalContext.current
    val viewModel: MoteViewModel = viewModel(factory = MoteViewModel.Factory(context.applicationContext))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()

    LaunchedEffect(systemDark) {
        viewModel.initDarkModeIfUnset(systemDark)
    }

    val isDark = uiState.darkMode ?: systemDark
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { req ->
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = req.message,
                actionLabel = req.undoLabel,
                duration = if (req.undoLabel != null) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                req.onUndo?.invoke()
            }
        }
    }

    val copyToClipboard: (String, String) -> Unit = { text, toastMessage ->
        clipboard.setText(AnnotatedString(text))
        viewModel.emitToast(toastMessage)
    }

    MoteTheme(darkTheme = isDark) {
        if (uiState.activeDestination != WorkspaceDestination.CANVAS &&
            !uiState.isLiveOverlayOpen &&
            !uiState.composer.isOpen &&
            !uiState.checkout.isOpen &&
            !uiState.actionModal.isOpen
        ) {
            BackHandler {
                viewModel.selectDestination(WorkspaceDestination.CANVAS)
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.StickyNote2,
                                        contentDescription = stringResource(R.string.cd_app_logo),
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                            }
                        },
                        actions = {
                            Surface(
                                onClick = { viewModel.openCheckout(PlanTier.BUSINESS) },
                                shape = CircleShape,
                                color = if (uiState.planTier == PlanTier.STARTER) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = if (uiState.planTier != PlanTier.STARTER) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                } else null,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .testTag("top_plan_button")
                            ) {
                                Text(
                                    text = if (uiState.planTier == PlanTier.STARTER) "Get Business" else "${uiState.planTier.displayName} Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (uiState.planTier == PlanTier.STARTER) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.toggleDarkMode(isDark) },
                                modifier = Modifier.testTag("dark_mode_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = stringResource(R.string.cd_toggle_dark_mode)
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        MoteBottomBar(
                            uiState = uiState,
                            onSelect = viewModel::selectDestination
                        )
                    }
                },
                floatingActionButton = {
                    if (uiState.activeDestination != WorkspaceDestination.PLANS) {
                        FloatingActionButton(
                            onClick = { viewModel.openComposer(NoteType.STANDARD) },
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_new_note")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.action_new_note)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        MoteNavigationRail(
                            uiState = uiState,
                            onSelect = viewModel::selectDestination
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()) {
                            when (uiState.activeDestination) {
                                WorkspaceDestination.CANVAS -> CanvasScreen(
                                    uiState = uiState,
                                    onSwitchBgApp = viewModel::switchBackgroundApp,
                                    onOpenComposer = viewModel::openComposer,
                                    onOpenOverlay = viewModel::openLiveOverlay,
                                    onOpenCheckout = { viewModel.openCheckout(PlanTier.BUSINESS) },
                                    onBringToFront = viewModel::bringNoteToFront,
                                    onUpdatePosition = viewModel::updateNotePosition,
                                    onUpdateTitle = viewModel::updateNoteTitle,
                                    onUpdateBody = viewModel::updateNoteBody,
                                    onUpdateSecret = viewModel::updateNoteSecret,
                                    onUpdateCommand = viewModel::updateNoteCommand,
                                    onToggleRevealKey = viewModel::toggleRevealKey,
                                    onCopyText = copyToClipboard,
                                    onMergeDuplicate = viewModel::mergeDuplicatePair,
                                    onPromoteTasks = {
                                        viewModel.selectDestination(WorkspaceDestination.TASKS)
                                        viewModel.emitToast("Synced extracted tasks to Tasks tab")
                                    },
                                    onTriggerNextAction = viewModel::openActionModal,
                                    onSetColor = viewModel::setNoteColor,
                                    onUnpin = viewModel::togglePinNote,
                                    onAutoGroup = viewModel::autoGroupFloatingNotes
                                )

                                WorkspaceDestination.BOARD -> AiBoardScreen(
                                    uiState = uiState,
                                    onRefreshSynthesis = viewModel::refreshSynthesis,
                                    onMergeDuplicate = viewModel::mergeDuplicatePair,
                                    onToggleRevealKey = viewModel::toggleRevealKey,
                                    onCopyText = copyToClipboard,
                                    onTogglePin = viewModel::togglePinNote,
                                    onDeleteNote = viewModel::deleteNote
                                )

                                WorkspaceDestination.TASKS -> TasksScreen(
                                    uiState = uiState,
                                    onToggleTaskDone = viewModel::toggleTaskDone,
                                    onTriggerNextAction = viewModel::openActionModal,
                                    onCopyText = copyToClipboard
                                )

                                WorkspaceDestination.FILES -> FilesScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onSelectFolder = viewModel::setFolderFilter,
                                    onOpenComposer = viewModel::openComposer,
                                    onToggleRevealKey = viewModel::toggleRevealKey,
                                    onCopyText = copyToClipboard,
                                    onTogglePin = viewModel::togglePinNote,
                                    onDeleteNote = viewModel::deleteNote
                                )

                                WorkspaceDestination.PLANS -> PlansScreen(
                                    uiState = uiState,
                                    onOpenCheckout = viewModel::openCheckout,
                                    onOpenOverlay = viewModel::openLiveOverlay,
                                    onResetDemo = viewModel::resetDemoData
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full-Screen Live Overlay Modal
        if (uiState.isLiveOverlayOpen) {
            LiveOverlayModal(
                uiState = uiState,
                onClose = viewModel::closeLiveOverlay,
                onSwitchBgApp = viewModel::switchBackgroundApp,
                onOpenComposer = viewModel::openComposer,
                onAutoGroup = viewModel::autoGroupFloatingNotes,
                onToggleCopilot = viewModel::toggleCopilotSheet,
                onBringToFront = viewModel::bringNoteToFront,
                onUpdatePosition = viewModel::updateNotePosition,
                onUpdateTitle = viewModel::updateNoteTitle,
                onUpdateBody = viewModel::updateNoteBody,
                onUpdateSecret = viewModel::updateNoteSecret,
                onUpdateCommand = viewModel::updateNoteCommand,
                onToggleRevealKey = viewModel::toggleRevealKey,
                onCopyText = copyToClipboard,
                onMergeDuplicate = viewModel::mergeDuplicatePair,
                onPromoteTasks = {
                    viewModel.closeLiveOverlay()
                    viewModel.selectDestination(WorkspaceDestination.TASKS)
                },
                onTriggerNextAction = viewModel::openActionModal,
                onSetColor = viewModel::setNoteColor,
                onUnpin = viewModel::togglePinNote,
                onPinNote = viewModel::togglePinNote,
                onToggleTaskDone = viewModel::toggleTaskDone
            )
        }

        // New Note Composer Modal
        if (uiState.composer.isOpen) {
            NoteComposerDialog(
                initialType = uiState.composer.initialType,
                isFreeLimitReached = uiState.isFreeLimitReached,
                onDismiss = viewModel::closeComposer,
                onUpgradeClick = {
                    viewModel.closeComposer()
                    viewModel.openCheckout(PlanTier.BUSINESS)
                },
                onCreateNote = viewModel::createNote
            )
        }

        // Business / Team Checkout Upgrade Modal
        if (uiState.checkout.isOpen) {
            CheckoutUpgradeDialog(
                state = uiState.checkout,
                onDismiss = viewModel::closeCheckout,
                onSelectPlan = viewModel::updateCheckoutPlan,
                onSelectCycle = viewModel::updateCheckoutCycle,
                onAdjustSeats = viewModel::adjustTeamSeats,
                onApplyPromo = viewModel::applyPromoCode,
                onCompleteCheckout = viewModel::completeSimulatedCheckout,
                onLaunchOverlay = viewModel::openLiveOverlay
            )
        }

        // Next-Action AI Draft Modal
        if (uiState.actionModal.isOpen) {
            ActionDraftDialog(
                state = uiState.actionModal,
                onDraftChange = viewModel::updateActionDraft,
                onCopyAndClose = { draft ->
                    copyToClipboard(draft, "Draft copied — ready to send")
                    viewModel.closeActionModal()
                },
                onDismiss = viewModel::closeActionModal
            )
        }
    }
}

@Composable
private fun MoteBottomBar(
    uiState: MoteUiState,
    onSelect: (WorkspaceDestination) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        WorkspaceDestination.entries.forEach { dest ->
            val selected = uiState.activeDestination == dest
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(dest) },
                icon = { DestinationIcon(dest, selected, uiState) },
                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("nav_item_${dest.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun MoteNavigationRail(
    uiState: MoteUiState,
    onSelect: (WorkspaceDestination) -> Unit
) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        Spacer(Modifier.size(8.dp))
        WorkspaceDestination.entries.forEach { dest ->
            val selected = uiState.activeDestination == dest
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(dest) },
                icon = { DestinationIcon(dest, selected, uiState) },
                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("rail_item_${dest.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun DestinationIcon(
    dest: WorkspaceDestination,
    selected: Boolean,
    uiState: MoteUiState
) {
    val icon = when (dest) {
        WorkspaceDestination.CANVAS -> if (selected) Icons.Filled.Layers else Icons.Outlined.Layers
        WorkspaceDestination.BOARD -> if (selected) Icons.Filled.Workspaces else Icons.Outlined.Workspaces
        WorkspaceDestination.TASKS -> if (selected) Icons.Filled.Checklist else Icons.Outlined.Checklist
        WorkspaceDestination.FILES -> if (selected) Icons.Filled.FolderOpen else Icons.Outlined.FolderOpen
        WorkspaceDestination.PLANS -> if (selected) Icons.Filled.WorkspacePremium else Icons.Outlined.WorkspacePremium
    }

    val badgeCount = when (dest) {
        WorkspaceDestination.BOARD -> uiState.analysis.duplicates.size
        WorkspaceDestination.TASKS -> uiState.analysis.tasks.count { !it.done }
        else -> 0
    }

    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = if (dest == WorkspaceDestination.BOARD) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ) {
                    Text(badgeCount.toString())
                }
            }
        ) {
            Icon(icon, contentDescription = dest.label)
        }
    } else {
        Icon(icon, contentDescription = dest.label)
    }
}
