package com.example.ai

import com.example.data.AiWorkspaceAnalysis
import com.example.data.MoteNote
import kotlinx.coroutines.delay

data class AiSynthesisPreview(
    val summary: String,
    val isPlaceholder: Boolean,
    val firebaseNotice: String
)

interface AiRepository {
    val requiresFirebaseForCloudAi: Boolean
    val firebaseNoticeText: String

    fun analyzeLocally(
        notes: List<MoteNote>,
        completedTaskKeys: Map<String, Boolean>
    ): AiWorkspaceAnalysis

    suspend fun generateWorkspaceSynthesis(
        notes: List<MoteNote>,
        analysis: AiWorkspaceAnalysis
    ): AiSynthesisPreview
}

class PlaceholderFirebaseAiRepository : AiRepository {
    override val requiresFirebaseForCloudAi: Boolean = true
    override val firebaseNoticeText: String =
        "Cloud Gemini AI synthesis requires Firebase. Local on-device note grouping, duplicate radar, task extraction, and sample drafts are active."

    override fun analyzeLocally(
        notes: List<MoteNote>,
        completedTaskKeys: Map<String, Boolean>
    ): AiWorkspaceAnalysis {
        return MoteAiEngine.analyze(notes, completedTaskKeys)
    }

    override suspend fun generateWorkspaceSynthesis(
        notes: List<MoteNote>,
        analysis: AiWorkspaceAnalysis
    ): AiSynthesisPreview {
        delay(220)
        val topCluster = analysis.clusters.firstOrNull()?.name ?: "General Notes"
        val dupCount = analysis.duplicates.size
        val openTasks = analysis.tasks.count { !it.done }
        val sampleSummary = buildString {
            append("[Sample AI Synthesis — Connect Firebase for live Gemini]\n")
            append("• Active workspace holds ${notes.size} notes across ${analysis.clusters.size} cluster(s), led by $topCluster.\n")
            if (dupCount > 0) {
                append("• Duplicate Radar spotted $dupCount overlapping note pair(s) ready to merge.\n")
            } else {
                append("• Duplicate Radar shows zero overlapping notes.\n")
            }
            append("• $openTasks open task(s) extracted with suggested follow-ups.")
        }
        return AiSynthesisPreview(
            summary = sampleSummary,
            isPlaceholder = true,
            firebaseNotice = firebaseNoticeText
        )
    }
}
