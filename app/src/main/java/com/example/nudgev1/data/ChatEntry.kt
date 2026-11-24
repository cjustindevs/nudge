package com.example.nudgev1.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_entries")
data class ChatEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val isUser: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_entries ORDER BY createdAt ASC, id ASC")
    fun all(): Flow<List<ChatEntry>>

    @Query("SELECT * FROM chat_entries ORDER BY createdAt DESC, id DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<ChatEntry>

    @Insert
    suspend fun insert(entry: ChatEntry)

    @Query("DELETE FROM chat_entries")
    suspend fun clear()
}
