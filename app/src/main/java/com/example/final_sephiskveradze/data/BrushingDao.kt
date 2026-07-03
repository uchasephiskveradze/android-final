package com.example.final_sephiskveradze.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BrushingDao {
    @Query("SELECT * FROM brushing_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<BrushingSession>>

    @Insert
    suspend fun insert(session: BrushingSession): Long

    @Query("UPDATE brushing_sessions SET completed = :completed, durationSeconds = :duration WHERE id = :sessionId")
    suspend fun updateSession(sessionId: Long, completed: Boolean, duration: Int)

    @Query("DELETE FROM brushing_sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: Long)

    @Delete
    suspend fun delete(session: BrushingSession)

    @Query("DELETE FROM brushing_sessions")
    suspend fun deleteAll()
}
