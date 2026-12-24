package com.lockrion.corekit.tools.calculator

import kotlin.test.Test
import kotlin.test.assertEquals

class CalculatorEngineTest {
    private fun check(expression: String, expected: String, preview: Boolean = false) {
        assertEquals(expected, CalculatorEngine.evaluate(expression, preview), expression)
    }

    @Test fun addition() = check("25+17", "42")
    @Test fun subtraction() = check("15−27", "-12")
    @Test fun multiplication() = check("12×8", "96")
    @Test fun division() = check("100÷4", "25")
    @Test fun precedence() = check("2+3×4", "14")
    @Test fun parentheses() = check("(2+3)×4", "20")
    @Test fun nestedPrecedence() = check("(2+3×4)", "14")
    @Test fun decimalPrecision() = check("0.1+0.2", "0.3")
    @Test fun decimalComma() = check("1,5+2,5", "4")
    @Test fun percent() = check("200×10%", "20")
    @Test fun squareRoot() = check("√(144)", "12")
    @Test fun square() = check("9²", "81")
    @Test fun power() = check("2^10", "1024")
    @Test fun rightAssociativePower() = check("2^3^2", "512")
    @Test fun negativePower() = check("2^-2", "0.25")
    @Test fun negativeSign() = check("-(-5)", "5")
    @Test fun sine() = check("sin(30)", "0.5")
    @Test fun cosine() = check("cos(60)", "0.5")
    @Test fun tangent() = check("tan(45)", "1")
    @Test fun logarithm() = check("log(1000)", "3")
    @Test fun naturalLog() = check("ln(1)", "0")
    @Test fun divisionByZero() = check("10÷0", "Error")
    @Test fun negativeRoot() = check("√(-1)", "Error")
    @Test fun invalidLog() = check("ln(0)", "Error")
    @Test fun undefinedTangent() = check("tan(90)", "Error")
    @Test fun incompleteExpression() = check("2+", "Error")
    @Test fun unclosedParenthesis() = check("(2+3", "Error")
    @Test fun invalidNumber() = check("1..2", "Error")
    @Test fun unknownFunction() = check("foo(2)", "Error")
    @Test fun implicitMultiplication() = check("2(3+4)", "14")
    @Test fun zero() = check("0", "0")
    @Test fun previewTrailingOperator() = check("2+", "2", true)
    @Test fun previewOpenParenthesis() = check("(2+3", "5", true)
    @Test fun previewEmpty() = check("", "0", true)
}
