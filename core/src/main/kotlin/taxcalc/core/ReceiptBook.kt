package taxcalc.core

enum class TaxGroup { STANDARD, GROCERY }

/** A row of Utah's combined rate chart. [standardRate] is in hundredths of a percent (7.45% = 745). */
data class RateArea(val name: String, val standardRate: Int, val county: String = "")

interface RateTable {
    val areas: List<RateArea>
    /** Hundredths of a percent (3% = 300). */
    val groceryRate: Int
    val effectiveDate: String
}

data class Entry(val id: Long, val cents: Long, val group: TaxGroup, val label: String, val subtract: Boolean) {
    val signedCents: Long get() = if (subtract) -cents else cents
}

/** Rates are frozen on the receipt when its rate area is set. */
data class Receipt(
    val id: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val rateAreaName: String,
    val standardRate: Int,
    val groceryRate: Int,
    val entries: List<Entry>,
)

/** All amounts in cents. Group taxes are rounded for display; [receiptTax] is rounded once and is authoritative. */
data class Totals(
    val standardSubtotal: Long,
    val standardTax: Long,
    val grocerySubtotal: Long,
    val groceryTax: Long,
    val receiptTax: Long,
    val total: Long,
)

interface ReceiptStore {
    fun loadAll(): List<Receipt>
    fun save(receipt: Receipt)
    fun delete(id: Long)
    var lastRateArea: String?
}

class ReceiptBook(private val store: ReceiptStore, private val rates: RateTable, private val clock: () -> Long) {
    private val receipts = store.loadAll().associateBy { it.id }.toMutableMap()

    /** Starts a new receipt. A pending subtract is cancelled, and other receipts left empty are dropped. */
    fun start(): Receipt {
        subtractArmed = false
        receipts.values.filter { it.entries.isEmpty() }.forEach { delete(it.id) }
        val now = clock()
        val area = rates.areas.firstOrNull { it.name == store.lastRateArea } ?: rates.areas.first()
        val r = Receipt((receipts.keys.maxOrNull() ?: 0) + 1, now, now, area.name, area.standardRate, rates.groceryRate, emptyList())
        return put(r)
    }

    var subtractArmed: Boolean = false
        private set

    /** Long-press on +: arms (or cancels) subtract for the next entry only. */
    fun toggleSubtract() {
        subtractArmed = !subtractArmed
    }

    fun get(id: Long): Receipt? = receipts[id]

    fun setRateArea(id: Long, name: String, rememberAsLast: Boolean = true) {
        val r = receipts.getValue(id)
        if (rememberAsLast) store.lastRateArea = name
        if (r.rateAreaName == name) return
        val area = rates.areas.first { it.name == name }
        put(r.copy(rateAreaName = area.name, standardRate = area.standardRate, groceryRate = rates.groceryRate))
    }

    fun add(id: Long, cents: Long, group: TaxGroup, label: String = "") {
        val r = receipts.getValue(id)
        val entry = Entry((r.entries.maxOfOrNull { it.id } ?: 0) + 1, cents, group, label.trim(), subtractArmed)
        subtractArmed = false
        put(r.copy(entries = r.entries + entry))
    }

    fun totals(receipt: Receipt): Totals {
        val std = receipt.entries.filter { it.group == TaxGroup.STANDARD }.sumOf { it.signedCents }
        val gro = receipt.entries.filter { it.group == TaxGroup.GROCERY }.sumOf { it.signedCents }
        val tax = roundHalfUp(std * receipt.standardRate + gro * receipt.groceryRate)
        return Totals(
            std, roundHalfUp(std * receipt.standardRate),
            gro, roundHalfUp(gro * receipt.groceryRate),
            tax, std + gro + tax,
        )
    }

    fun remove(id: Long, entryId: Long) {
        val r = receipts.getValue(id)
        put(r.copy(entries = r.entries.filterNot { it.id == entryId }))
    }

    fun relabel(id: Long, entryId: Long, label: String) {
        val r = receipts.getValue(id)
        put(r.copy(entries = r.entries.map { if (it.id == entryId) it.copy(label = label.trim()) else it }))
    }

    /** Newest first. */
    fun receipts(): List<Receipt> = receipts.values.sortedByDescending { it.createdAt }

    fun delete(id: Long) {
        receipts.remove(id)
        store.delete(id)
    }

    fun mostRecentlyEdited(): Receipt? = receipts.values.maxByOrNull { it.updatedAt }

    fun searchAreas(query: String): List<RateArea> =
        rates.areas.filter { it.name.contains(query.trim(), ignoreCase = true) }

    private fun put(changed: Receipt): Receipt {
        val r = changed.copy(updatedAt = clock())
        receipts[r.id] = r
        store.save(r)
        return r
    }
}

/** Rounds a value in cent x hundredths-of-a-percent units to whole cents, halves away from zero. */
internal fun roundHalfUp(scaled: Long): Long =
    if (scaled >= 0) (scaled + 5000) / 10000 else -((-scaled + 5000) / 10000)
