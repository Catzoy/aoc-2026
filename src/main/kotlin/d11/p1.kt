package d11

import readAsInput

sealed class Expression(private val act: (Long) -> Long) {
    operator fun invoke(acc: Long): Long = act(acc)

    data class Addition(val value: Long) : Expression({
        it + value
    })

    data class Subtraction(val value: Long) : Expression({
        value - it
    })

    data class Greater(val base: Expression, val gate: Long) : Expression({
        if (it > gate) base(it) else it
    })

    data class Lesser(val base: Expression, val gate: Long) : Expression({
        if (it < gate) base(it) else it
    })
}

fun MatchResult.toExpression(base: (value: Long) -> Expression): Expression {
    val (_, value, sign, gate) = groupValues
    val exp = base(value.toLong())
    if (sign == "" || gate == "") {
        return exp
    }

    return when (sign) {
        "<" -> Expression.Lesser(exp, gate.toLong())
        ">" -> Expression.Greater(exp, gate.toLong())
        else -> error("Sign is not one of [<>] but was $sign\nFor line ${this.value}")
    }
}

fun main() {
    val addition = "acc = acc \\+ (-?\\d+)(?: if acc ([<>]) (-?\\d+))?".toRegex()
    val subtraction = "acc = (-?\\d+) - acc(?: if acc ([<>]) (-?\\d+))?".toRegex()
    val result = readAsInput(day = 11)
        .map { line ->
            addition.find(line)?.toExpression { Expression.Addition(it) }
                ?: subtraction.find(line)?.toExpression { Expression.Subtraction(it) }
                ?: error("Unknown expression for $line")
        }.fold(2026L) { acc, exp ->
            exp(acc)
        }
    println(result)
}