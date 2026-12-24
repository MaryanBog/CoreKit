package com.lockrion.corekit.tools.calculator

internal class CalculatorInput(var expression: String = "", var previewResult: String = "0") {
    private fun updateExpression(next: String) {
        expression = next
        previewResult = if (next.isBlank()) "0" else CalculatorEngine.evaluate(next)
    }
    fun tap(key: String): CalcHistoryItem? {
        val operators = setOf("+", "−", "×", "÷")
        when (key) {
            "C" -> {
                expression = ""
                previewResult = "0"
            }
            "⌫" -> {
                if (expression.isNotEmpty()) {
                    updateExpression(expression.dropLast(1))
                }
            }
            "±" -> { if (expression.isNotBlank()) updateExpression("−($expression)") }
            "sin", "cos", "tan", "ln", "log" -> updateExpression(expression + key + "(")
            "x²" -> {
                if (expression.isNotEmpty() && expression.last().toString() !in operators) {
                    updateExpression(expression + "²")
                }
            }
            "( )" -> {
                val open = expression.count { it == '(' }
                val close = expression.count { it == ')' }
                val last = expression.lastOrNull()
                val bracket = if (open > close && last != null && (last.isDigit() || last == ')' || last == '²' || last == 'π')) {
                    ")"
                } else {
                    "("
                }
                updateExpression(expression + bracket)
            }
            "=" -> {
                if (expression.isNotBlank()) {
                    val finalRes = CalculatorEngine.evaluate(expression, preview = false)
                    if (finalRes != "Error") {
                        val item = CalcHistoryItem(expression = expression, result = finalRes)
                        expression = finalRes
                        previewResult = finalRes
                        return item
                    } else {
                        previewResult = "Error"
                    }
                }
            }
            else -> {
                if (key in operators) {
                    if (expression.isEmpty() && key != "−") return null
                    val last = expression.lastOrNull()?.toString()
                    if (last in operators) {
                        updateExpression(expression.dropLast(1) + key)
                        return null
                    }
                }
                updateExpression(expression + key)
            }
        }
        return null
    }
}

internal data class DiscountResult(val price: Double?, val discount: Double?, val saved: Double?, val total: String?)
internal fun calculateDiscount(price: String, discount: String): DiscountResult {
    val p = price.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val d = discount.replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..100.0 }
    val saved = if (p != null && d != null) p * (d / 100) else null
    val total = if (p != null && saved != null) CalculatorEngine.format(p - saved) else null
    return DiscountResult(p, d, saved, total)
}

internal fun decodeCalcHistory(raw: String): List<CalcHistoryItem> = raw.lineSequence().mapNotNull { line ->
    val parts = line.split("\t", limit = 2)
    if (parts.size == 2) CalcHistoryItem(parts[0], parts[1]) else null
}.take(30).toList()
internal fun encodeCalcHistory(items: List<CalcHistoryItem>): String = items.joinToString("\n") { it.expression + "\t" + it.result }
internal fun addCalcHistory(items: List<CalcHistoryItem>, item: CalcHistoryItem): List<CalcHistoryItem> = listOf(item) + items.take(29)
