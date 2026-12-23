package com.smartutilityhub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartutilityhub.app.data.preferences.CalcHistoryEntry
import com.smartutilityhub.app.data.preferences.UserPreferencesRepository
import com.smartutilityhub.app.domain.CalculatorEngine
import com.smartutilityhub.app.domain.EvalResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false
)

class CalculatorViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    val history: StateFlow<List<CalcHistoryEntry>> =
        preferencesRepository.preferencesFlow
            .map { it.calcHistory }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val next = if (base == "0" && digit != ".") digit else base + digit
            computeState(next, justEvaluated = false)
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "0" else state.expression
            val lastNumber = base.takeLastWhile { it.isDigit() || it == '.' }
            if (lastNumber.contains('.')) {
                return@update state
            }
            val next = when {
                base.isEmpty() || base.last() in listOf('+', '−', '×', '÷', '(') -> "${base}0."
                base.last() == ')' || base.last() == '%' -> "${base}×0."
                else -> "$base."
            }
            computeState(next, justEvaluated = false)
        }
    }

    fun onOperator(op: String) {
        _uiState.update { state ->
            if (state.expression.isEmpty()) {
                return@update if (op == "−") computeState("−", justEvaluated = false) else state
            }
            val last = state.expression.last()
            val next = when {
                last in listOf('+', '−', '×', '÷') -> state.expression.dropLast(1) + op
                last == '(' -> if (op == "−") state.expression + op else state.expression
                else -> state.expression + op
            }
            computeState(next, justEvaluated = false)
        }
    }

    fun onParenthesis() {
        _uiState.update { state ->
            val expr = if (state.justEvaluated) "" else state.expression
            val openCount = expr.count { it == '(' }
            val closeCount = expr.count { it == ')' }
            val last = expr.lastOrNull()
            val appendClose = openCount > closeCount &&
                last != null &&
                (last.isDigit() || last == ')' || last == '%')
            val next = expr + if (appendClose) ")" else "("
            computeState(next, justEvaluated = false)
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            val last = state.expression.lastOrNull() ?: return@update state
            if (last.isDigit() || last == ')') {
                computeState(state.expression + "%", justEvaluated = false)
            } else {
                state
            }
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) return@update computeState("−", justEvaluated = false)

            // Toggle leading minus on the entire simple number or wrap last number
            val trimmed = expr.trimEnd()
            if (trimmed.startsWith("−") && trimmed.drop(1).all { it.isDigit() || it == '.' }) {
                return@update computeState(trimmed.drop(1), justEvaluated = false)
            }
            if (trimmed.all { it.isDigit() || it == '.' }) {
                return@update computeState("−$trimmed", justEvaluated = false)
            }

            // Otherwise find start of last numeric token
            val idx = trimmed.indexOfLast { it in listOf('+', '−', '×', '÷', '(') }
            val next = if (idx >= 2 && trimmed[idx] == '−' && trimmed[idx - 1] == '(') {
                trimmed.removeRange(idx - 1, idx + 1)
            } else if (idx >= 0 && idx < trimmed.lastIndex) {
                trimmed.substring(0, idx + 1) + "(−" + trimmed.substring(idx + 1)
            } else {
                trimmed
            }
            computeState(next, justEvaluated = false)
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val next = state.expression.dropLast(1)
            computeState(next, justEvaluated = false)
        }
    }

    fun onClear() {
        _uiState.value = CalculatorUiState()
    }

    fun onEquals() {
        val current = _uiState.value
        if (current.expression.isBlank()) return

        when (val eval = CalculatorEngine.evaluate(current.expression)) {
            is EvalResult.Success -> {
                val cleanExpr = current.expression
                val formatted = eval.formatted
                val rawValue = formatted.replace(",", "")
                viewModelScope.launch {
                    if (cleanExpr != formatted && cleanExpr != rawValue) {
                        preferencesRepository.addCalcHistory(cleanExpr, formatted)
                    }
                }
                _uiState.value = CalculatorUiState(
                    expression = rawValue,
                    previewResult = formatted,
                    isError = false,
                    errorMessage = null,
                    justEvaluated = true
                )
            }
            is EvalResult.Error -> {
                _uiState.update {
                    it.copy(isError = true, errorMessage = eval.message)
                }
            }
        }
    }

    fun applyHistoryEntry(entry: CalcHistoryEntry) {
        val raw = entry.result.replace(",", "")
        _uiState.value = computeState(raw, justEvaluated = false)
    }

    fun clearHistory() = viewModelScope.launch {
        preferencesRepository.clearCalcHistory()
    }

    private fun computeState(expression: String, justEvaluated: Boolean): CalculatorUiState {
        if (expression.isBlank()) return CalculatorUiState()
        val containsOperator = expression.any { it in listOf('+', '−', '×', '÷', '%', '(') }
        val preview = if (containsOperator) {
            when (val res = CalculatorEngine.evaluate(expression)) {
                is EvalResult.Success -> res.formatted
                is EvalResult.Error -> ""
            }
        } else {
            ""
        }
        return CalculatorUiState(
            expression = expression,
            previewResult = preview,
            isError = false,
            errorMessage = null,
            justEvaluated = justEvaluated
        )
    }

    class Factory(
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalculatorViewModel(preferencesRepository) as T
        }
    }
}
