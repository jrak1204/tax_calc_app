package taxcalc.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import taxcalc.core.RateTable
import taxcalc.core.ReceiptBook
import taxcalc.core.TaxGroup

enum class Screen { ENTRY, RECEIPTS, DETAIL }

enum class Appearance(val label: String) { SYSTEM("Match phone"), LIGHT("Light"), DARK("Dark") }

/** UI state around the [ReceiptBook]. [version] bumps after every change so Compose redraws. */
class AppState(
    val book: ReceiptBook,
    val rates: RateTable,
    initialAppearance: Appearance = Appearance.SYSTEM,
    private val saveAppearance: (Appearance) -> Unit = {},
) {
    var version by mutableIntStateOf(0)
        private set
    var screen by mutableStateOf(Screen.ENTRY)
    var currentId by mutableStateOf(latestId())
    var detailId by mutableStateOf<Long?>(null)
    var appearance by mutableStateOf(initialAppearance)
        private set
    var typed by mutableStateOf("")
    var group by mutableStateOf(TaxGroup.STANDARD)

    fun change(block: ReceiptBook.() -> Unit) {
        book.block()
        version++
    }

    /** The receipt to show when nothing else is open: the last one edited, or a fresh one. */
    fun latestId(): Long = (book.mostRecentlyEdited() ?: book.start()).id

    /** Opens a saved receipt on the entry screen. */
    fun reopen(id: Long) {
        currentId = id
        typed = ""
        screen = Screen.ENTRY
    }

    /** A fresh launch (not a rotation) starts on the entry screen with the last receipt edited. */
    fun relaunch() {
        currentId = latestId()
        typed = ""
        screen = Screen.ENTRY
    }

    fun chooseAppearance(a: Appearance) {
        appearance = a
        saveAppearance(a)
    }

    fun newReceipt() {
        change { currentId = start().id }
        typed = ""
        screen = Screen.ENTRY
    }

    fun key(k: Char) {
        typed = when (k) {
            '<' -> typed.dropLast(1)
            '.' -> if ('.' in typed) typed else if (typed.isEmpty()) "0." else "$typed."
            else -> {
                val decimals = typed.substringAfter('.', "")
                if (('.' in typed && decimals.length >= 2) || typed.length >= 8) typed
                else if (typed == "0") "$k" else typed + k
            }
        }
    }

    fun addTyped(subtract: Boolean = false) {
        val cents = typedCents() ?: return
        change { add(currentId, cents, group, subtract = subtract) }
        typed = ""
    }

    fun typedCents(): Long? {
        if (typed.isEmpty() || typed == "0.") return null
        val whole = typed.substringBefore('.').ifEmpty { "0" }.toLong()
        val frac = typed.substringAfter('.', "").padEnd(2, '0').take(2).toLong()
        val cents = whole * 100 + frac
        return if (cents > 0) cents else null
    }
}
