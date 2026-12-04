package d04

import readAsInput

fun main() {
    val barcodes = readAsInput(day = 4)
    var len = 1
    var sum = 0
    for (barcode in barcodes) {
        val instructions = mutableListOf<Char>()
        var didFindSequence = false
        outer@ do {
            instructions.clear()
            repeat(len) { instructions.add('?') }
            for (part in barcode.chunked(size = len)) {
                for ((i, char) in part.withIndex()) {
                    when {
                        char == '?' -> {
                            continue
                        }

                        instructions[i] == char -> {
                            continue
                        }

                        instructions[i] == '?' -> {
                            instructions[i] = char
                        }

                        else -> {
                            len++
                            continue@outer
                        }
                    }
                }
            }
            didFindSequence = true
        } while (!didFindSequence)
        len = 1
        sum += instructions.size
    }
    println(sum)
}