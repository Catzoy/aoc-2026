package d04

import readAsInput

fun main() {
    val barcode = readAsInput(day = 4).joinToString(separator = "")
    var len = 1
    var sum = 0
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
    sum += instructions.size
    println(sum)
}