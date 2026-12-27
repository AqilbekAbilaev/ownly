package app.ownly.app

import app.ownly.domain.Card

/**
 * A card that a thing prints onto, so a screen can show what was printed.
 */
class Face(private val entries: Map<String, String>) : Card<Face> {
    constructor() : this(emptyMap())
    override fun with(key: String, value: String): Face = Face(entries + (key to value))
    fun text(key: String): String = entries.getOrElse(key) { "" }
}
