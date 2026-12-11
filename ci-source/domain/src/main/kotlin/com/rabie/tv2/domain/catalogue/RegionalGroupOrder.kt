package com.rabie.tv2.domain.catalogue

import java.text.Normalizer;
import java.util.Locale;

/** Country grouping is applied AFTER saved order: custom positions are retained within
 * each country, but an old mixed order cannot scatter countries again. Names/IDs untouched. */
object RegionalGroupOrder {
    private val separator = Regex("[^\\p{L}\\p{N}]+")
    private val accents = Regex("\\p{M}+")
    private fun normalized(label: String) = accents.replace(Normalizer.normalize(label, Normalizer.Form.NFD), "").uppercase(Locale.ROOT)
    private val arabCountries = listOf(
        "DZ|DZA|ALGERIA|ALGERIE|الجزائر|🇩🇿", "MA|MAR|MOROCCO|MAROC|المغرب|🇲🇦",
        "TN|TUN|TUNISIA|TUNISIE|تونس|🇹🇳", "LY|LIBYA|ليبيا|🇱🇾", "EG|EGY|EGYPT|مصر|🇪🇬",
        "SA|KSA|SAUDI|السعودية|🇸🇦", "AE|UAE|EMIRATES|الامارات|الإمارات|🇦🇪",
        "QA|QATAR|قطر|🇶🇦", "KW|KUWAIT|الكويت|🇰🇼", "BH|BAHRAIN|البحرين|🇧🇭",
        "OM|OMAN|عمان|🇴🇲", "IQ|IRAQ|العراق|🇮🇶", "JO|JORDAN|الاردن|الأردن|🇯🇴",
        "PS|PALESTINE|فلسطين|🇵🇸", "LB|LEBANON|لبنان|🇱🇧", "SY|SYRIA|سوريا|🇸🇾",
        "YE|YEMEN|اليمن|🇾🇪", "SD|SUDAN|السودان|🇸🇩", "MR|MAURITANIA|موريتانيا|🇲🇷"
    )
    private val otherCountries = listOf(
        "FR|FRA|FRANCE|FRENCH|FRANCAIS|FRANCAISE|فرنسا|فرنسية|الفرنسية|🇫🇷",
        "BE|BEL|BELGIUM|BELGIQUE|بلجيكا|🇧🇪", "CH|CHE|SWISS|SWITZERLAND|SUISSE|سويسرا|🇨🇭",
        "CA|CAN|CANADA|كندا|🇨🇦", "UK|GB|GBR|UNITED KINGDOM|BRITISH|بريطانيا|🇬🇧",
        "US|USA|UNITED STATES|AMERICAN|امريكا|🇺🇸", "DE|DEU|GERMANY|GERMAN|ALLEMAGNE|المانيا|🇩🇪",
        "ES|ESP|SPAIN|SPANISH|ESPAGNE|اسبانيا|🇪🇸", "IT|ITA|ITALY|ITALIAN|ITALIA|ITALIE|ايطاليا|🇮🇹",
        "PT|PRT|PORTUGAL|PORTUGUESE|البرتغال|🇵🇹", "TR|TUR|TURKEY|TURKIYE|TURKISH|تركيا|🇹🇷",
        "NL|NLD|NETHERLANDS|DUTCH|HOLLANDE|هولندا|🇳🇱", "PL|POL|POLAND|POLOGNE|بولندا|🇵🇱",
        "SE|SWE|SWEDEN|SUEDE|السويد|🇸🇪", "NO|NOR|NORWAY|NORVEGE|النرويج|🇳🇴",
        "DK|DNK|DENMARK|DANEMARK|الدنمارك|🇩🇰", "FI|FIN|FINLAND|FINLANDE|فنلندا|🇫🇮",
        "GR|GRC|GREECE|GRECE|اليونان|🇬🇷", "RO|ROU|ROMANIA|ROUMANIE|رومانيا|🇷🇴",
        "RU|RUS|RUSSIA|RUSSIAN|RUSSIE|روسيا|🇷🇺", "UA|UKR|UKRAINE|اوكرانيا|🇺🇦",
        "AL|ALB|ALBANIA|ALBANIE|البانيا|🇦🇱", "RS|SRB|SERBIA|SERBIE|صربيا|🇷🇸",
        "HR|HRV|CROATIA|CROATIE|كرواتيا|🇭🇷", "BA|BIH|BOSNIA|BOSNIE|البوسنة|🇧🇦",
        "BG|BGR|BULGARIA|BULGARIE|بلغاريا|🇧🇬", "CZ|CZE|CZECH|CZECHIA|التشيك|🇨🇿",
        "HU|HUN|HUNGARY|HONGRIE|المجر|🇭🇺", "AT|AUT|AUSTRIA|AUTRICHE|النمسا|🇦🇹",
        "IE|IRL|IRELAND|IRLANDE|ايرلندا|🇮🇪", "BR|BRA|BRAZIL|BRESIL|البرازيل|🇧🇷",
        "IN|IND|INDIA|INDIAN|INDE|الهند|🇮🇳", "PK|PAK|PAKISTAN|باكستان|🇵🇰",
        "AF|AFG|AFGHANISTAN|افغانستان|🇦🇫", "IR|IRN|IRAN|ايران|🇮🇷",
        "CN|CHN|CHINA|CHINE|الصين|🇨🇳", "JP|JPN|JAPAN|JAPON|اليابان|🇯🇵",
        "KR|KOR|KOREA|كوريا|🇰🇷", "AU|AUS|AUSTRALIA|AUSTRALIE|استراليا|🇦🇺"
    )
    private val aliases: Map<String, String> = buildMap {
        for ((index, list) in arabCountries.withIndex()) for (name in list.split('|')) put(normalized(name), "0-" + (index + 1).toString().padStart(2, '0'))
        for ((index, list) in otherCountries.withIndex()) for (name in list.split('|')) put(normalized(name), "1-" + index.toString().padStart(2, '0'))
        for (name in listOf("AR", "ARA", "ARAB", "ARABIC", "عربي", "عربية", "العربية", "عرب")) put(normalized(name), "0-00")
        // Complete ISO country coverage without a network service or another hand-written file.
        // Explicit Arabic/major-provider aliases above retain their preferred bucket/order.
        for (code in Locale.getISOCountries().sorted()) {
            val country = Locale("", code)
            val bucket = if (code == "AR") "1-Z-AR" else get(code) ?: "1-Z-" + code
            val flag = code.map { String(Character.toChars(0x1f1e6 + (it - 'A'))) }.joinToString("")
            val names = listOf(code, flag, country.getDisplayCountry(Locale.ENGLISH), country.getDisplayCountry(Locale.FRENCH), country.getDisplayCountry(Locale("ar")))
            for (name in names) {
                val key = if (name == flag) name else separator.replace(normalized(name), " ").trim()
                if (key.isNotEmpty() && !containsKey(key)) put(key, bucket)
            }
        }
    }
    private fun region(label: String): String {
        val text = normalized(label)
        // Look up flag pairs directly instead of scanning every country alias per group.
        for (index in 0 until (text.length - 3).coerceAtLeast(0)) {
            if (Character.isHighSurrogate(text[index])) aliases[text.substring(index, index + 4)]?.let { return it }
        }
        val tokens = separator.split(text).filter { it.isNotBlank() }
        // A provider prefix wins over descriptive text later in its label.
        for (index in tokens.indices) {
            for (length in minOf(5, tokens.size - index) downTo 1) {
                val name = tokens.subList(index, index + length).joinToString(" ")
                if (name.length == 2 && index > 1) continue
                aliases[name]?.let { return it }
            }
        }
        if (label.any { it in '\u0600'..'\u06ff' }) return "0-00"
        return "2"
    }
    fun arrange(labels: List<String>): List<String> = labels.withIndex()
        .map { Triple(region(it.value), it.index, it.value) }
        .sortedWith(compareBy<Triple<String, Int, String>> { it.first }.thenBy { it.second })
        .map { it.third }
}
