package com.levelup.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.levelup.app.data.model.*
import com.levelup.app.data.repository.GameRepository
import com.levelup.app.data.repository.LogResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class GameUiState(
    val character: Character = Character(),
    val recentLogs: List<ActivityLog> = emptyList(),
    val activeChallenges: List<Challenge> = emptyList(),
    val allChallenges: List<Challenge> = emptyList(),
    val recentStats: List<DailyStat> = emptyList(),
    val isLoading: Boolean = true
)

sealed class GameEvent {
    data class ActivityLogged(val result: LogResult) : GameEvent()
    data class ChallengeCompleted(val challenge: Challenge) : GameEvent()
    data class Error(val message: String) : GameEvent()
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val repo: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>()
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch { repo.initIfNeeded() }

        // Combine all streams into a single UI state
        viewModelScope.launch {
            combine(
                repo.observeCharacter().filterNotNull(),
                repo.observeRecentLogs(),
                repo.observeActiveChallenges(),
                repo.observeAllChallenges(),
                repo.observeRecentStats(30)
            ) { char, logs, active, all, stats ->
                GameUiState(
                    character        = char,
                    recentLogs       = logs.take(50),
                    activeChallenges = active,
                    allChallenges    = all,
                    recentStats      = stats,
                    isLoading        = false
                )
            }.collect { _uiState.value = it }
        }
    }

    fun logActivity(
        title: String,
        category: ActivityCategory,
        difficulty: Difficulty,
        durationMinutes: Int,
        notes: String = ""
    ) {
        viewModelScope.launch {
            try {
                val result = repo.logActivity(title, category, difficulty, durationMinutes, notes)
                _events.emit(GameEvent.ActivityLogged(result))
                result.completedChallenges.forEach { c ->
                    _events.emit(GameEvent.ChallengeCompleted(c))
                }
            } catch (e: Exception) {
                _events.emit(GameEvent.Error(e.message ?: "Unknown error"))
            }
        }
    }

    fun acceptChallenge(challengeId: Long) {
        viewModelScope.launch { repo.acceptChallenge(challengeId) }
    }

    fun addCustomChallenge(challenge: Challenge) {
        viewModelScope.launch { repo.addChallenge(challenge) }
    }

    fun deleteChallenge(challenge: Challenge) {
        viewModelScope.launch { repo.deleteChallenge(challenge) }
    }

    fun updateCharacterName(name: String) {
        viewModelScope.launch { repo.updateCharacterName(name) }
    }

    // Range query for stats screen
    private val _statsRange = MutableStateFlow(Pair(
        LocalDate.now().minusDays(29), LocalDate.now()
    ))
    val statsRange = _statsRange.asStateFlow()

    val rangeStats = _statsRange.flatMapLatest { (from, to) ->
        repo.observeStatRange(from, to)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setStatsRange(from: LocalDate, to: LocalDate) {
        _statsRange.value = Pair(from, to)
    }
}
