package com.lockrion.corekit.tools.calculator

actual fun evaluatePreciseMath(expression: String): String {
    return try {
        var pos = 0
        fun peek(): Char? = expression.getOrNull(pos)
        fun consume(): Char = expression[pos++]

        fun parsePrimary(): Double {
            var sign = 1.0
            while (peek() == '+' || peek() == '-') {
                if (consume() == '-') sign = -sign
            }
            val start = pos
            while (peek()?.let { it.isDigit() || it == '.' } == true) consume()
            var num = expression.substring(start, pos).toDouble()
            if (peek() == '%') { consume(); num /= 100.0 }
            return sign * num
        }

        fun parseTerm(): Double {
            var left = parsePrimary()
            while (peek() == '*' || peek() == '/') {
                val op = consume()
                val right = parsePrimary()
                left = if (op == '*') left * right else left / right
            }
            return left
        }

        var result = parseTerm()
        while (peek() == '+' || peek() == '-') {
            val op = consume()
            val right = parseTerm()
            result = if (op == '+') result + right else result - right
        }
        if (result.isNaN() || result.isInfinite()) "Error"
        else result.toString().removeSuffix(".0")
    } catch (_: Exception) {
        "Error"
    }
}
