package d11

import readAsInput

fun main() {
    val addition = "acc = acc \\+ (-?\\d+)(?: if acc ([<>]) (-?\\d+))?".toRegex()
    val subtraction = "acc = (-?\\d+) - acc(?: if acc ([<>]) (-?\\d+))?".toRegex()
    val operations = readAsInput(day = 11)
        .map { line ->
            addition.find(line)?.toExpression { Expression.Addition(it) }
                ?: subtraction.find(line)?.toExpression { Expression.Subtraction(it) }
                ?: error("Unknown expression for $line")
        }.toList()
    val backwards = operations.asReversed()
    val target = 2026L
    var opIndex = 0
    val currentBranches = LinkedHashSet<LongRange>().apply {
        add(target..target)
    }
    val nextBranches = mutableListOf<LongRange>()
    while (opIndex in backwards.indices) {
        while (currentBranches.isNotEmpty()) {
            val cur = currentBranches.removeFirst()
            val operation = backwards[opIndex]
            val next = operation.reverse(cur)
            nextBranches.addAll(next)
        }
        nextBranches.sortBy { it.first }

        var nbi = 0
        while (nbi in nextBranches.indices) {
            val c = nextBranches[nbi]
            val n = nextBranches.getOrNull(nbi + 1) ?: break
            if (n.first - 1 in c) {
                nextBranches.removeAt(nbi + 1)
                nextBranches[nbi] = c.first..n.last
            }
            nbi++
        }
        currentBranches.addAll(nextBranches)
        nextBranches.clear()
        opIndex++
    }
    println(currentBranches.sumOf { it.last - it.first + 1 })
}