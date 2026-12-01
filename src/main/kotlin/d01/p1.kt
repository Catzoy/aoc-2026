package d01

import readAsInput

fun main() {
    val result = readAsInput(1)
        .map { it.toInt() }
        .fold(mutableMapOf<Int, Int>()) { acc, id ->
            acc[id] = acc.getOrPut(id, defaultValue = { 0 }) + 1
            acc
        }
        .entries
        .sortedByDescending { (_, value) -> value }
        .take(3)
        .fold(1) { acc, entry ->
            acc * entry.key
        }
    println(result)
}