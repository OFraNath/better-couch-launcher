package app.couch.launcher.domain

object PlayedLabel {
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    private fun plural(n: Long, unit: String) = "$n $unit${if (n == 1L) "" else "s"} ago"

    fun of(lastPlayed: Long, now: Long): String? {
        if (lastPlayed <= 0) return null
        val age = (now - lastPlayed).coerceAtLeast(0)
        return when {
            age < MINUTE -> "Just now"
            age < HOUR -> plural(age / MINUTE, "minute")
            age < DAY -> plural(age / HOUR, "hour")
            age < 2 * DAY -> "Yesterday"
            else -> plural(age / DAY, "day")
        }
    }
}
