package d02

import readAsInput

const val ROUTE = "roygbvroygbv"

fun main() {
    val program = readAsInput(2).single()
    var point = 'r'
    var trip = 0
    for (next in program) {
        val position = ROUTE.indexOf(point)
        val dist = ROUTE.indexOf(next, startIndex = position + 1) - position
        trip += dist
        point = next
    }
    println(trip)
}