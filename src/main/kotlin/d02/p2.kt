package d02

import readAsInput


fun keystrokesOf(program: String): MutableMap<Char, Int> {
    return program.fold(mutableMapOf<Char, Int>()) { acc, ch ->
        val count = acc.getOrPut(ch, { 0 })
        acc[ch] = count + 1
        acc
    }
}

fun reprogramBy(keystrokes: MutableMap<Char, Int>): String {
    return buildString {
        var point = 'r'
        while (keystrokes.isNotEmpty()) {
            val count = keystrokes.remove(point) ?: error("Point doesn't exist")
            append(point.toString().repeat(count))

            val position = ROUTE.indexOf(point)
            val next = keystrokes.keys.sortedByDescending {
                ROUTE.indexOf(it, startIndex = position + 1) - position
            }
            point = next.firstOrNull() ?: break
        }
    }
}

fun main() {
    val program = readAsInput(2).single()
    val keystrokes = keystrokesOf(program)
    val alteredProgram = reprogramBy(keystrokes)
    val trip = count(alteredProgram)
    println(trip)
}