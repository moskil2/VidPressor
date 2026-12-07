package compress.joshattic.us

import android.app.Application
import compress.joshattic.us.utils.AppLanguage

/** Applies the in-app language choice to app-wide texts on Android 12 and older (Android 13+ does this itself). */
class VidPressorApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLanguage.applyToApp(this)
    }
}
