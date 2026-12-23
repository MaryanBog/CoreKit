package com.lockrion.corekit.tools.calculator

import kotlin.math.*

data class CalcHistoryItem(val expression: String, val result: String)
expect fun evaluatePreciseMath(expression: String): String

object CalculatorEngine {
    fun evaluate(rawExpression: String, preview: Boolean = true): String = try {
        var s = rawExpression.replace("×", "*").replace("÷", "/").replace("−", "-").replace(",", ".").replace(" ", "")
        if (preview) {
            s = s.trimEnd('+', '-', '*', '/', '^')
            val missing = s.count { it == '(' } - s.count { it == ')' }
            if (missing > 0) s += ")".repeat(missing)
        }
        if (s.isEmpty()) "0" else format(Parser(s).parse())
    } catch (_: Exception) { "Error" }

    fun format(value: Double): String {
        require(value.isFinite())
        if (value == 0.0) return "0"
        val rounded = if (abs(value) in 1e-9..1e12) round(value * 1e12) / 1e12 else value
        return rounded.toString().removeSuffix(".0")
    }

    private class Parser(val s: String) {
        var p = 0
        fun take(c: Char): Boolean = if (s.getOrNull(p) == c) { p++; true } else false
        fun parse(): Double = sum().also { require(p == s.length) }
        fun sum(): Double {
            var x = term()
            while (true) x = when { take('+') -> x + term(); take('-') -> x - term(); else -> return x }
        }
        fun term(): Double {
            var x = unary()
            while (true) x = when { take('*') -> x * unary(); take('/') -> x / unary(); s.getOrNull(p) in listOf('(', 'π', '√') -> x * unary(); else -> return x }
        }
        fun unary(): Double = when { take('+') -> unary(); take('-') -> -unary(); else -> power() }
        fun power(): Double {
            var x = primary()
            while (true) x = when { take('%') -> x / 100; take('²') -> x*x; else -> break }
            return if (take('^')) x.pow(unary()) else x
        }
        fun primary(): Double {
            if (take('(')) return sum().also { require(take(')')) }
            if (take('π')) return PI
            if (take('√')) return sqrt(primary())
            val start = p
            while (s.getOrNull(p)?.isLetter() == true) p++
            if (p > start) {
                val name = s.substring(start,p)
                require(take('(')); val x = sum(); require(take(')'))
                return when(name) { "sin" -> sin(x*PI/180); "cos" -> cos(x*PI/180); "tan" -> { require(abs(cos(x*PI/180)) > 1e-12); tan(x*PI/180) }; "ln" -> ln(x); "log" -> log10(x); else -> error("Unknown function") }
            }
            while (s.getOrNull(p)?.let { it.isDigit() || it == '.' } == true) p++
            if (s.getOrNull(p) in listOf('E','e')) { p++; if (!take('+')) take('-'); while(s.getOrNull(p)?.isDigit() == true) p++ }
            return s.substring(start,p).toDouble()
        }
    }
}
