package sg.scamdrill.data

/**
 * A language the scammer can speak.
 *
 * @param ui interface language used for menus and the debrief ("en", "zh", "ms", "ta").
 * @param stt BCP-47 tag for Android speech recognition, or null if no recogniser supports it.
 * @param tts locale tags tried in order when picking a text-to-speech voice. Empty = no voice.
 * @param ttsNeedsCountry require an exact regional voice. Cantonese needs this, otherwise a
 *   Mandarin voice would read Cantonese text with Mandarin pronunciation.
 * @param dialect Chinese dialects with no phone speech support and weaker AI text quality.
 */
data class GameLanguage(
    val id: String,
    val english: String,
    val native: String,
    val ui: String,
    val stt: String?,
    val tts: List<String>,
    val ttsNeedsCountry: Boolean = false,
    val dialect: Boolean = false,
    val promptStyle: String,
    val romanization: String? = null,
    val stopWords: Set<String> = emptySet(),
)

object Languages {
    val all = listOf(
        GameLanguage(
            id = "en", english = "English", native = "English", ui = "en",
            stt = "en-SG", tts = listOf("en-SG", "en-GB", "en-US"),
            promptStyle = "Singapore English. A light touch of Singlish (\"eh\", \"ah\", \"lah\") is fine, but stay easy to understand.",
        ),
        GameLanguage(
            id = "zh", english = "Mandarin", native = "华语", ui = "zh",
            stt = "zh-CN", tts = listOf("zh-SG", "zh-CN"),
            promptStyle = "Singapore Mandarin, written in Simplified Chinese characters.",
        ),
        GameLanguage(
            id = "ms", english = "Malay", native = "Bahasa Melayu", ui = "ms",
            stt = "ms-MY", tts = listOf("ms-SG", "ms-MY"),
            promptStyle = "Bahasa Melayu as spoken in Singapore (casual spoken Malay, not formal written Malay).",
        ),
        GameLanguage(
            id = "ta", english = "Tamil", native = "தமிழ்", ui = "ta",
            stt = "ta-IN", tts = listOf("ta-SG", "ta-IN"),
            promptStyle = "Tamil as spoken in Singapore (natural spoken Tamil, in Tamil script).",
        ),
        GameLanguage(
            id = "yue", english = "Cantonese", native = "廣東話", ui = "zh",
            stt = "yue-Hant-HK", tts = listOf("yue-HK", "zh-HK"), ttsNeedsCountry = true,
            promptStyle = "Colloquial Cantonese as spoken by Singaporean Cantonese speakers, written with Cantonese characters in Traditional Chinese (e.g. 係、唔、嘅、咗、喺、乜嘢). Do not write standard Mandarin.",
        ),
        GameLanguage(
            id = "nan", english = "Hokkien", native = "福建话", ui = "zh",
            stt = null, tts = emptyList(), dialect = true,
            promptStyle = "Singapore Hokkien (Southern Min). Write in Han characters using Hokkien words and grammar (e.g. 毋、欲、佇、啥物、這馬、會使、按怎), not Mandarin.",
            romanization = "Pe̍h-ōe-jī (POJ)",
        ),
        GameLanguage(
            id = "teochew", english = "Teochew", native = "潮州话", ui = "zh",
            stt = null, tts = emptyList(), dialect = true,
            promptStyle = "Teochew (Chaozhou Min) as spoken in Singapore. Write in Han characters using Teochew words and grammar (e.g. 伊、乜个、勿、底人), not Mandarin.",
            romanization = "Peng'im",
        ),
        GameLanguage(
            id = "hakka", english = "Hakka", native = "客家话", ui = "zh",
            stt = null, tts = emptyList(), dialect = true,
            promptStyle = "Hakka as spoken in Singapore. Write in Han characters using Hakka words and grammar (e.g. 佢、係、冇、麼个、恁), not Mandarin.",
            romanization = "Pha̍k-fa-sṳ",
        ),
        GameLanguage(
            id = "hainanese", english = "Hainanese", native = "海南话", ui = "zh",
            stt = null, tts = emptyList(), dialect = true,
            promptStyle = "Hainanese (Qiongwen Min) as spoken in Singapore. Write in Han characters using Hainanese words and grammar, not Mandarin.",
            romanization = "a common Hainanese romanisation",
        ),
    )

    fun byId(id: String): GameLanguage = all.firstOrNull { it.id == id } ?: all.first()

    private val commonStopWords = setOf(
        "stop", "end", "停", "停止", "结束", "結束", "berhenti", "நிறுத்து",
    )

    /** True only when the whole reply is a stop word, so "stop calling me" still goes to the scammer. */
    fun isStopWord(text: String, lang: GameLanguage): Boolean {
        val normalized = text.trim().lowercase().trimEnd('.', '!', '。', '！', ' ')
        return normalized in commonStopWords || normalized in lang.stopWords
    }
}
