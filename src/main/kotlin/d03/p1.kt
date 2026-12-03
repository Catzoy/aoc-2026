package d03

import readAsInput

fun main() {
    val forest = readAsInput(3)
        .toList()
        .map { line -> line.toCharArray() }
    val points =
        forest.map { chars ->
            chars.flatMapIndexed { index, ch ->
                if (ch == '#') listOf(index) else emptyList()
            }
        }
    var squares = 0
    for ((y, line) in points.withIndex()) {
        for ((i, x) in line.withIndex()) {
            val next = line.drop(i + 1)
            for (x2 in next) {
                val dist = x2 - x
                val y2 = y + dist
                val y2Line = points.getOrNull(y2) ?: continue
                val points2 = y2Line.filter { it == x2 || it == x }
                if (points2.size == 2) {
                    squares++
                }
            }
        }
    }
    println(squares)
}