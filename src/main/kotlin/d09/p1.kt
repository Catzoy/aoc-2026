package d09

import readAsInput
import java.io.File

typealias Grid = List<CharArray>

val leftStrict = setOf('F', 'L', '-')
val leftMove = setOf('F', 'L', '-', '.')
fun canMoveLeft(left: Char, strict: Boolean = false) = left in (if (strict) leftStrict else leftMove)

val rightStrict = setOf('7', 'J', '-')
val rightMove = setOf('7', 'J', '-', '.')
fun canMoveRight(right: Char, strict: Boolean = false) = right in (if (strict) rightStrict else rightMove)

val topStrict = setOf('7', 'F', '|')
val topMove = setOf('7', 'F', '|', '.')
fun canMoveTop(top: Char, strict: Boolean = false) = top in (if (strict) topStrict else topMove)

val bottomStrict = setOf('L', 'J', '|')
val bottomMove = setOf('L', 'J', '|', '.')
fun canMoveBottom(bottom: Char, strict: Boolean = false) = bottom in (if (strict) bottomStrict else bottomMove)

fun main() {
    val grid = readAsInput(day = 9)
        .map { it.toCharArray() }
        .toList()
    val pointsOfInterest = grid.flatMapIndexedTo(mutableListOf()) { y, chars ->
        chars.flatMapIndexed { x, ch ->
            val left = chars.getOrNull(x - 1) ?: '#'
            val right = chars.getOrNull(x + 1) ?: '#'
            val top = grid.getOrNull(y - 1)?.getOrNull(x) ?: '#'
            val bottom = grid.getOrNull(y + 1)?.getOrNull(x) ?: '#'
            if (listOf(left, right, top, bottom).count { it == '.' } > 2) {
                emptyList()
            } else when (ch) {
                '.' -> listOf(
                    y to x
                )

                else -> listOf(
                    y to x - 1,
                    y to x + 1,
                    y - 1 to x,
                    y + 1 to x,
                )
            }.filter { (yy, xx) ->
                grid.getOrNull(yy)?.getOrNull(xx) == '.'
            }
        }
    }
    while (pointsOfInterest.isNotEmpty()) {
        val (y, x) = pointsOfInterest.removeFirst()
        val row = grid[y]
        val cur = row[x]
        if (cur != '.') continue

        val left = row.getOrNull(x - 1) ?: '#'
        val right = row.getOrNull(x + 1) ?: '#'
        val top = grid.getOrNull(y - 1)?.getOrNull(x) ?: '#'
        val bottom = grid.getOrNull(y + 1)?.getOrNull(x) ?: '#'
        if (listOf(left, right, top, bottom).count { it == '.' } > 2) {
            continue
        }

        val next = when {
            !canMoveLeft(left) &&
                    !canMoveTop(top) -> 'F'

            !canMoveLeft(left) &&
                    !canMoveBottom(bottom) -> 'L'

            !canMoveRight(right) &&
                    !canMoveTop(top) -> '7'

            !canMoveRight(right) &&
                    !canMoveBottom(bottom) -> 'J'

            canMoveRight(right, strict = true) &&
                    canMoveLeft(left, strict = true) -> '-'

            canMoveTop(top, strict = true) &&
                    canMoveBottom(bottom, strict = true) -> '|'

            canMoveRight(right, strict = true) &&
                    (canMoveBottom(bottom, strict = true) ||
                            (!canMoveLeft(left) && !canMoveTop(top))) -> 'F'

            canMoveLeft(left, strict = true) &&
                    (canMoveBottom(bottom, strict = true) ||
                            (!canMoveTop(top) && !canMoveTop(right))) -> '7'

            canMoveLeft(left, strict = true) &&
                    (canMoveTop(top, strict = true) ||
                            (!canMoveBottom(bottom) && !canMoveRight(right))) -> 'J'

            canMoveRight(right, strict = true) &&
                    (canMoveTop(top, strict = true) ||
                            (!canMoveLeft(left) && !canMoveBottom(bottom))) -> 'L'

            (canMoveTop(top, strict = true) || canMoveBottom(bottom, strict = true))
                    && !canMoveRight(right)
                    && !canMoveLeft(left) -> '|'

            !canMoveRight(right) &&
                    !canMoveLeft(left) &&
                    (canMoveTop(top) && canMoveBottom(bottom)) -> '|'

            (canMoveLeft(left, strict = true) || canMoveRight(right, strict = true))
                    && !canMoveTop(top)
                    && !canMoveBottom(bottom) -> '-'

            !canMoveTop(top) &&
                    !canMoveBottom(bottom) &&
                    (canMoveLeft(left) && canMoveRight(right)) -> '-'


            else -> cur
        }
        grid[y][x] = next

        val further = when (next) {
            cur -> emptyList()

            else -> listOf(
                y to x - 1,
                y to x + 1,
                y - 1 to x,
                y + 1 to x,
            )
        }.filter { (yy, xx) ->
            grid.getOrNull(yy)?.getOrNull(xx) == '.'
        }
        pointsOfInterest.addAll(further)
    }

    File("output-9.txt").bufferedWriter().use { writer ->
        grid.forEach { arr ->
            writer.appendLine(arr.joinToString(""))
        }
    }

    val micros = mapOf(
        '|' to 2L,
        '-' to 3L,
        'F' to 5L,
        '7' to 7L,
        'L' to 11L,
        'J' to 13L,
    )
    val res = grid.withIndex().sumOf { (y, chars) ->
        chars.withIndex().sumOf { (x, ch) ->
            val micro = micros[ch] ?: 0L
            micro * (1 + y + x * 1000L)
        }
    }
    println(res)
}