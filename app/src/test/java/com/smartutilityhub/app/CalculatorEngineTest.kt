package com.smartutilityhub.app

import com.smartutilityhub.app.domain.CalculatorEngine
import com.smartutilityhub.app.domain.EvalResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun basicArithmeticAndPrecedence() {
        val result = CalculatorEngine.evaluate("2+3×4-10÷2")
        assertTrue(result is EvalResult.Success)
        assertEquals("9", (result as EvalResult.Success).formatted)
    }

    @Test
    fun avoidsFloatingPointDrift() {
        val result = CalculatorEngine.evaluate("0.1+0.2")
        assertTrue(result is EvalResult.Success)
        assertEquals("0.3", (result as EvalResult.Success).formatted)
    }

    @Test
    fun parenthesesAndImplicitMultiplication() {
        val result = CalculatorEngine.evaluate("2(3+5)")
        assertTrue(result is EvalResult.Success)
        assertEquals("16", (result as EvalResult.Success).formatted)
    }

    @Test
    fun percentageEvaluation() {
        val result = CalculatorEngine.evaluate("200×15%")
        assertTrue(result is EvalResult.Success)
        assertEquals("30", (result as EvalResult.Success).formatted)
    }

    @Test
    fun divideByZeroReturnsError() {
        val result = CalculatorEngine.evaluate("42÷0")
        assertTrue(result is EvalResult.Error)
        assertEquals("Cannot divide by 0", (result as EvalResult.Error).message)
    }
}
