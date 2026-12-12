package io.baseui.catalog.android

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.baseui.catalog.Catalog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // No scrim behind the three buttons: it follows the theme of the phone, not the one chosen in the catalog.
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        // Extras: page opens a page directly, rtl mirrors the app, fontScale enlarges text.
        setContent {
            Catalog(intent.getStringExtra("page"), intent.getBooleanExtra("rtl", false), intent.getFloatExtra("fontScale", 1f))
        }
    }
}
