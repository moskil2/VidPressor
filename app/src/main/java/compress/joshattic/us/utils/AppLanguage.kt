package compress.joshattic.us.utils

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/**
 * In-app language choice (flag button next to the gear).
 *
 * Until the user picks a language the app follows the phone's language.
 * Android 13+: the choice is stored by the system (per-app language, also visible in system settings).
 * Android 12 and older: the choice is stored in the app's preferences and applied to every screen,
 * the compression service and the app's own texts.
 */
object AppLanguage {
    /** [country]: ISO code of the country whose flag stands for the language on the flag button. */
    data class Language(val tag: String, val name: String, val country: String) {
        /** The country's flag as an emoji (two regional indicator letters), drawn by the system emoji font. */
        val flag: String get() = country.uppercase().map { String(Character.toChars(0x1F1E6 + (it - 'A'))) }.joinToString("")
    }

    /** The 20 languages, each written in its own language. Latin scripts first (A-Z), then the others. */
    val all = listOf(
        Language("id", "Bahasa Indonesia", "ID"),
        Language("de", "Deutsch", "DE"),
        Language("en", "English", "GB"),
        Language("es", "Español", "ES"),
        Language("fr", "Français", "FR"),
        Language("it", "Italiano", "IT"),
        Language("nl", "Nederlands", "NL"),
        Language("pl", "Polski", "PL"),
        Language("pt-BR", "Português (Brasil)", "BR"),
        Language("vi", "Tiếng Việt", "VN"),
        Language("tr", "Türkçe", "TR"),
        Language("ru", "Русский", "RU"),
        Language("uk", "Українська", "UA"),
        Language("ar", "العربية", "SA"),
        Language("hi", "हिन्दी", "IN"),
        Language("th", "ไทย", "TH"),
        Language("ja", "日本語", "JP"),
        Language("ko", "한국어", "KR"),
        Language("zh-CN", "简体中文", "CN"),
        Language("zh-TW", "繁體中文", "TW"),
    )

    private const val PREFS = "compressor_prefs"
    private const val PREF_LANGUAGE = "app_language"

    private val usesSystemStore get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    private fun savedTag(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(PREF_LANGUAGE, null)

    /** Android 12 and older: a context that shows the chosen language (used by the activity and the service). */
    fun wrap(base: Context): Context {
        if (usesSystemStore) return base
        val tag = savedTag(base) ?: return base
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    /** Android 12 and older: put the chosen language into the app-wide resources (texts made outside the screens). */
    @Suppress("DEPRECATION")
    fun applyToApp(app: Context) {
        if (usesSystemStore) return
        val tag = savedTag(app) ?: return
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val res = app.resources
        val config = Configuration(res.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        res.updateConfiguration(config, res.displayMetrics)
    }

    /** Switch the app to [tag]. The screen is rebuilt in the new language at once. */
    fun set(activity: Activity, tag: String) {
        if (usesSystemStore) {
            // The system stores the choice and recreates the screen itself.
            activity.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(tag)
        } else {
            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(PREF_LANGUAGE, tag).commit()
            applyToApp(activity.applicationContext)
            activity.recreate()
        }
    }

    /** Tag of the language the app shows now (the phone's language when nothing was picked; English if that is not one of the 20). */
    fun currentTag(context: Context): String {
        val locale = context.resources.configuration.locales[0]
        val lang = locale.language
        return when {
            lang == "zh" -> {
                val traditional = locale.script == "Hant" || locale.country in setOf("TW", "HK", "MO")
                if (traditional) "zh-TW" else "zh-CN"
            }
            lang == "pt" -> "pt-BR"
            lang == "in" || lang == "id" -> "id"
            all.any { it.tag == lang } -> lang
            else -> "en"
        }
    }
}
