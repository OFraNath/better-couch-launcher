package app.couch.launcher.domain

enum class Language(val tag: String, val nativeName: String) {
    PT_BR("pt-BR", "Português (Brasil)"),
    EN("en", "English");

    fun next(): Language = entries[(ordinal + 1) % entries.size]

    companion object {
        val Default = EN

        fun fromTag(tag: String?): Language = entries.firstOrNull { it.tag == tag } ?: Default
    }
}
