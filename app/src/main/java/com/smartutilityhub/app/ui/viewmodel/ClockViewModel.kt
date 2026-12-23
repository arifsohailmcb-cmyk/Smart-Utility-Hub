package com.smartutilityhub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StopwatchUiState(
    val elapsedMillis: Long = 0L,
    val isRunning: Boolean = false,
    val laps: List<Long> = emptyList()
)

data class TimerUiState(
    val totalSeconds: Int = 300,
    val remainingSeconds: Int = 300,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false
)

class ClockViewModel : ViewModel() {

    private val _stopwatch = MutableStateFlow(StopwatchUiState())
    val stopwatch: StateFlow<StopwatchUiState> = _stopwatch.asStateFlow()

    private val _timer = MutableStateFlow(TimerUiState())
    val timer: StateFlow<TimerUiState> = _timer.asStateFlow()

    private var stopwatchJob: Job? = null
    private var stopwatchStartTime = 0L
    private var accumulatedMillis = 0L

    private var timerJob: Job? = null

    fun toggleStopwatch() {
        if (_stopwatch.value.isRunning) {
            pauseStopwatch()
        } else {
            startStopwatch()
        }
    }

    private fun startStopwatch() {
        if (_stopwatch.value.isRunning) return
        stopwatchStartTime = System.currentTimeMillis()
        _stopwatch.update { it.copy(isRunning = true) }
        stopwatchJob = viewModelScope.launch {
            while (true) {
                val elapsed = accumulatedMillis + (System.currentTimeMillis() - stopwatchStartTime)
                _stopwatch.update { it.copy(elapsedMillis = elapsed) }
                delay(33L)
            }
        }
    }

    private fun pauseStopwatch() {
        stopwatchJob?.cancel()
        stopwatchJob = null
        accumulatedMillis = _stopwatch.value.elapsedMillis
        _stopwatch.update { it.copy(isRunning = false) }
    }

    fun recordLap() {
        val current = _stopwatch.value
        if (!current.isRunning && current.elapsedMillis == 0L) return
        _stopwatch.update { it.copy(laps = listOf(current.elapsedMillis) + it.laps) }
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        stopwatchJob = null
        accumulatedMillis = 0L
        _stopwatch.value = StopwatchUiState()
    }

    fun setTimerPreset(seconds: Int) {
        timerJob?.cancel()
        timerJob = null
        _timer.value = TimerUiState(
            totalSeconds = seconds,
            remainingSeconds = seconds,
            isRunning = false,
            isFinished = false
        )
    }

    fun toggleTimer() {
        val current = _timer.value
        if (current.isRunning) {
            timerJob?.cancel()
            timerJob = null
            _timer.update { it.copy(isRunning = false) }
        } else {
            if (current.remainingSeconds <= 0) {
                _timer.update { it.copy(remainingSeconds = it.totalSeconds, isFinished = false) }
            }
            _timer.update { it.copy(isRunning = true, isFinished = false) }
            timerJob = viewModelScope.launch {
                while (_timer.value.remainingSeconds > 0) {
                    delay(1000L)
                    _timer.update { state ->
                        val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                        state.copy(
                            remainingSeconds = next,
                            isRunning = next > 0,
                            isFinished = next == 0
                        )
                    }
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null
        _timer.update {
            it.copy(
                remainingSeconds = it.totalSeconds,
                isRunning = false,
                isFinished = false
            )
        }
    }
}
