package taxcalc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import taxcalc.core.ReceiptBook

/** One per process, so rotating the phone or switching dark mode keeps the typed amount and screen. */
private var appState: AppState? = null

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = appState ?: run {
            val rates = AssetRateTable(applicationContext)
            val book = ReceiptBook(RoomReceiptStore(applicationContext), rates) { System.currentTimeMillis() }
            AppState(book, rates)
        }.also { appState = it }
        if (savedInstanceState == null) state.relaunch()
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                App(state)
            }
        }
    }
}
