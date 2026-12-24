package com.lockrion.corekit.tools.calculator

import kotlin.test.*

class CalculatorInputTest {
    private fun input(vararg keys: String) = CalculatorInput().apply { keys.forEach { tap(it) } }
    @Test fun equalsAddsHistory() { val s = input("2", "+", "3"); assertEquals(CalcHistoryItem("2+3", "5"), s.tap("=")); assertEquals("5", s.expression) }
    @Test fun clear() { val s = input("2", "+", "3", "C"); assertEquals("", s.expression); assertEquals("0", s.previewResult) }
    @Test fun backspace() { val s = input("1", "2", "⌫"); assertEquals("1", s.previewResult) }
    @Test fun operatorReplacement() { assertEquals("2×3", input("2", "+", "×", "3").expression) }
    @Test fun leadingOperatorIgnored() { assertEquals("", input("+").expression) }
    @Test fun brackets() { assertEquals("20", input("( )", "2", "+", "3", "( )", "×", "4").previewResult) }
    @Test fun square() { assertEquals("81", input("9", "x²").previewResult) }
    @Test fun scientific() { assertEquals("0.5", input("sin", "3", "0", "( )").previewResult) }
    @Test fun sign() { assertEquals("-5", input("5", "±").previewResult) }
    @Test fun invalidEqualsNoHistory() { val s = input("1", "÷", "0"); assertNull(s.tap("=")); assertEquals("Error", s.previewResult) }
    @Test fun emptyEqualsNoHistory() { assertNull(CalculatorInput().tap("=")) }
    @Test fun historyRoundTrip() { val h = listOf(CalcHistoryItem("2+3", "5"), CalcHistoryItem("9²", "81")); assertEquals(h, decodeCalcHistory(encodeCalcHistory(h))) }
    @Test fun historyLimitAndOrder() { val h = (1..30).map { CalcHistoryItem("$it", "$it") }; val newest = CalcHistoryItem("99", "99"); val result = addCalcHistory(h, newest); assertEquals(30, result.size); assertEquals(newest, result.first()); assertEquals(h[28], result.last()) }
    @Test fun emptyHistory() { assertEquals(emptyList(), decodeCalcHistory(encodeCalcHistory(emptyList()))) }
    @Test fun malformedHistory() { assertEquals(listOf(CalcHistoryItem("1", "1")), decodeCalcHistory("bad\n1\t1")) }
}

class CalculatorDiscountTest {
    @Test fun standard() { val r = calculateDiscount("250", "20"); assertEquals("200", r.total); assertEquals(50.0, r.saved) }
    @Test fun zeroDiscount() { assertEquals("250", calculateDiscount("250", "0").total) }
    @Test fun fullDiscount() { assertEquals("0", calculateDiscount("250", "100").total) }
    @Test fun zeroPrice() { assertEquals("0", calculateDiscount("0", "20").total) }
    @Test fun decimalComma() { assertEquals("9.45", calculateDiscount("10,5", "10").total) }
    @Test fun presets() { listOf(5,10,20,25,30,40,50,75).forEach { assertEquals((100-it).toString(), calculateDiscount("100", it.toString()).total) } }
    @Test fun invalidPrice() { listOf("", "-1", "abc", "NaN", "Infinity").forEach { assertNull(calculateDiscount(it, "20").total, it) } }
    @Test fun invalidDiscount() { listOf("", "-1", "101", "abc", "NaN", "Infinity").forEach { assertNull(calculateDiscount("100", it).total, it) } }
    @Test fun reset() { val r = calculateDiscount("", ""); assertNull(r.total); assertNull(r.saved) }
}
