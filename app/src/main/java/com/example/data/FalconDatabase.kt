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

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeName: String,
    val roleName: String,
    val text: String,
    val timestampMs: Long,
    val hasImageBadge: Boolean
)

@Entity(tableName = "saved_workspaces")
data class SavedWorkspaceEntity(
    @PrimaryKey val id: String,
    val appName: String,
    val tagline: String,
    val themeColorHex: String,
    val rawJson: String,
    val createdAtMs: Long
)

@Entity(tableName = "saved_animations")
data class SavedAnimationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val backgroundHex: String,
    val durationMs: Int,
    val rawJson: String,
    val createdAtMs: Long
)

@Dao
interface FalconDao {
    @Query("SELECT * FROM chat_messages WHERE modeName = :modeName ORDER BY timestampMs ASC, id ASC")
    suspend fun getMessagesForMode(modeName: String): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(entity: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE modeName = :modeName")
    suspend fun clearModeMessages(modeName: String)

    @Query("SELECT * FROM saved_workspaces ORDER BY createdAtMs DESC")
    fun observeWorkspaces(): Flow<List<SavedWorkspaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkspace(entity: SavedWorkspaceEntity)

    @Query("DELETE FROM saved_workspaces WHERE id = :id")
    suspend fun deleteWorkspace(id: String)

    @Query("SELECT * FROM saved_animations ORDER BY createdAtMs DESC")
    fun observeAnimations(): Flow<List<SavedAnimationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimation(entity: SavedAnimationEntity)

    @Query("DELETE FROM saved_animations WHERE id = :id")
    suspend fun deleteAnimation(id: String)
}

@Database(
    entities = [
        ChatMessageEntity::class,
        SavedWorkspaceEntity::class,
        SavedAnimationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FalconDatabase : RoomDatabase() {
    abstract fun falconDao(): FalconDao

    companion object {
        @Volatile
        private var INSTANCE: FalconDatabase? = null

        fun getInstance(context: Context): FalconDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FalconDatabase::class.java,
                    "falcon_ai_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
