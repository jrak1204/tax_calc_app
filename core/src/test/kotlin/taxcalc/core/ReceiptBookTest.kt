package taxcalc.core

import kotlin.test.Test
import kotlin.test.assertEquals

class ReceiptBookTest {
    private val rates = FakeRateTable()
    private val store = FakeReceiptStore()
    private val book = ReceiptBook(store, rates, FakeClock())

    @Test
    fun `a standard entry in Lehi is taxed at 7_45 percent`() {
        val r = book.start()
        book.setRateArea(r.id, "Lehi")
        book.add(r.id, 1000, TaxGroup.STANDARD)
        val t = book.totals(book.get(r.id)!!)
        assertEquals(1000, t.standardSubtotal)
        assertEquals(75, t.receiptTax) // 74.5 cents rounds half up
        assertEquals(1075, t.total)
    }

    private fun lehiReceipt(): Long = book.start().id.also { book.setRateArea(it, "Lehi") }
    private fun totals(id: Long) = book.totals(book.get(id)!!)

    @Test
    fun `a grocery entry is taxed at 3 percent`() {
        val id = lehiReceipt()
        book.add(id, 499, TaxGroup.GROCERY)
        assertEquals(15, totals(id).receiptTax) // 14.97 cents
        assertEquals(514, totals(id).total)
    }

    @Test
    fun `tax is rounded once for the whole receipt, not per entry`() {
        val id = lehiReceipt()
        book.add(id, 1000, TaxGroup.STANDARD)
        book.add(id, 1000, TaxGroup.STANDARD)
        assertEquals(149, totals(id).receiptTax) // per entry would give 75 + 75 = 150
    }

    @Test
    fun `each group's tax is shown rounded to the cent`() {
        val id = lehiReceipt()
        book.add(id, 1000, TaxGroup.STANDARD)
        book.add(id, 499, TaxGroup.GROCERY)
        val t = totals(id)
        assertEquals(75, t.standardTax)
        assertEquals(15, t.groceryTax)
        assertEquals(499, t.grocerySubtotal)
        assertEquals(89, t.receiptTax) // 74.5 + 14.97 = 89.47
    }

    @Test
    fun `a subtracted entry lowers its group's subtotal and tax`() {
        val id = lehiReceipt()
        book.add(id, 1000, TaxGroup.STANDARD)
        book.toggleSubtract()
        book.add(id, 200, TaxGroup.STANDARD)
        val t = totals(id)
        assertEquals(800, t.standardSubtotal)
        assertEquals(60, t.receiptTax) // 59.6 cents
        assertEquals(860, t.total)
    }

    @Test
    fun `subtract applies to one entry, then adding resumes`() {
        val id = lehiReceipt()
        book.toggleSubtract()
        assertEquals(true, book.subtractArmed)
        book.add(id, 200, TaxGroup.GROCERY)
        assertEquals(false, book.subtractArmed)
        book.add(id, 500, TaxGroup.GROCERY)
        assertEquals(300, totals(id).grocerySubtotal)
    }

    @Test
    fun `a second long-press cancels subtract before anything is added`() {
        val id = lehiReceipt()
        book.toggleSubtract()
        book.toggleSubtract()
        book.add(id, 500, TaxGroup.GROCERY)
        assertEquals(500, totals(id).grocerySubtotal)
    }

    @Test
    fun `a receipt that is all subtraction rounds its negative tax away from zero`() {
        val id = lehiReceipt()
        book.toggleSubtract()
        book.add(id, 1000, TaxGroup.STANDARD)
        assertEquals(-75, totals(id).receiptTax) // -74.5 cents
        assertEquals(-1075, totals(id).total)
    }

    @Test
    fun `the very first receipt starts in the rate table's first area`() {
        val r = book.start()
        assertEquals("Lehi", r.rateAreaName)
        assertEquals(745, r.standardRate)
    }

    @Test
    fun `a new receipt starts in the last rate area used`() {
        val first = book.start()
        book.setRateArea(first.id, "Unincorporated Utah County")
        val next = book.start()
        assertEquals("Unincorporated Utah County", next.rateAreaName)
        assertEquals(735, next.standardRate)
    }

    @Test
    fun `the last rate area used is remembered across app launches`() {
        book.setRateArea(book.start().id, "Unincorporated Utah County")
        val relaunched = ReceiptBook(store, rates, FakeClock(5_000))
        assertEquals("Unincorporated Utah County", relaunched.start().rateAreaName)
    }

    @Test
    fun `a saved receipt keeps its rates after the rate table changes`() {
        val id = lehiReceipt()
        book.add(id, 1000, TaxGroup.STANDARD)
        rates.areas = listOf(RateArea("Lehi", 800), RateArea("Unincorporated Utah County", 735))
        rates.groceryRate = 100
        val relaunched = ReceiptBook(store, rates, FakeClock(5_000))
        assertEquals(75, relaunched.totals(relaunched.get(id)!!).receiptTax)
    }

    @Test
    fun `re-picking the same rate area does not recalculate an old receipt`() {
        val id = lehiReceipt()
        book.add(id, 1000, TaxGroup.STANDARD)
        rates.areas = listOf(RateArea("Lehi", 800))
        book.setRateArea(id, "Lehi")
        assertEquals(75, totals(id).receiptTax)
    }

    @Test
    fun `changing to a different rate area uses that area's current rates`() {
        val id = lehiReceipt()
        book.add(id, 1000, TaxGroup.STANDARD)
        book.add(id, 1000, TaxGroup.GROCERY)
        rates.groceryRate = 200
        book.setRateArea(id, "Unincorporated Utah County")
        assertEquals(94, totals(id).receiptTax) // 73.5 + 20
    }

    @Test
    fun `rate areas can be searched by any part of their name, ignoring case`() {
        assertEquals(listOf("Lehi"), book.searchAreas("leh").map { it.name })
        assertEquals(listOf("Unincorporated Utah County"), book.searchAreas("UTAH").map { it.name })
        assertEquals(2, book.searchAreas("").size)
    }

    @Test
    fun `removing an entry takes it out of the totals`() {
        val id = lehiReceipt()
        book.add(id, 1000, TaxGroup.STANDARD)
        book.add(id, 499, TaxGroup.GROCERY)
        book.remove(id, book.get(id)!!.entries.first().id)
        assertEquals(0, totals(id).standardSubtotal)
        assertEquals(514, totals(id).total)
    }

    @Test
    fun `an entry can be given a label and relabelled`() {
        val id = lehiReceipt()
        book.add(id, 499, TaxGroup.GROCERY, label = "Milk")
        val entry = book.get(id)!!.entries.single()
        assertEquals("Milk", entry.label)
        book.relabel(id, entry.id, "  Oat milk ")
        assertEquals("Oat milk", book.get(id)!!.entries.single().label)
    }

    @Test
    fun `receipts are listed newest first`() {
        val a = book.start().also { book.add(it.id, 100, TaxGroup.GROCERY) }
        val b = book.start()
        assertEquals(listOf(b.id, a.id), book.receipts().map { it.id })
    }

    @Test
    fun `a deleted receipt is gone, including after relaunch`() {
        val a = book.start().also { book.add(it.id, 100, TaxGroup.GROCERY) }
        val b = book.start()
        book.delete(a.id)
        assertEquals(listOf(b.id), book.receipts().map { it.id })
        assertEquals(listOf(b.id), ReceiptBook(store, rates, FakeClock(5_000)).receipts().map { it.id })
    }

    @Test
    fun `the app reopens the most recently edited receipt`() {
        val a = book.start().also { book.add(it.id, 100, TaxGroup.GROCERY) }
        val b = book.start().also { book.add(it.id, 100, TaxGroup.GROCERY) }
        book.add(a.id, 100, TaxGroup.GROCERY)
        val relaunched = ReceiptBook(store, rates, FakeClock(5_000))
        assertEquals(a.id, relaunched.mostRecentlyEdited()?.id)
    }

    @Test
    fun `with no receipts there is nothing to reopen`() {
        assertEquals(null, book.mostRecentlyEdited())
    }

    @Test
    fun `a reopened receipt keeps its entries and can take more`() {
        val id = lehiReceipt()
        book.add(id, 1000, TaxGroup.STANDARD)
        val relaunched = ReceiptBook(store, rates, FakeClock(5_000))
        relaunched.add(id, 1000, TaxGroup.STANDARD)
        assertEquals(2, relaunched.get(id)!!.entries.map { it.id }.distinct().size)
        assertEquals(149, relaunched.totals(relaunched.get(id)!!).receiptTax)
    }

    @Test
    fun `starting a new receipt cancels a pending subtract`() {
        book.start()
        book.toggleSubtract()
        val next = book.start()
        book.add(next.id, 500, TaxGroup.GROCERY)
        assertEquals(500, totals(next.id).grocerySubtotal)
    }

    @Test
    fun `starting a new receipt drops other receipts that are still empty`() {
        val kept = book.start()
        book.add(kept.id, 100, TaxGroup.GROCERY)
        book.start()
        book.start()
        val current = book.start()
        assertEquals(listOf(current.id, kept.id), book.receipts().map { it.id })
    }

    @Test
    fun `fixing an old receipt's rate area does not change the default for new receipts`() {
        val old = book.start()
        book.setRateArea(old.id, "Unincorporated Utah County", rememberAsLast = false)
        assertEquals("Unincorporated Utah County", book.get(old.id)!!.rateAreaName)
        assertEquals("Lehi", book.start().rateAreaName)
    }
}
