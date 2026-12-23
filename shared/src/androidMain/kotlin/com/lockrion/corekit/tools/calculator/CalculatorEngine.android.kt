package com.lockrion.corekit.tools.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.sqrt

actual fun evaluatePreciseMath(expression: String): String {
    return try {
        val value = parseBigDecimal(expression)
        value.stripTrailingZeros().toPlainString()
    } catch (_: Exception) {
        "Error"
    }
}

private fun parseBigDecimal(expr: String): BigDecimal {
    var pos = 0
    val mc = MathContext(24, RoundingMode.HALF_UP)

    fun peek(): Char? = expr.getOrNull(pos)
    fun consume(): Char = expr[pos++]

    fun parsePrimary(): BigDecimal {
        var negative = false
        while (peek() == '+' || peek() == '-') {
            if (consume() == '-') negative = !negative
        }

        var num: BigDecimal = when {
            peek() == '√' -> {
                consume()
                val inner = parsePrimary()
                if (inner < BigDecimal.ZERO) throw ArithmeticException("Negative sqrt")
                BigDecimal.valueOf(sqrt(inner.toDouble()))
            }
            peek() == '(' -> {
                consume()
                var res = parsePrimary()
                while (peek() in listOf('*', '/', '+', '-')) {
                    val op = consume()
                    val right = parsePrimary()
                    res = when (op) {
                        '*' -> res.multiply(right, mc)
                        '/' -> res.divide(right, 12, RoundingMode.HALF_UP)
                        '+' -> res.add(right, mc)
                        else -> res.subtract(right, mc)
                    }
                }
                if (peek() == ')') consume()
                res
            }
            else -> {
                val start = pos
                while (peek()?.let { it.isDigit() || it == '.' } == true) {
                    consume()
                }
                BigDecimal(expr.substring(start, pos))
            }
        }

        while (peek() == '²' || peek() == '%') {
            when (consume()) {
                '²' -> num = num.multiply(num, mc)
                '%' -> num = num.divide(BigDecimal(100), mc)
            }
        }

        return if (negative) num.negate() else num
    }

    fun parseTerm(): BigDecimal {
        var left = parsePrimary()
        while (peek() == '*' || peek() == '/' || peek() == '(' || peek() == '√') {
            val op = if (peek() == '*' || peek() == '/') consume() else '*'
            val right = parsePrimary()
            left = if (op == '*') {
                left.multiply(right, mc)
            } else {
                if (right.compareTo(BigDecimal.ZERO) == 0) throw ArithmeticException("Div by zero")
                left.divide(right, 12, RoundingMode.HALF_UP)
            }
        }
        return left
    }

    fun parseExpression(): BigDecimal {
        var result = parseTerm()
        while (peek() == '+' || peek() == '-') {
            val op = consume()
            val right = parseTerm()
            result = if (op == '+') result.add(right, mc) else result.subtract(right, mc)
        }
        return result
    }

    return parseExpression()
}
