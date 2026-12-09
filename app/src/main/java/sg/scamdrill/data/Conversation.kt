package sg.scamdrill.data

/** A piece of text in each interface language: English, Simplified Chinese, Malay, Tamil. */
class L(val en: String, val zh: String, val ms: String, val ta: String) {
    operator fun invoke(ui: String): String = when (ui) {
        "zh" -> zh
        "ms" -> ms
        "ta" -> ta
        else -> en
    }
}

enum class Mode { CALL, CHAT }

enum class Role { SCAMMER, USER }

data class Msg(val role: Role, val text: String, val romanization: String? = null)

data class RedFlag(val quote: String, val why: String)

data class Debrief(
    val outcome: String, // "resisted" | "partial" | "scammed"
    val score: Int,
    val summary: String,
    val leaked: List<String>,
    val redFlags: List<RedFlag>,
    val didWell: List<String>,
    val tips: List<String>,
)
