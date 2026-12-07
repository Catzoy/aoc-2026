package d07

import readAsInput

sealed interface Expression {
    fun resolve(p: String, map: MutableMap<String, Expression>): Constant

    fun MutableMap<String, Expression>.asResolved(point: String): Constant {
        val r = get(point) ?: error("No known point $point")
        if (r is Constant) return r
        val res = r.resolve(point, this)
        put(point, res)
        return res
    }

    data class Constant(val x: Int, val y: Int) : Expression {
        override fun resolve(p: String, map: MutableMap<String, Expression>): Constant {
            return map.asResolved(p)
        }
    }

    data class Offset(val byX: Int, val byY: Int, val ref: String) : Expression {
        override fun resolve(p: String, map: MutableMap<String, Expression>): Constant {
            val r = map.asResolved(ref)
            val pr = Constant(
                x = r.x + byX,
                y = r.y + byY,
            )
            map[p] = pr
            return pr
        }
    }

    data class Halfway(val a: String, val b: String) : Expression {
        override fun resolve(p: String, map: MutableMap<String, Expression>): Constant {
            val ar = map.asResolved(a)
            val br = map.asResolved(b)
            return Constant(
                x = (ar.x + br.x) / 2,
                y = (ar.y + br.y) / 2,
            )
        }
    }
}

fun main() {
    val points = Regex("(\\w+) is (.+)")
    val at = Regex("at (\\d+),(\\d+)")
    val from = Regex("(.+),(.+) from (\\w+)")
    val between = Regex("between (\\w+) and (\\w+)")
    val map = readAsInput(day = 7)
        .fold(mutableMapOf<String, String>()) { acc, line ->
            val (_, point, description) = points.find(line)!!.groupValues
            acc.apply { put(point, description) }
        }.mapValues { (_, value) ->
            at.find(value)?.let { result ->
                val (_, x, y) = result.groupValues
                Expression.Constant(x = x.toInt(), y = y.toInt())
            } ?: from.find(value)?.let { result ->
                val (_, byX, byY, ref) = result.groupValues
                Expression.Offset(byX = byX.toInt(), byY = byY.toInt(), ref = ref)
            } ?: between.find(value)?.let { result ->
                val (_, a, b) = result.groupValues
                Expression.Halfway(a = a, b = b)
            } ?: error("unknown expression: $value")
        }.toMutableMap()

    val shovel = map["SHOVEL"]!!.resolve("SHOVEL", map)
    println("SHOVEL AT $shovel")
}