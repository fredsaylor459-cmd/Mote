package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MoteRepository(
    private val dao: MoteDao,
    context: Context
) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("mote_prefs", Context.MODE_PRIVATE)

    val notesFlow: Flow<List<MoteNote>> = dao.observeNotes().map { list ->
        list.map { it.toDomain() }
    }

    val completedTasksFlow: Flow<Map<String, Boolean>> = dao.observeTaskCompletions().map { list ->
        list.associate { it.taskKey to it.done }
    }

    suspend fun ensureSeeded() {
        val hasSeededOnce = prefs.getBoolean(KEY_HAS_SEEDED, false)
        if (!hasSeededOnce && dao.getNoteCount() == 0) {
            dao.upsertNotes(MoteSeedData.createDefaultNotes().map { it.toEntity() })
            prefs.edit().putBoolean(KEY_HAS_SEEDED, true).apply()
        }
    }

    suspend fun upsertNote(note: MoteNote) {
        dao.upsertNote(note.toEntity())
    }

    suspend fun upsertNotes(notes: List<MoteNote>) {
        dao.upsertNotes(notes.map { it.toEntity() })
    }

    suspend fun deleteNote(noteId: String) {
        dao.deleteNoteById(noteId)
    }

    suspend fun setTaskDone(taskKey: String, done: Boolean) {
        dao.setTaskCompletion(TaskCompletionEntity(taskKey, done))
    }

    suspend fun resetDemoData() {
        dao.deleteAllNotes()
        dao.clearTaskCompletions()
        dao.upsertNotes(MoteSeedData.createDefaultNotes().map { it.toEntity() })
        prefs.edit()
            .putString(KEY_PLAN_TIER, PlanTier.STARTER.name)
            .putString(KEY_BG_APP, BackgroundApp.MAIL.name)
            .putInt(KEY_Z_COUNTER, 30)
            .putBoolean(KEY_HAS_SEEDED, true)
            .apply()
    }

    fun getPlanTier(): PlanTier {
        val raw = prefs.getString(KEY_PLAN_TIER, PlanTier.STARTER.name)
        return PlanTier.entries.firstOrNull { it.name == raw } ?: PlanTier.STARTER
    }

    fun setPlanTier(tier: PlanTier) {
        prefs.edit().putString(KEY_PLAN_TIER, tier.name).apply()
    }

    fun isDarkMode(systemDefault: Boolean): Boolean {
        return if (prefs.contains(KEY_DARK_MODE)) {
            prefs.getBoolean(KEY_DARK_MODE, systemDefault)
        } else {
            systemDefault
        }
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    fun getBackgroundApp(): BackgroundApp {
        val raw = prefs.getString(KEY_BG_APP, BackgroundApp.MAIL.name)
        return BackgroundApp.entries.firstOrNull { it.name == raw } ?: BackgroundApp.MAIL
    }

    fun setBackgroundApp(app: BackgroundApp) {
        prefs.edit().putString(KEY_BG_APP, app.name).apply()
    }

    fun nextZIndex(): Int {
        val next = prefs.getInt(KEY_Z_COUNTER, 30) + 1
        prefs.edit().putInt(KEY_Z_COUNTER, next).apply()
        return next
    }

    private companion object {
        const val KEY_HAS_SEEDED = "has_seeded_v1"
        const val KEY_PLAN_TIER = "plan_tier"
        const val KEY_DARK_MODE = "dark_mode"
        const val KEY_BG_APP = "bg_app"
        const val KEY_Z_COUNTER = "z_counter"
    }
}
