package taxcalc.app

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import taxcalc.core.ReceiptBook

/** One per process, so rotating the phone or switching dark mode keeps the typed amount and screen. */
private var appState: AppState? = null

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = appState ?: run {
            val prefs = applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)
            val saved = prefs.getString("appearance", null)
            val rates = AssetRateTable(applicationContext)
            val book = ReceiptBook(RoomReceiptStore(applicationContext), rates) { System.currentTimeMillis() }
            AppState(
                book, rates,
                initialAppearance = Appearance.entries.firstOrNull { it.name == saved } ?: Appearance.SYSTEM,
                saveAppearance = { prefs.edit().putString("appearance", it.name).apply() },
            )
        }.also { appState = it }
        if (savedInstanceState == null) state.relaunch()
        setContent {
            val dark = when (state.appearance) {
                Appearance.SYSTEM -> isSystemInDarkTheme()
                Appearance.LIGHT -> false
                Appearance.DARK -> true
            }
            // Status and navigation bar icons follow the app's own light/dark choice.
            LaunchedEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                App(state)
            }
        }
    }
}
