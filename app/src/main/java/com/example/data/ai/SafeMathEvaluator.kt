package com.example.data.ai

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure Kotlin recursive-descent math expression evaluator — zero script engine, zero eval injection.
 */
object SafeMathEvaluator {

    fun evaluate(raw: String): Result<Double> = runCatching {
        val cleaned = raw.trim()
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
        require(cleaned.isNotEmpty()) { "Empty expression" }
        val parser = Parser(cleaned)
        val result = parser.parseExpression()
        parser.skipWhitespace()
        require(parser.isAtEnd()) { "Unexpected token near '${parser.remaining()}'" }
        require(result.isFinite()) { "Result is not a finite number" }
        result
    }

    fun formatResult(value: Double): String {
        val rounded = kotlin.math.round(value)
        return if (abs(value - rounded) < 1e-10 && abs(value) < 1e15) {
            rounded.toLong().toString()
        } else {
            "%.8f".format(value).trimEnd('0').trimEnd('.')
        }
    }

    private class Parser(private val src: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= src.length
        fun remaining(): String = src.substring(pos.coerceAtMost(src.length))

        fun skipWhitespace() {
            while (!isAtEnd() && src[pos].isWhitespace()) pos++
        }

        private fun consume(expected: Char): Boolean {
            skipWhitespace()
            if (!isAtEnd() && src[pos] == expected) {
                pos++
                return true
            }
            return false
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    consume('+') -> x + parseTerm()
                    consume('-') -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                x = when {
                    consume('*') -> x * parsePower()
                    consume('/') -> {
                        val d = parsePower()
                        require(d != 0.0) { "Division by zero" }
                        x / d
                    }
                    consume('%') -> {
                        val d = parsePower()
                        require(d != 0.0) { "Modulo by zero" }
                        x % d
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            return if (consume('^')) {
                base.pow(parsePower())
            } else {
                base
            }
        }

        private fun parseUnary(): Double = when {
            consume('+') -> parseUnary()
            consume('-') -> -parseUnary()
            else -> parsePrimary()
        }

        private fun parsePrimary(): Double {
            skipWhitespace()
            if (consume('(')) {
                val x = parseExpression()
                require(consume(')')) { "Missing closing parenthesis ')'" }
                return x
            }
            if (!isAtEnd() && (src[pos].isDigit() || src[pos] == '.')) {
                val start = pos
                while (!isAtEnd() && (src[pos].isDigit() || src[pos] == '.')) pos++
                return src.substring(start, pos).toDouble()
            }
            if (!isAtEnd() && src[pos].isLetter()) {
                val start = pos
                while (!isAtEnd() && (src[pos].isLetterOrDigit() || src[pos] == '_')) pos++
                val name = src.substring(start, pos).lowercase()
                return when (name) {
                    "pi" -> Math.PI
                    "e" -> Math.E
                    "sqrt" -> sqrt(parsePrimary())
                    "abs" -> abs(parsePrimary())
                    "sin" -> sin(Math.toRadians(parsePrimary()))
                    "cos" -> cos(Math.toRadians(parsePrimary()))
                    "tan" -> tan(Math.toRadians(parsePrimary()))
                    "ln" -> ln(parsePrimary())
                    "log" -> log10(parsePrimary())
                    "exp" -> exp(parsePrimary())
                    else -> error("Unknown function or constant '$name'")
                }
            }
            error("Unexpected character '${if (isAtEnd()) "EOF" else src[pos]}'")
        }
    }
}
