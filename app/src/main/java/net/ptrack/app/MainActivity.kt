package net.ptrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import net.ptrack.app.navigation.PtrackApp
import net.ptrack.app.core.ui.theme.PtrackTheme

/**
 * The only activity of the app (FR-21): edge-to-edge so the 40dp attribution bar sits above the
 * system bars and the 80dp nav bar includes the top safe area (design §1.4), then the composed
 * frame.
 *
 * State that must survive the process — the selected tab, the back stack, scroll position, the
 * query — is `rememberSaveable` inside the frame, so nothing here persists anything itself
 * (§2.2, §11 C1).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PtrackTheme {
                PtrackApp()
            }
        }
    }
}
