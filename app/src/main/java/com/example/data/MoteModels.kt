package com.example.data

enum class NoteType(val label: String) {
    STANDARD("Sticky Note"),
    KEY("Key Note"),
    TERMINAL("Terminal Note")
}

enum class NotePaperColor(val label: String) {
    SAGE("Sage"),
    CREAM("Cream"),
    ROSE("Rose")
}

enum class PlanTier(val displayName: String) {
    STARTER("Starter"),
    BUSINESS("Business"),
    TEAM("Team Ops")
}

enum class BackgroundApp(val label: String) {
    MAIL("Mail"),
    SHEETS("Sheets"),
    TERMINAL("Code")
}

enum class WorkspaceDestination(val label: String) {
    CANVAS("Canvas"),
    BOARD("AI Board"),
    TASKS("Tasks"),
    FILES("Files"),
    PLANS("Plans")
}

data class MoteNote(
    val id: String,
    val type: NoteType = NoteType.STANDARD,
    val title: String,
    val body: String,
    val secret: String = "",
    val shell: String = "Bash",
    val command: String = "",
    val color: NotePaperColor = NotePaperColor.SAGE,
    val pinned: Boolean = true,
    val posX: Float = 24f,
    val posY: Float = 120f,
    val zIndex: Int = 20,
    val updatedAt: Long = System.currentTimeMillis()
)

data class ExtractedTask(
    val key: String,
    val noteId: String,
    val noteTitle: String,
    val text: String,
    val deadline: String?,
    val done: Boolean
)

data class DuplicatePair(
    val id: String,
    val primaryId: String,
    val duplicateId: String,
    val score: Int,
    val sharedTerms: List<String>
)

data class NoteLink(
    val targetId: String,
    val sharedTerms: List<String>,
    val score: Int,
    val isDuplicate: Boolean
)

data class NoteCluster(
    val id: String,
    val name: String,
    val noteIds: List<String>,
    val sharedTerms: List<String>
)

enum class ActionKind {
    COPY_KEY,
    COPY_COMMAND,
    DRAFT_EMAIL,
    CALENDAR_BLOCK
}

data class NextActionSuggestion(
    val id: String,
    val kind: ActionKind,
    val label: String,
    val noteId: String,
    val modalTitle: String = "",
    val modalSubtitle: String = "",
    val draftBody: String = ""
)

data class AiWorkspaceAnalysis(
    val folders: Map<String, String> = emptyMap(),
    val clusters: List<NoteCluster> = emptyList(),
    val duplicates: List<DuplicatePair> = emptyList(),
    val tasks: List<ExtractedTask> = emptyList(),
    val links: Map<String, List<NoteLink>> = emptyMap(),
    val nextActions: Map<String, List<NextActionSuggestion>> = emptyMap()
)

object MoteSeedData {
    const val FREE_NOTE_LIMIT = 5

    fun createDefaultNotes(now: Long = System.currentTimeMillis()): List<MoteNote> = listOf(
        MoteNote(
            id = "n1",
            type = NoteType.STANDARD,
            title = "Northstar Rate Lock",
            body = "Lock $4,280/container rate with Elena Vance before Friday 4 PM. Send signed addendum today.",
            color = NotePaperColor.SAGE,
            pinned = true,
            posX = 14f,
            posY = 164f,
            zIndex = 21,
            updatedAt = now - 120_000L
        ),
        MoteNote(
            id = "n2",
            type = NoteType.STANDARD,
            title = "Freight Renewal Memo",
            body = "Sign Northstar freight addendum with Elena before Friday 4 PM ($4,280/container rate).",
            color = NotePaperColor.ROSE,
            pinned = true,
            posX = 112f,
            posY = 264f,
            zIndex = 22,
            updatedAt = now - 300_000L
        ),
        MoteNote(
            id = "n3",
            type = NoteType.KEY,
            title = "Northstar EDI Key",
            secret = "sk_live_mote_8821_9a4c",
            body = "Production webhook secret for Northstar EDI sync. Rotate API key before Q2.",
            color = NotePaperColor.CREAM,
            pinned = false,
            posX = 32f,
            posY = 88f,
            zIndex = 19,
            updatedAt = now - 900_000L
        ),
        MoteNote(
            id = "n4",
            type = NoteType.TERMINAL,
            title = "Deploy Production Worker",
            shell = "Bash",
            command = "fly deploy --remote-only --app mote-edge",
            body = "Run deploy script after merging Northstar webhook schema fix.",
            color = NotePaperColor.SAGE,
            pinned = false,
            posX = 76f,
            posY = 116f,
            zIndex = 20,
            updatedAt = now - 1_800_000L
        )
    )
}
