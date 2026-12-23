package com.smartutilityhub.app.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface EvalResult {
    data class Success(val value: BigDecimal, val formatted: String) : EvalResult
    data class Error(val message: String) : EvalResult
}

/**
 * Pure Kotlin recursive-descent arithmetic expression evaluator using BigDecimal
 * to avoid IEEE-754 floating-point drift (e.g., 0.1 + 0.2 == 0.3).
 *
 * Supports: +, -, × (or *), ÷ (or /), %, parentheses (), unary +/-, and decimals.
 */
object CalculatorEngine {

    private val mathContext = MathContext(16, RoundingMode.HALF_UP)

    fun evaluate(rawExpression: String): EvalResult {
        val sanitized = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace("\\s+".toRegex(), "")

        if (sanitized.isBlank()) {
            return EvalResult.Error("Empty expression")
        }

        // Balance any unclosed trailing parentheses so live preview feels smart
        val openCount = sanitized.count { it == '(' }
        val closeCount = sanitized.count { it == ')' }
        val balanced = if (openCount > closeCount) {
            sanitized + ")".repeat(openCount - closeCount)
        } else {
            sanitized
        }

        return try {
            val parser = Parser(balanced)
            val result = parser.parseExpression()
            if (parser.hasMore()) {
                EvalResult.Error("Invalid syntax")
            } else {
                EvalResult.Success(result, formatNumber(result))
            }
        } catch (e: ArithmeticException) {
            EvalResult.Error(e.message ?: "Math error")
        } catch (e: IllegalArgumentException) {
            EvalResult.Error(e.message ?: "Invalid expression")
        }
    }

    fun formatNumber(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }

        val absVal = normalized.abs()
        val symbols = DecimalFormatSymbols(Locale.US)

        return if (absVal.compareTo(BigDecimal.ZERO) != 0 &&
            (absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-7"))
        ) {
            val sciFormat = DecimalFormat("0.######E0", symbols)
            sciFormat.format(normalized)
        } else {
            val rounded = normalized.setScale(
                minOf(maxOf(normalized.scale(), 0), 8),
                RoundingMode.HALF_UP
            ).stripTrailingZeros()
            val plain = rounded.toPlainString()
            val parts = plain.split(".")
            val intPart = parts[0]
            val isNegative = intPart.startsWith("-")
            val digits = if (isNegative) intPart.substring(1) else intPart
            val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
            val prefix = if (isNegative) "-" else ""
            if (parts.size == 2 && parts[1].isNotEmpty()) {
                "$prefix$grouped.${parts[1]}"
            } else {
                "$prefix$grouped"
            }
        }
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun hasMore(): Boolean = pos < input.length

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun consume(): Char = input[pos++]

        fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> {
                        consume()
                        left = left.add(parseTerm(), mathContext)
                    }
                    '-' -> {
                        consume()
                        left = left.subtract(parseTerm(), mathContext)
                    }
                    else -> return left
                }
            }
        }

        private fun parseTerm(): BigDecimal {
            var left = parseFactor()
            while (true) {
                when (peek()) {
                    '*' -> {
                        consume()
                        left = left.multiply(parseFactor(), mathContext)
                    }
                    '/' -> {
                        consume()
                        val divisor = parseFactor()
                        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Cannot divide by 0")
                        }
                        left = left.divide(divisor, mathContext)
                    }
                    '(' -> {
                        // Support implicit multiplication like 2(3+4)
                        left = left.multiply(parseFactor(), mathContext)
                    }
                    else -> return left
                }
            }
        }

        private fun parseFactor(): BigDecimal {
            var value = parsePrimary()
            while (peek() == '%') {
                consume()
                value = value.divide(BigDecimal(100), mathContext)
            }
            return value
        }

        private fun parsePrimary(): BigDecimal {
            val ch = peek() ?: throw IllegalArgumentException("Incomplete")
            return when {
                ch == '+' -> {
                    consume()
                    parseFactor()
                }
                ch == '-' -> {
                    consume()
                    parseFactor().negate()
                }
                ch == '(' -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() != ')') {
                        throw IllegalArgumentException("Missing ')'")
                    }
                    consume()
                    inner
                }
                ch.isDigit() || ch == '.' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected '$ch'")
            }
        }

        private fun parseNumber(): BigDecimal {
            val start = pos
            var dotSeen = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !dotSeen) {
                    dotSeen = true
                    pos++
                } else {
                    break
                }
            }
            val token = input.substring(start, pos)
            if (token == "." || token.isEmpty()) {
                throw IllegalArgumentException("Invalid number")
            }
            return BigDecimal(token)
        }
    }
}
