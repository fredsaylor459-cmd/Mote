package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notes")
data class MoteNoteEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val body: String,
    val secret: String,
    val shell: String,
    val command: String,
    val color: String,
    val pinned: Boolean,
    val posX: Float,
    val posY: Float,
    val zIndex: Int,
    val updatedAt: Long
)

@Entity(tableName = "task_completions")
data class TaskCompletionEntity(
    @PrimaryKey val taskKey: String,
    val done: Boolean
)

fun MoteNoteEntity.toDomain(): MoteNote = MoteNote(
    id = id,
    type = NoteType.entries.firstOrNull { it.name == type } ?: NoteType.STANDARD,
    title = title,
    body = body,
    secret = secret,
    shell = shell,
    command = command,
    color = NotePaperColor.entries.firstOrNull { it.name == color } ?: NotePaperColor.SAGE,
    pinned = pinned,
    posX = posX,
    posY = posY,
    zIndex = zIndex,
    updatedAt = updatedAt
)

fun MoteNote.toEntity(): MoteNoteEntity = MoteNoteEntity(
    id = id,
    type = type.name,
    title = title,
    body = body,
    secret = secret,
    shell = shell,
    command = command,
    color = color.name,
    pinned = pinned,
    posX = posX,
    posY = posY,
    zIndex = zIndex,
    updatedAt = updatedAt
)

@Dao
interface MoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<MoteNoteEntity>>

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun getNoteCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: MoteNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotes(notes: List<MoteNoteEntity>)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: String)

    @Query("DELETE FROM notes")
    suspend fun deleteAllNotes()

    @Query("SELECT * FROM task_completions")
    fun observeTaskCompletions(): Flow<List<TaskCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setTaskCompletion(entity: TaskCompletionEntity)

    @Query("DELETE FROM task_completions")
    suspend fun clearTaskCompletions()
}

@Database(
    entities = [MoteNoteEntity::class, TaskCompletionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MoteDatabase : RoomDatabase() {
    abstract fun moteDao(): MoteDao

    companion object {
        @Volatile
        private var INSTANCE: MoteDatabase? = null

        fun getInstance(context: Context): MoteDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MoteDatabase::class.java,
                    "mote_notes.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
