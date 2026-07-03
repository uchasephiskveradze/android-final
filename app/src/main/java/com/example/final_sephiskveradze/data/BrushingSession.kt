package com.example.final_sephiskveradze.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "brushing_sessions")
data class BrushingSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val durationSeconds: Int = 180,
    val completed: Boolean = false
)
