package app.couch.launcher.domain

object PlayedLabel {
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    fun of(lastPlayed: Long, now: Long, language: Language = Language.Default): String? {
        if (lastPlayed <= 0) return null
        val age = (now - lastPlayed).coerceAtLeast(0)
        return when (language) {
            Language.EN -> english(age)
            Language.PT_BR -> portuguese(age)
        }
    }

    private fun english(age: Long) = when {
        age < MINUTE -> "Just now"
        age < HOUR -> ago(age / MINUTE, "minute")
        age < DAY -> ago(age / HOUR, "hour")
        age < 2 * DAY -> "Yesterday"
        else -> ago(age / DAY, "day")
    }

    private fun ago(n: Long, unit: String) = "$n $unit${if (n == 1L) "" else "s"} ago"

    private fun portuguese(age: Long) = when {
        age < MINUTE -> "Agora mesmo"
        age < HOUR -> since(age / MINUTE, "minuto", "minutos")
        age < DAY -> since(age / HOUR, "hora", "horas")
        age < 2 * DAY -> "Ontem"
        else -> since(age / DAY, "dia", "dias")
    }

    private fun since(n: Long, one: String, many: String) = "Há $n ${if (n == 1L) one else many}"
}
