package d03

import readAsInput

fun main() {
    val forest = readAsInput(3)
        .toList()
        .map { line -> line.toCharArray() }
    var squares = 0
    for ((y, line) in forest.withIndex()) {
        for ((x, chX) in line.withIndex()) {
            if (chX == '.') continue
            for ((x2, chX2) in line.withIndex().drop(x + 1)) {
                if (chX2 == '.') continue
                val dist = x2 - x
                val y2 = y + dist
                val y2Line = forest.getOrNull(y2) ?: continue
                val points2 = y2Line.withIndex()
                    .filter { (xp, chP) -> chP != '.' && (xp == x2 || xp == x) }
                if (points2.size == 2) {
                    squares++
                }
            }
        }
    }
    println(squares)
}