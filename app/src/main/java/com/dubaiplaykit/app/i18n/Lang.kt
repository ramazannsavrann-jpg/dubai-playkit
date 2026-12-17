package com.dubaiplaykit.app.i18n

import java.util.Locale

/**
 * İki dil desteği: telefon dili Türkçe ise Türkçe, değilse İngilizce gösterilir.
 * Kullanım: loc("Türkçe metin", "English text")
 */
object Lang {
    val isTurkish: Boolean
        get() = Locale.getDefault().language == "tr"
}

fun loc(tr: String, en: String): String = if (Lang.isTurkish) tr else en
