package d10

import readAsInput
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class Point(
    val x: Int,
    val y: Int,
    val cost: Int,
    val parent: Point?
) {
    val coords = y to x
}

fun distance(a: Point, b: Point) = sqrt(
    (a.x - b.x).toDouble().pow(2) +
            (a.y - b.y).toDouble().pow(2)
).roundToInt()

fun List<String>.neighbours(p: Point): Sequence<Point> {
    return sequenceOf(
        p.y to p.x - 1,
        p.y to p.x + 1,
        p.y - 1 to p.x,
        p.y + 1 to p.x,
    ).filter { (y, x) ->
        getOrNull(y)?.getOrNull(x) != '#'
    }.map { (y, x) ->
        Point(y = y, x = x, cost = p.cost + 1, parent = p)
    }
}

// A-star path finding
fun solveRegion(region: List<String>): String {
    val start = Point(y = 1, x = region[1].indexOf('@'), cost = 0, parent = null)
//    val end = (region.lastIndex - 1) to region[region.lastIndex - 1].indexOf('S')
    val open = mutableListOf(start)
    val closed = mutableListOf<Point>()
    var path = emptyList<Pair<Int, Int>>()
    while (open.isNotEmpty()) {
        val current = open.minBy { p -> p.cost + distance(start, p) }
        if (region[current.y][current.x] == 'S') {
            path = generateSequence(current) { it.parent }
                .map { (it.y to it.x) }
                .toList()
                .reversed()
            break
        }

        open.remove(current)
        closed.add(current)

        for (neighbour in region.neighbours(current)) {
            if (closed.any { it.coords == neighbour.coords }) {
                continue
            }

            val existing = open.find { it.coords == neighbour.coords }
            if (existing == null || neighbour.cost < existing.cost) {
                open.remove(existing)
                open.add(neighbour)
            }
        }
    }
    require(path.isNotEmpty()) {
        "Could not determine optimal path!"
    }
    return "1".repeat(path.size - 1)
}

fun solveGrid(grid: List<String>): Long {
    val regionPart = "(#@.+?)@".toRegex()
    val numberOfRegions = grid[1].count { it == '@' }
    val (_, sample) = regionPart.find(grid[1])!!.groupValues
    val regionLength = sample.length
    val regions = List(numberOfRegions) { reg ->
        List(grid.size) { y ->
            val rs = reg * regionLength - reg
            val re = rs + regionLength
            grid[y].substring(rs until re)
        }
    }

    return regions.sumOf { region ->
        solveRegion(region).length.toLong()
    }
}

fun main() {
    val result = readAsInput(day = 10)
        .fold(mutableListOf(mutableListOf<String>())) { acc, line ->
            acc.apply {
                if (line.isBlank()) {
                    add(mutableListOf())
                } else {
                    last().add(line)
                }
            }
        }.map { grid ->
            solveGrid(grid)
        }.fold(1L) { acc, solution ->
            acc * solution
        }
    println(result)
}