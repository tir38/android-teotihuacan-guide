package io.jasonatwood.android.audioguide

import android.content.pm.PackageManager
import io.jasonatwood.android.audioguide.BuildConfig
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import io.jasonatwood.android.audioguide.data.DatabaseHelper
import io.jasonatwood.android.audioguide.ui.MapScreen
import io.jasonatwood.android.audioguide.ui.theme.MyApplicationTheme

/**
 * Single activity for the Teotihuacan Audio Guide app.
 *
 * Responsibilities:
 * - Initialise the SQLDelight database (which self-seeds on first launch).
 * - Wrap the UI in the Material 3 theme.
 * - Hand off rendering entirely to [MapScreen].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkMapsApiKey()
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Create the database once per composition (survives recomposition).
                val database = remember { DatabaseHelper.create(applicationContext) }
                MapScreen(database = database)
            }
        }
    }

    /**
     * Verifies at runtime (debug builds only) that the Maps API key was injected into the
     * manifest correctly. Throws [IllegalStateException] with a clear message if not, so the
     * problem surfaces immediately rather than as a silent blank map.
     */
    private fun checkMapsApiKey() {
        if (!BuildConfig.DEBUG) return
        val key = packageManager
            .getApplicationInfo(packageName, PackageManager.GET_META_DATA)
            .metaData
            ?.getString("com.google.android.geo.API_KEY")
        check(!key.isNullOrBlank()) {
            "Maps API key is missing from the manifest. Check that MAPS_API_KEY is set in local.properties."
        }
    }
}
