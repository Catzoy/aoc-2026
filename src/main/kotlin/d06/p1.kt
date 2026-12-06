package d06

import readAsInput

fun parseConnections(line: String): Sequence<Pair<Int, Int>> {
    val regex = Regex("(\\d+)-(.+)")
    return regex.findAll(line).flatMap { result ->
        val (_, first, other) = result.groupValues
        other.split(",").map { second ->
            first.toInt() to second.toInt()
        }
    }
}

fun main() {
    val connections = readAsInput(day = 6)
        .flatMap { parseConnections(it) }
        .fold(mutableMapOf<Int, MutableSet<Int>>()) { acc, pair ->
            acc.apply {
                getOrPut(pair.first) { mutableSetOf() }
                    .add(pair.second)
                getOrPut(pair.second) { mutableSetOf() }
                    .add(pair.first)
            }
        }

    while (connections.size > 1) {
        println("----------------------")
        connections.entries.forEach { println(it) }

        val smallestSize = connections.values.fold(connections.values.first().size) { acc, elems ->
            acc.takeIf { it < elems.size } ?: elems.size
        }
        val smallest = connections.entries.filter { it.value.size == smallestSize }

        for ((key, value) in smallest) {
            connections.remove(key)
            for (value in value) {
                connections[value]?.remove(key)
            }
        }
    }
    println("----------------------")

    println(connections.entries.single())
}