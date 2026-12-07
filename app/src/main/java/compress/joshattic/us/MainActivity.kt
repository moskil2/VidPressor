package compress.joshattic.us

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import compress.joshattic.us.ui.CompressorApp
import compress.joshattic.us.ui.theme.CompressorTheme
import compress.joshattic.us.viewmodel.CompressorViewModel

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<CompressorViewModel>()

    /** Android 12 and older: show the language picked with the flag button. */
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(compress.joshattic.us.utils.AppLanguage.wrap(newBase))
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent == null || intent.type?.startsWith("video/") != true) {
            return
        }

        val uris: List<Uri> = when (intent.action) {
            Intent.ACTION_SEND -> listOfNotNull(
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
            )
            Intent.ACTION_SEND_MULTIPLE -> (
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                }
            ).orEmpty()
            else -> emptyList()
        }

        if (uris.isNotEmpty()) {
            viewModel.addToQueue(this, uris)
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val isTablet = resources.getBoolean(R.bool.is_tablet)
        if (!isTablet) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        
        // Dark or light look as chosen in Settings, applied before the first frame.
        val startDark = getSharedPreferences("compressor_prefs", MODE_PRIVATE)
            .getBoolean(CompressorViewModel.PREF_DARK_MODE, true)
        applyLook(startDark)

        // Handle the initial share intent. Later shares arrive through onNewIntent.
        handleShareIntent(intent)

        setContent {
            val dark = viewModel.uiState.collectAsState().value.darkMode
            LaunchedEffect(dark) { applyLook(dark) }
            CompressorTheme(dark = dark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CompressorApp(viewModel)
                }
            }
        }
    }

    /**
     * Status and navigation bar icons (light icons on dark, dark icons on light), window background,
     * and on Android 13+ the start screen of the next launch, so no other colour flashes at start.
     */
    private fun applyLook(dark: Boolean) {
        val transparent = android.graphics.Color.TRANSPARENT
        val style = if (dark) {
            androidx.activity.SystemBarStyle.dark(transparent)
        } else {
            androidx.activity.SystemBarStyle.light(transparent, transparent)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        window.setBackgroundDrawableResource(if (dark) R.color.vp_background else R.color.vp_background_light)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            splashScreen.setSplashScreenTheme(if (dark) R.style.Theme_Compressor else R.style.Theme_Compressor_Light)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }
}
