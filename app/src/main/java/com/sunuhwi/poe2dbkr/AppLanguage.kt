package com.sunuhwi.poe2dbkr

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import java.util.Locale

/**
 * 앱에서 고를 수 있는 언어.
 *
 * [sitePath]는 poe2db.tw가 그 언어로 페이지를 내놓는 주소 조각이다
 * (한국어 `kr`, 영어 `us`, 일본어 `jp`, 중국어 간체 `cn`).
 */
enum class AppLanguage(
    val tag: String,
    @StringRes val label: Int,
    val sitePath: String,
) {
    KO("ko", R.string.language_ko, "kr"),
    EN("en", R.string.language_en, "us"),
    JA("ja", R.string.language_ja, "jp"),
    ZH("zh", R.string.language_zh, "cn"),
    ;

    /** 앱 자료(카탈로그·설명)가 아직 한국어라서, 이름만이라도 영문으로 앞세울 수 있는 언어 */
    val prefersLatinNames: Boolean get() = this == EN

    companion object {
        /** 앱을 처음 열었을 때의 언어 — 내장 자료가 한국어라 한국어로 시작한다 */
        val DEFAULT = KO

        fun of(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: DEFAULT
    }
}

/** 고른 언어를 기기에 기억한다 (앱을 다시 열어도 같은 언어). */
class LanguageStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): AppLanguage = AppLanguage.of(prefs.getString(KEY, null))

    fun save(language: AppLanguage) {
        prefs.edit().putString(KEY, language.tag).apply()
    }

    private companion object {
        const val PREFS = "app_language"
        const val KEY = "language"
    }
}

object AppLocale {

    private val SITE_PATH = Regex("(https?://poe2db\\.tw/)(kr|us|jp|cn|tw)(/|$)")

    fun current(context: Context): AppLanguage = LanguageStore(context).load()

    /** 액티비티가 쓰는 자원을 고른 언어로 갈아 끼운다 */
    fun wrap(base: Context): Context {
        val language = LanguageStore(base).load()
        val locale = Locale.forLanguageTag(language.tag)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    /** poe2db.tw 주소를 고른 언어 판으로 바꾼다. poe2db 주소가 아니면 그대로 둔다. */
    fun siteUrl(url: String, language: AppLanguage): String {
        val match = SITE_PATH.find(url) ?: return url
        return url.replaceRange(match.range, match.groupValues[1] + language.sitePath + match.groupValues[3])
    }

    fun siteHome(language: AppLanguage): String = "https://poe2db.tw/${language.sitePath}/"
}
