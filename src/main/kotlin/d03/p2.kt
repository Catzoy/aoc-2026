package d03

import readAsInput
import kotlin.math.absoluteValue

fun main() {
    val forest = readAsInput(3)
        .toList()
        .map { line -> line.toCharArray() }
    val squares = mutableSetOf<Set<Pair<Int, Int>>>()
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
                    squares.add(setOf(y to x, y to x2, y2 to x, y2 to x2))
                }
            }

            for ((y2, line2) in forest.withIndex().drop(y + 1)) {
                for ((x2, chX2) in line2.withIndex()) {
                    if (chX2 == '.') continue
                    val distY = y2 - y
                    val distX = x2 - x
                    val y3 = y2 + distX.absoluteValue
                    val y4 = y + distX.absoluteValue

                    val (x3, x4) =
                        if (distX > 0) {
                            (x2 - distY) to (x - distY)
                        } else {
                            (x2 + distY) to (x + distY)
                        }
                    val lineY3 = forest.getOrNull(y3) ?: continue
                    if (lineY3.getOrNull(x3) != '#') continue
                    val lineY4 = forest.getOrNull(y4) ?: continue
                    if (lineY4.getOrNull(x4) != '#') continue
                    squares.add(setOf(y to x, y2 to x2, y3 to x3, y4 to x4))

                }
            }
        }
    }
    println(squares.size)
}