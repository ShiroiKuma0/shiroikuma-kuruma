package shiroikuma.kuruma

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale
import net.prototux.aare.R
import org.xmlpull.v1.XmlPullParser

/**
 * The app's own language, chosen in the first section of the UI page.
 *
 * The choice is kept in the fork's preferences and applied to every context the app draws from:
 * the application, each activity and the projection service (the car screen is drawn from that
 * one). From Android 13 the system is told too, so that its own per-app language screen agrees.
 * It is asserted again at every start, because EMUI forgets it over a sideloaded update.
 */
object SkLanguage {
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

    /** The short list in res/xml/locales_config.xml: Japanese and English first. */
    private fun offered(context: Context): List<String> {
        val tags = mutableListOf<String>()
        val parser = context.resources.getXml(R.xml.locales_config)
        try {
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG && parser.name == "locale") {
                    parser.getAttributeValue(ANDROID_NS, "name")?.let(tags::add)
                }
            }
        } finally {
            parser.close()
        }
        return tags
    }

    /** A row of the picker: the tag stored and applied, the language in its own words, its country, the tag shown and the flag. */
    class Entry(val tag: String, val name: String, val country: String, val shownTag: String, val flag: Int)

    fun tag(context: Context): String =
        context.getSharedPreferences(SkUi.PREFS, Context.MODE_PRIVATE).getString(SkUi.LANGUAGE, "").orEmpty()

    /** Japanese, then English: the two pills above the box, which never scroll. */
    fun pinned(context: Context): List<Entry> = offered(context).take(2).map(::entry)

    /** The rows of the box after "System default", by their own name; a language chosen earlier and no longer listed stays a row. */
    fun boxed(context: Context): List<Entry> {
        val tags = offered(context)
        val current = tag(context)
        val rest = tags.drop(2).toMutableList()
        if (current.isNotEmpty() && current !in tags) rest += current
        return rest.map(::entry).sortedBy { it.name.lowercase(Locale.ROOT) }
    }

    /** The language in force in its own words; null for the system's. */
    fun currentName(context: Context): String? = tag(context).takeIf { it.isNotEmpty() }?.let { entry(it).name }

    private fun entry(tag: String): Entry {
        val locale = Locale.forLanguageTag(tag)
        val country = locale.country.ifEmpty { COUNTRY[locale.language].orEmpty() }
        return Entry(
            tag = tag,
            name = locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) },
            country = if (country.isEmpty()) "" else Locale("", country).getDisplayCountry(locale),
            shownTag = if (locale.country.isNotEmpty() || country.isEmpty()) tag else "${locale.language}-$country",
            flag = FLAGS[country] ?: R.drawable.sk_flag_globe,
        )
    }

    /** The main country of each listed language. Portuguese is Portugal's (白い熊, 2026-11-27). */
    private val COUNTRY = mapOf(
        "ja" to "JP", "en" to "US", "ar" to "EG", "cs" to "CZ", "da" to "DK", "de" to "DE", "es" to "ES",
        "fi" to "FI", "fr" to "FR", "hu" to "HU", "it" to "IT", "nb" to "NO", "nl" to "NL", "pl" to "PL",
        "pt" to "PT", "ro" to "RO", "ru" to "RU", "sv" to "SE", "uk" to "UA", "vi" to "VN", "zh" to "CN",
        // Indonesian is "in" to older Androids and "id" to newer ones; zh-TW carries its own country.
        "el" to "GR", "id" to "ID", "in" to "ID", "ko" to "KR", "tr" to "TR",
    )

    /** One bundled image per country of the list; the globe otherwise. Referred to by id, so the shrinker keeps them. */
    private val FLAGS = mapOf(
        "JP" to R.drawable.sk_flag_jp, "US" to R.drawable.sk_flag_us, "EG" to R.drawable.sk_flag_eg,
        "CZ" to R.drawable.sk_flag_cz, "DK" to R.drawable.sk_flag_dk, "DE" to R.drawable.sk_flag_de,
        "ES" to R.drawable.sk_flag_es, "FI" to R.drawable.sk_flag_fi, "FR" to R.drawable.sk_flag_fr,
        "HU" to R.drawable.sk_flag_hu, "IT" to R.drawable.sk_flag_it, "NO" to R.drawable.sk_flag_no,
        "NL" to R.drawable.sk_flag_nl, "PL" to R.drawable.sk_flag_pl, "PT" to R.drawable.sk_flag_pt,
        "RO" to R.drawable.sk_flag_ro, "RU" to R.drawable.sk_flag_ru, "SE" to R.drawable.sk_flag_se,
        "UA" to R.drawable.sk_flag_ua, "VN" to R.drawable.sk_flag_vn, "CN" to R.drawable.sk_flag_cn,
        "GR" to R.drawable.sk_flag_gr, "ID" to R.drawable.sk_flag_id, "KR" to R.drawable.sk_flag_kr,
        "TR" to R.drawable.sk_flag_tr, "TW" to R.drawable.sk_flag_tw,
    )

    /** [base] in the chosen language, or [base] itself when the system's language is wanted. */
    fun wrap(base: Context): Context {
        val tag = tag(base)
        if (tag.isEmpty()) return base
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(configuration)
    }

    /**
     * The car screen's [context] in the chosen language: a display of its own takes the phone's language again,
     * whatever its outer context has. Laid over it, so that the display's window manager and its size stay.
     */
    fun over(context: Context): Context {
        val tag = tag(context)
        if (tag.isEmpty()) return context
        val language = Configuration().apply { fontScale = 0f; setLocale(Locale.forLanguageTag(tag)) } // 0: not set
        return android.view.ContextThemeWrapper(context, 0).apply { applyOverrideConfiguration(language) }
    }

    /** Stores [tag] (empty: the system's language) and redraws [activity] in it. */
    fun set(activity: Activity, tag: String) {
        SkUi.init(activity)
        SkUi.language = tag
        tellSystem(activity, tag)
        activity.recreate()
    }

    /** At every start: the stored choice again, for a system that forgot it. */
    fun reassert(context: Context) {
        val tag = tag(context)
        if (tag.isNotEmpty()) tellSystem(context, tag)
    }

    private fun tellSystem(context: Context, tag: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val manager = context.getSystemService(LocaleManager::class.java) ?: return
        val wanted = if (tag.isEmpty()) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
        runCatching { if (manager.applicationLocales != wanted) manager.applicationLocales = wanted }
    }
}
