package taxcalc.core

class FakeRateTable(
    override var areas: List<RateArea> = listOf(RateArea("Lehi", 745), RateArea("Unincorporated Utah County", 735)),
    override var groceryRate: Int = 300,
    override var effectiveDate: String = "2026-04-01",
) : RateTable

class FakeReceiptStore : ReceiptStore {
    val saved = linkedMapOf<Long, Receipt>()
    override var lastRateArea: String? = null
    override fun loadAll(): List<Receipt> = saved.values.toList()
    override fun save(receipt: Receipt) { saved[receipt.id] = receipt }
    override fun delete(id: Long) { saved.remove(id) }
}

class FakeClock(var now: Long = 1_000L) : () -> Long {
    override fun invoke(): Long = now++
}
