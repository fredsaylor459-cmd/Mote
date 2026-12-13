package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiRepository
import com.example.ai.AiSynthesisPreview
import com.example.ai.MoteAiEngine
import com.example.ai.PlaceholderFirebaseAiRepository
import com.example.data.ActionKind
import com.example.data.AiWorkspaceAnalysis
import com.example.data.BackgroundApp
import com.example.data.MoteDatabase
import com.example.data.MoteNote
import com.example.data.MoteRepository
import com.example.data.MoteSeedData
import com.example.data.NextActionSuggestion
import com.example.data.NotePaperColor
import com.example.data.NoteType
import com.example.data.PlanTier
import com.example.data.WorkspaceDestination
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ComposerSheetState(
    val isOpen: Boolean = false,
    val initialType: NoteType = NoteType.STANDARD
)

data class CheckoutSheetState(
    val isOpen: Boolean = false,
    val selectedPlan: PlanTier = PlanTier.BUSINESS,
    val isAnnual: Boolean = false,
    val teamSeats: Int = 3,
    val discountPct: Int = 0,
    val promoCode: String = "",
    val promoFeedback: String = "",
    val isSuccess: Boolean = false,
    val receiptId: String = "",
    val receiptTotal: String = "",
    val receiptEmail: String = ""
)

data class ActionModalState(
    val isOpen: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val draft: String = ""
)

data class SnackbarRequest(
    val message: String,
    val undoLabel: String? = null,
    val onUndo: (() -> Unit)? = null
)

data class MoteUiState(
    val notes: List<MoteNote> = emptyList(),
    val completedTaskKeys: Map<String, Boolean> = emptyMap(),
    val analysis: AiWorkspaceAnalysis = AiWorkspaceAnalysis(),
    val planTier: PlanTier = PlanTier.STARTER,
    val darkMode: Boolean? = null,
    val activeBgApp: BackgroundApp = BackgroundApp.MAIL,
    val activeDestination: WorkspaceDestination = WorkspaceDestination.CANVAS,
    val activeFolder: String = "All",
    val searchQuery: String = "",
    val revealedKeyIds: Set<String> = emptySet(),
    val isLiveOverlayOpen: Boolean = false,
    val isCopilotSheetOpen: Boolean = false,
    val composer: ComposerSheetState = ComposerSheetState(),
    val checkout: CheckoutSheetState = CheckoutSheetState(),
    val actionModal: ActionModalState = ActionModalState(),
    val synthesisPreview: AiSynthesisPreview? = null,
    val isSynthesizing: Boolean = false,
    val firebaseNoticeText: String = ""
) {
    val isFreeLimitReached: Boolean
        get() = planTier == PlanTier.STARTER && notes.size >= MoteSeedData.FREE_NOTE_LIMIT

    val pinnedNotes: List<MoteNote>
        get() = notes.filter { it.pinned }.sortedBy { it.zIndex }
}

private data class LocalUiControls(
    val planTier: PlanTier,
    val darkMode: Boolean?,
    val activeBgApp: BackgroundApp,
    val activeDestination: WorkspaceDestination = WorkspaceDestination.CANVAS,
    val activeFolder: String = "All",
    val searchQuery: String = "",
    val revealedKeyIds: Set<String> = emptySet(),
    val isLiveOverlayOpen: Boolean = false,
    val isCopilotSheetOpen: Boolean = false,
    val composer: ComposerSheetState = ComposerSheetState(),
    val checkout: CheckoutSheetState = CheckoutSheetState(),
    val actionModal: ActionModalState = ActionModalState(),
    val synthesisPreview: AiSynthesisPreview? = null,
    val isSynthesizing: Boolean = false
)

class MoteViewModel(
    private val repository: MoteRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val controls = MutableStateFlow(
        LocalUiControls(
            planTier = repository.getPlanTier(),
            darkMode = null,
            activeBgApp = repository.getBackgroundApp()
        )
    )

    private val _snackbarEvents = MutableSharedFlow<SnackbarRequest>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<MoteUiState> = combine(
        repository.notesFlow,
        repository.completedTasksFlow,
        controls
    ) { notes, completedMap, ctrl ->
        val analysis = aiRepository.analyzeLocally(notes, completedMap)
        MoteUiState(
            notes = notes,
            completedTaskKeys = completedMap,
            analysis = analysis,
            planTier = ctrl.planTier,
            darkMode = ctrl.darkMode,
            activeBgApp = ctrl.activeBgApp,
            activeDestination = ctrl.activeDestination,
            activeFolder = ctrl.activeFolder,
            searchQuery = ctrl.searchQuery,
            revealedKeyIds = ctrl.revealedKeyIds,
            isLiveOverlayOpen = ctrl.isLiveOverlayOpen,
            isCopilotSheetOpen = ctrl.isCopilotSheetOpen,
            composer = ctrl.composer,
            checkout = ctrl.checkout,
            actionModal = ctrl.actionModal,
            synthesisPreview = ctrl.synthesisPreview,
            isSynthesizing = ctrl.isSynthesizing,
            firebaseNoticeText = aiRepository.firebaseNoticeText
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MoteUiState(firebaseNoticeText = aiRepository.firebaseNoticeText)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshSynthesis()
        }
    }

    fun initDarkModeIfUnset(systemDark: Boolean) {
        if (controls.value.darkMode == null) {
            val saved = repository.isDarkMode(systemDark)
            controls.update { it.copy(darkMode = saved) }
        }
    }

    fun toggleDarkMode(currentDark: Boolean) {
        val next = !currentDark
        repository.setDarkMode(next)
        controls.update { it.copy(darkMode = next) }
    }

    fun selectDestination(destination: WorkspaceDestination) {
        controls.update { it.copy(activeDestination = destination) }
    }

    fun switchBackgroundApp(app: BackgroundApp) {
        repository.setBackgroundApp(app)
        controls.update { it.copy(activeBgApp = app) }
    }

    fun setSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun setFolderFilter(folder: String) {
        controls.update { it.copy(activeFolder = folder) }
    }

    fun openLiveOverlay() {
        controls.update { it.copy(isLiveOverlayOpen = true) }
    }

    fun closeLiveOverlay() {
        controls.update { it.copy(isLiveOverlayOpen = false, isCopilotSheetOpen = false) }
    }

    fun toggleCopilotSheet(open: Boolean) {
        controls.update { it.copy(isCopilotSheetOpen = open) }
    }

    fun openComposer(type: NoteType = NoteType.STANDARD) {
        controls.update {
            it.copy(composer = ComposerSheetState(isOpen = true, initialType = type))
        }
    }

    fun closeComposer() {
        controls.update { it.copy(composer = it.composer.copy(isOpen = false)) }
    }

    fun openCheckout(plan: PlanTier = PlanTier.BUSINESS) {
        val resolvedPlan = if (plan == PlanTier.STARTER) PlanTier.BUSINESS else plan
        controls.update {
            it.copy(
                checkout = CheckoutSheetState(
                    isOpen = true,
                    selectedPlan = resolvedPlan
                )
            )
        }
    }

    fun closeCheckout() {
        controls.update { it.copy(checkout = it.checkout.copy(isOpen = false)) }
    }

    fun updateCheckoutPlan(plan: PlanTier) {
        controls.update { it.copy(checkout = it.checkout.copy(selectedPlan = plan)) }
    }

    fun updateCheckoutCycle(isAnnual: Boolean) {
        controls.update { it.copy(checkout = it.checkout.copy(isAnnual = isAnnual)) }
    }

    fun adjustTeamSeats(delta: Int) {
        controls.update {
            val nextSeats = (it.checkout.teamSeats + delta).coerceIn(2, 50)
            it.copy(checkout = it.checkout.copy(teamSeats = nextSeats))
        }
    }

    fun applyPromoCode(codeInput: String) {
        val code = codeInput.trim().uppercase()
        controls.update {
            when {
                code == "MOTE20" -> it.copy(
                    checkout = it.checkout.copy(
                        promoCode = code,
                        discountPct = 20,
                        promoFeedback = "20% off applied!"
                    )
                )
                code.isEmpty() -> it.copy(
                    checkout = it.checkout.copy(
                        promoCode = "",
                        discountPct = 0,
                        promoFeedback = ""
                    )
                )
                else -> it.copy(
                    checkout = it.checkout.copy(
                        promoCode = code,
                        discountPct = 0,
                        promoFeedback = "Invalid code (try MOTE20)"
                    )
                )
            }
        }
    }

    fun completeSimulatedCheckout(email: String, totalFormatted: String) {
        val chosen = controls.value.checkout.selectedPlan
        repository.setPlanTier(chosen)
        val receiptId = "MOTE-${(1000..9999).random()}"
        controls.update {
            it.copy(
                planTier = chosen,
                checkout = it.checkout.copy(
                    isSuccess = true,
                    receiptId = receiptId,
                    receiptTotal = totalFormatted,
                    receiptEmail = email
                )
            )
        }
        emitToast("${chosen.displayName} activated — unlimited notes unlocked!")
    }

    fun createNote(
        type: NoteType,
        title: String,
        body: String,
        secret: String,
        shell: String,
        command: String,
        color: NotePaperColor,
        pinned: Boolean
    ) {
        val currentState = uiState.value
        if (currentState.isFreeLimitReached) {
            closeComposer()
            openCheckout(PlanTier.BUSINESS)
            return
        }
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        val resolvedBody = body.trim().ifEmpty {
            when (type) {
                NoteType.KEY -> "Encrypted secret key note."
                NoteType.TERMINAL -> "Saved terminal snippet."
                NoteType.STANDARD -> ""
            }
        }
        val offset = (currentState.notes.size % 4) * 24f
        val newNote = MoteNote(
            id = "n_${System.currentTimeMillis()}",
            type = type,
            title = cleanTitle,
            body = resolvedBody,
            secret = if (type == NoteType.KEY) secret.trim().ifEmpty { "sk_live_mote_demo_4291" } else "",
            shell = if (type == NoteType.TERMINAL) shell else "Bash",
            command = if (type == NoteType.TERMINAL) command.trim().ifEmpty { "npm run deploy" } else "",
            color = color,
            pinned = pinned,
            posX = 28f + offset,
            posY = 110f + offset,
            zIndex = repository.nextZIndex(),
            updatedAt = System.currentTimeMillis()
        )
        val folder = MoteAiEngine.classifyFolder(newNote)
        viewModelScope.launch {
            repository.upsertNote(newNote)
            closeComposer()
            refreshSynthesis()
            emitToast("Created \"$cleanTitle\" · Sorted into $folder")
        }
    }

    fun updateNoteTitle(noteId: String, title: String) {
        val note = uiState.value.notes.find { it.id == noteId } ?: return
        viewModelScope.launch {
            repository.upsertNote(note.copy(title = title, updatedAt = System.currentTimeMillis()))
        }
    }

    fun updateNoteBody(noteId: String, body: String) {
        val note = uiState.value.notes.find { it.id == noteId } ?: return
        viewModelScope.launch {
            repository.upsertNote(note.copy(body = body, updatedAt = System.currentTimeMillis()))
        }
    }

    fun updateNoteSecret(noteId: String, secret: String) {
        val note = uiState.value.notes.find { it.id == noteId } ?: return
        viewModelScope.launch {
            repository.upsertNote(note.copy(secret = secret, updatedAt = System.currentTimeMillis()))
        }
    }

    fun updateNoteCommand(noteId: String, command: String) {
        val note = uiState.value.notes.find { it.id == noteId } ?: return
        viewModelScope.launch {
            repository.upsertNote(note.copy(command = command, updatedAt = System.currentTimeMillis()))
        }
    }

    fun bringNoteToFront(noteId: String) {
        val note = uiState.value.notes.find { it.id == noteId } ?: return
        val z = repository.nextZIndex()
        viewModelScope.launch {
            repository.upsertNote(note.copy(zIndex = z))
        }
    }

    fun updateNotePosition(noteId: String, posX: Float, posY: Float) {
        val note = uiState.value.notes.find { it.id == noteId } ?: return
        viewModelScope.launch {
            repository.upsertNote(note.copy(posX = posX, posY = posY))
        }
    }

    fun togglePinNote(noteId: String) {
        val note = uiState.value.notes.find { it.id == noteId } ?: return
        val nextPinned = !note.pinned
        val nextZ = if (nextPinned) repository.nextZIndex() else note.zIndex
        viewModelScope.launch {
            repository.upsertNote(note.copy(pinned = nextPinned, zIndex = nextZ))
            emitToast(
                if (nextPinned) "Pinned \"${note.title}\" to floating canvas"
                else "Unpinned \"${note.title}\" (saved in Files)"
            )
        }
    }

    fun setNoteColor(noteId: String, color: NotePaperColor) {
        val note = uiState.value.notes.find { it.id == noteId } ?: return
        viewModelScope.launch {
            repository.upsertNote(note.copy(color = color))
        }
    }

    fun deleteNote(noteId: String) {
        val removed = uiState.value.notes.find { it.id == noteId } ?: return
        viewModelScope.launch {
            repository.deleteNote(noteId)
            refreshSynthesis()
            _snackbarEvents.emit(
                SnackbarRequest(
                    message = "Deleted \"${removed.title}\"",
                    undoLabel = "Undo",
                    onUndo = {
                        viewModelScope.launch {
                            repository.upsertNote(removed)
                            refreshSynthesis()
                        }
                    }
                )
            )
        }
    }

    fun mergeDuplicatePair(dupId: String) {
        val current = uiState.value
        val dup = current.analysis.duplicates.find { it.id == dupId } ?: return
        val primary = current.notes.find { it.id == dup.primaryId } ?: return
        val secondary = current.notes.find { it.id == dup.duplicateId } ?: return
        val merged = MoteAiEngine.mergeNotes(primary, secondary)

        viewModelScope.launch {
            repository.upsertNote(merged)
            repository.deleteNote(secondary.id)
            refreshSynthesis()
            _snackbarEvents.emit(
                SnackbarRequest(
                    message = "Merged \"${secondary.title}\" into \"${primary.title}\"",
                    undoLabel = "Undo",
                    onUndo = {
                        viewModelScope.launch {
                            repository.upsertNotes(listOf(primary, secondary))
                            refreshSynthesis()
                        }
                    }
                )
            )
        }
    }

    fun toggleTaskDone(taskKey: String) {
        val currentDone = uiState.value.completedTaskKeys[taskKey] == true
        viewModelScope.launch {
            repository.setTaskDone(taskKey, !currentDone)
        }
    }

    fun toggleRevealKey(noteId: String) {
        controls.update {
            val next = it.revealedKeyIds.toMutableSet()
            if (!next.add(noteId)) next.remove(noteId)
            it.copy(revealedKeyIds = next)
        }
    }

    fun autoGroupFloatingNotes() {
        val current = uiState.value
        val updated = mutableListOf<MoteNote>()
        var colIdx = 0
        current.analysis.clusters.forEach { cluster ->
            var rowY = 72f
            cluster.noteIds.forEach { id ->
                val note = current.notes.find { it.id == id }
                if (note != null) {
                    updated.add(
                        note.copy(
                            pinned = true,
                            posX = 16f + (colIdx % 2) * 168f,
                            posY = rowY,
                            zIndex = repository.nextZIndex()
                        )
                    )
                    rowY += 188f
                }
            }
            colIdx++
        }
        viewModelScope.launch {
            repository.upsertNotes(updated)
            emitToast("Grouped notes into ${current.analysis.clusters.size} AI cluster(s)")
        }
    }

    fun openActionModal(action: NextActionSuggestion) {
        if (action.kind == ActionKind.DRAFT_EMAIL || action.kind == ActionKind.CALENDAR_BLOCK) {
            controls.update {
                it.copy(
                    actionModal = ActionModalState(
                        isOpen = true,
                        title = action.modalTitle,
                        subtitle = action.modalSubtitle,
                        draft = action.draftBody
                    )
                )
            }
        }
    }

    fun updateActionDraft(text: String) {
        controls.update { it.copy(actionModal = it.actionModal.copy(draft = text)) }
    }

    fun closeActionModal() {
        controls.update { it.copy(actionModal = it.actionModal.copy(isOpen = false)) }
    }

    fun refreshSynthesis() {
        viewModelScope.launch {
            controls.update { it.copy(isSynthesizing = true) }
            val snap = uiState.value
            val preview = aiRepository.generateWorkspaceSynthesis(snap.notes, snap.analysis)
            controls.update { it.copy(synthesisPreview = preview, isSynthesizing = false) }
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            controls.update {
                it.copy(
                    planTier = PlanTier.STARTER,
                    activeBgApp = BackgroundApp.MAIL,
                    revealedKeyIds = emptySet()
                )
            }
            refreshSynthesis()
            emitToast("Demo workspace restored to initial 4 notes.")
        }
    }

    fun emitToast(message: String) {
        _snackbarEvents.tryEmit(SnackbarRequest(message))
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = MoteDatabase.getInstance(context)
            val repo = MoteRepository(db.moteDao(), context)
            val aiRepo = PlaceholderFirebaseAiRepository()
            return MoteViewModel(repo, aiRepo) as T
        }
    }
}
