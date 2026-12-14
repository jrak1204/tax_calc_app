package taxcalc.app

import android.content.Context
import taxcalc.core.RateArea
import taxcalc.core.RateTable

/** Reads app/src/main/assets/rates.csv, written by tools/convert_rates.py. */
class AssetRateTable(context: Context) : RateTable {
    override val areas: List<RateArea>
    override val effectiveDate: String
    override val groceryRate: Int = 300 // 3% statewide (Utah Code 59-12-103)

    init {
        val lines = context.assets.open("rates.csv").bufferedReader().readLines().filter { it.isNotBlank() }
        effectiveDate = parseCsvLine(lines.first())[1]
        areas = lines.drop(1).map { line ->
            val (name, county, _, rate) = parseCsvLine(line)
            RateArea(name, rate.toInt(), county)
        }
    }
}

internal fun parseCsvLine(line: String): List<String> {
    val out = mutableListOf<String>()
    val cur = StringBuilder()
    var quoted = false
    var i = 0
    while (i < line.length) {
        val c = line[i]
        when {
            quoted && c == '"' && i + 1 < line.length && line[i + 1] == '"' -> { cur.append('"'); i++ }
            c == '"' -> quoted = !quoted
            c == ',' && !quoted -> { out += cur.toString(); cur.clear() }
            else -> cur.append(c)
        }
        i++
    }
    out += cur.toString()
    return out
}
