import java.text.DecimalFormat

fun readAsInput(day: Int): Sequence<String> {
    val formatter = DecimalFormat("00")
    val filename = "${formatter.format(day)}.txt"
    val stream = ClassLoader.getSystemResourceAsStream(filename) ?: error("No such file $filename")
    return stream.bufferedReader().lineSequence()
}