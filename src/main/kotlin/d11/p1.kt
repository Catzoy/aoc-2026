package d11

import readAsInput

sealed class Expression(
    private val act: (Long) -> Long,
    private val rev: (LongRange) -> List<LongRange>
) {
    operator fun invoke(acc: Long): Long = act(acc)
    fun reverse(acc: LongRange): List<LongRange> = rev(acc)

    data class Addition(val value: Long) : Expression(
        act = { it + value },
        rev = { listOf((it.first - value)..(it.last - value)) },
    )

    data class Subtraction(val value: Long) : Expression(
        act = { value - it },
        rev = { listOf((value - it.last)..(value - it.first)) },
    )

    data class Greater(val base: Expression, val gate: Long) : Expression(
        act = { if (it > gate) base(it) else it },
        rev = {
            buildList {
                val r = base.reverse(it).single()
                if (r.first > gate) {
                    add(r)
                } else if (r.last > gate) {
                    add(gate + 1..r.last)
                }
                if (it.last <= gate) {
                    add(it)
                } else if (it.first <= gate) {
                    add(it.first..gate)
                }
            }
        },
    )


    data class Lesser(val base: Expression, val gate: Long) : Expression(
        act = { if (it < gate) base(it) else it },
        rev = {
            buildList {
                val r = base.reverse(it).single()
                if (r.last < gate) {
                    add(r)
                } else if (r.first < gate) {
                    add(r.first..<gate)
                }
                if (it.first >= gate) {
                    add(it)
                } else if (it.last >= gate) {
                    add(gate..it.last)
                }
            }
        },
    )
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