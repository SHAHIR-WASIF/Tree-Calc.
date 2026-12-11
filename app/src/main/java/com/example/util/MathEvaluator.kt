package com.example.util

import kotlin.math.*

object MathEvaluator {
    fun evaluate(expression: String, isRadMode: Boolean, xValue: Double? = null): Double {
        val cleaned = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")

        if (cleaned.isEmpty()) throw IllegalArgumentException("Empty expression")
        return Parser(cleaned, isRadMode, xValue).parse()
    }

    private class Parser(
        val str: String,
        val isRadMode: Boolean,
        val xValue: Double?
    ) {
        var pos = -1
        var ch = 0

        fun nextChar() {
            pos++
            ch = if (pos < str.length) str[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        private fun eatKeyword(keyword: String): Boolean {
            if (pos < 0 || pos + keyword.length > str.length) return false
            if (!str.substring(pos, pos + keyword.length).equals(keyword, ignoreCase = true)) {
                return false
            }
            val afterPos = pos + keyword.length
            val nextCh = if (afterPos < str.length) str[afterPos].code else -1
            if (nextCh in 'a'.code..'z'.code || nextCh in 'A'.code..'Z'.code) {
                return false
            }
            pos = afterPos
            ch = if (pos < str.length) str[pos].code else -1
            return true
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < str.length) throw RuntimeException("Unexpected: " + ch.toChar())
            return x
        }

        // Expression = Term + Term | Term - Term
        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        // Term = SignedFactor (* | / | mod | implicit*) SignedFactor
        fun parseTerm(): Double {
            var x = parseSignedFactor()
            while (true) {
                when {
                    eat('*'.code) -> x *= parseSignedFactor()
                    eat('/'.code) -> {
                        val divisor = parseSignedFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        x /= divisor
                    }
                    eatKeyword("mod") -> {
                        val divisor = parseSignedFactor()
                        if (divisor == 0.0) throw ArithmeticException("Modulo by zero")
                        x %= divisor
                    }
                    isImplicitMulStart() -> x *= parseSignedFactor()
                    else -> return x
                }
            }
        }

        private fun isImplicitMulStart(): Boolean {
            return ch == '('.code ||
                ch == 'π'.code ||
                (ch >= 'a'.code && ch <= 'z'.code) ||
                (ch >= 'A'.code && ch <= 'Z'.code)
        }

        // SignedFactor = +SignedFactor | -SignedFactor | Power
        fun parseSignedFactor(): Double {
            if (eat('+'.code)) return parseSignedFactor()
            if (eat('-'.code)) return -parseSignedFactor()
            return parsePower()
        }

        // Power = Postfix (^ SignedFactor)?
        fun parsePower(): Double {
            var x = parsePostfix()
            if (eat('^'.code)) {
                x = x.pow(parseSignedFactor())
            }
            return x
        }

        // Postfix = Atom (! | %)*
        fun parsePostfix(): Double {
            var x = parseAtom()
            while (true) {
                when {
                    eat('!'.code) -> x = factorial(x)
                    eat('%'.code) -> x /= 100.0
                    else -> return x
                }
            }
        }

        fun parseAtom(): Double {
            val startPos = this.pos
            return when {
                eat('('.code) -> {
                    val x = parseExpression()
                    if (!eat(')'.code)) throw RuntimeException("Missing closing parenthesis")
                    x
                }
                ch == 'π'.code -> {
                    nextChar()
                    PI
                }
                (ch in '0'.code..'9'.code) || ch == '.'.code -> {
                    while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                    if (ch == 'E'.code) {
                        nextChar()
                        if (ch == '+'.code || ch == '-'.code) nextChar()
                        if (ch !in '0'.code..'9'.code) throw RuntimeException("Malformed exponent")
                        while (ch in '0'.code..'9'.code) nextChar()
                    }
                    str.substring(startPos, this.pos).toDouble()
                }
                (ch in 'a'.code..'z'.code) || (ch in 'A'.code..'Z'.code) -> {
                    while ((ch in 'a'.code..'z'.code) || (ch in 'A'.code..'Z'.code)) nextChar()
                    val name = str.substring(startPos, this.pos).lowercase()
                    if (eat('('.code)) {
                        val arg = parseExpression()
                        if (!eat(')'.code)) throw RuntimeException("Missing closing parenthesis")
                        when (name) {
                            "sin" -> if (isRadMode) sin(arg) else sin(Math.toRadians(arg))
                            "cos" -> if (isRadMode) cos(arg) else cos(Math.toRadians(arg))
                            "tan" -> if (isRadMode) tan(arg) else tan(Math.toRadians(arg))
                            "asin" -> if (isRadMode) asin(arg) else Math.toDegrees(asin(arg))
                            "acos" -> if (isRadMode) acos(arg) else Math.toDegrees(acos(arg))
                            "atan" -> if (isRadMode) atan(arg) else Math.toDegrees(atan(arg))
                            "sqrt" -> {
                                if (arg < 0.0) throw ArithmeticException("Negative square root")
                                sqrt(arg)
                            }
                            "cbrt" -> cbrt(arg)
                            "log" -> {
                                if (arg <= 0.0) throw ArithmeticException("Logarithm of non-positive number")
                                log10(arg)
                            }
                            "ln" -> {
                                if (arg <= 0.0) throw ArithmeticException("Logarithm of non-positive number")
                                ln(arg)
                            }
                            "abs" -> abs(arg)
                            "fact" -> factorial(arg)
                            else -> throw RuntimeException("Unknown function: $name")
                        }
                    } else {
                        when (name) {
                            "pi" -> PI
                            "e" -> E
                            "x" -> xValue ?: throw RuntimeException("Variable 'x' is not defined here")
                            else -> throw RuntimeException("Unknown symbol: $name")
                        }
                    }
                }
                else -> throw RuntimeException("Unexpected character: " + ch.toChar())
            }
        }

        private fun factorial(value: Double): Double {
            if (value < 0.0 || value % 1.0 != 0.0) {
                throw IllegalArgumentException("Factorial requires a non-negative integer")
            }
            val n = value.toInt()
            if (n > 170) throw ArithmeticException("Factorial overflow")
            var result = 1.0
            for (i in 2..n) {
                result *= i
            }
            return result
        }
    }
}
