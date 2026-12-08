package d08

import readAsInput

fun main() {
    val (seed, passwordStart, passwordLength) = readAsInput(day = 8).toList()
        .let { (s, ps, pl) ->
            Triple(
                first = s.substringAfter("Seed: "),
                second = ps.substringAfter("Password start: ").toInt(),
                third = pl.substringAfter("Password length: ").toInt()
            )
        }

    val crypto = buildString {
        append(seed)
        var step = 0
        val desiredLength = passwordLength + passwordStart
        while (length < desiredLength) {
            println("STEP ${step + 1}")
            println(this)
            append(
                substring(startIndex = step, endIndex = step + step + 1).reversed()
            )
            println(this)
            step++
        }
    }
    val pass = crypto.substring(
        startIndex = passwordStart - 1,
        endIndex = passwordStart + passwordLength - 1
    )
    println("Pass: $pass")
}