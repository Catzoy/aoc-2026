package d05

import readAsInput

fun interface Pressable {
    fun press(cur: Int): Int
}

sealed class Button(val press: (Int) -> Int) : Pressable {
    override fun press(cur: Int): Int = press.invoke(cur)

    data object Oct : Button({ cur ->
        Integer.toOctalString(cur).toInt()
    })

    data object BackSpace : Button({ cur ->
        cur.toString().dropLast(1).ifEmpty { "0" }.toInt()
    })

    data class Decimal(val a: Int) : Button({ cur ->
        (cur.toString() + a.toString()).toInt()
    })

    data class Times(val a: Int) : Button({ cur ->
        cur * a
    })

    data class Div(val a: Int) : Button({ cur ->
        cur / a
    })

    data class Convert(val a: Int, val b: Int) : Button({ cur ->
        cur.toString().replace(a.digitToChar(), b.digitToChar()).toInt()
    })
}

fun parseKeyboard(buttons: String): List<Button> {
    val btn = Regex("\\[(.+?)]")
    return btn.findAll(buttons).map { result ->
        val (_, g) = result.groupValues
        when (g) {
            "oct" -> Button.Oct
            "bksp" -> Button.BackSpace
            else if g.startsWith("*") -> Button.Times(g.substring(startIndex = 1).toInt())
            else if g.startsWith("/") -> Button.Div(g.substring(startIndex = 1).toInt())
            else if g.contains("->").not() -> Button.Decimal(g.toInt())
            else -> Button.Convert(
                a = g.substringBefore("->").toInt(),
                b = g.substringAfter("->").toInt(),
            )
        }
    }.toList()
}

fun List<Button>.permutations(length: Int): Sequence<List<Button>> {
    if (length == 1) return asSequence().map { listOf(it) }
    return sequence {
        forEach { button ->
            for (next in permutations(length - 1)) {
                yield(
                    buildList {
                        add(button)
                        addAll(next)
                    }
                )
            }
        }
    }
}

fun main() {
    val buttons = readAsInput(day = 5).single()
    val keyboard = parseKeyboard(buttons)
    val possible = mutableSetOf<Int>()
    for (count in 1..3) {
        for (combo in keyboard.permutations(length = count)) {
            var input = 0
            for (button in combo) {
                val next = button.press(input)
                if (next == 0) break
                input = next
            }
            possible.add(input)
        }
    }
    possible.forEach { println(it) }
    println("RESULT: ${possible.sum()}")
}