package d05

import readAsInput

fun main() {
    val buttons = readAsInput(day = 5).single()
    val keyboard = parseKeyboard(buttons)
    val possible = mutableSetOf<Int>()
    var current = keyboard.map { listOf(it) }
    var count = 1
    do {
        val future = mutableListOf<List<Button>>()
        for (permutation in current) {
            val next = permutation.fold(0) { input, button ->
                button.press(input).takeUnless { it > 9999 } ?: input
            }
            if (possible.add(next)) {
                println(next)
                future.add(permutation)
            }
        }
        current = future.flatMap { f -> keyboard.map { k -> f + k } }
        count++
        println("Switched COUNT: $count")
    } while (future.isNotEmpty())
    println("RESULT: ${possible.sum()}")
}