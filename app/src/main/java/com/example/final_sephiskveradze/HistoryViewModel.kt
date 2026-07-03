package com.example.final_sephiskveradze

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.final_sephiskveradze.data.AppDatabase
import com.example.final_sephiskveradze.data.BrushingSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).brushingDao()

    private val _sessions = MutableStateFlow<List<BrushingSession>>(emptyList())
    val sessions: StateFlow<List<BrushingSession>> = _sessions.asStateFlow()

    private val _filter = MutableStateFlow(SessionFilter.COMPLETED)
    val filter: StateFlow<SessionFilter> = _filter.asStateFlow()

    private val _streakStats = MutableStateFlow(StreakStats())
    val streakStats: StateFlow<StreakStats> = _streakStats.asStateFlow()

    val filteredSessions: StateFlow<List<BrushingSession>> = combine(_sessions, _filter) { list, filter ->
        when (filter) {
            SessionFilter.ALL -> list
            SessionFilter.COMPLETED -> list.filter { it.completed }
            SessionFilter.INCOMPLETE -> list.filter { !it.completed }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            dao.getAllSessions().collect { list ->
                _sessions.value = list
                _streakStats.value = StreakCalculator.calculate(list)
            }
        }
    }

    fun setFilter(filter: SessionFilter) {
        _filter.value = filter
    }

    fun deleteSession(session: BrushingSession) {
        viewModelScope.launch { dao.delete(session) }
    }

    fun deleteAll() {
        viewModelScope.launch { dao.deleteAll() }
    }
}
