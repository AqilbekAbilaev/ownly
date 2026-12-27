package app.ownly.domain

/**
 * What a thing is called, what kind of thing it is, and what else is worth remembering about it.
 */
interface Description {
    fun <C : Card<C>> print(card: C): C
    fun blank(): Boolean
    fun mentions(text: String): Boolean
    fun under(kind: Kind): Boolean
}

/**
 * A kind of thing that owned things are grouped by.
 */
interface Kind {
    fun <C : Card<C>> print(card: C): C
    fun covers(other: Kind): Boolean
    fun has(text: String): Boolean
}

/**
 * The name, category and notes of one thing, as the owner wrote them.
 */
class Label(private val name: String, private val category: Kind, private val notes: String) : Description {
    override fun <C : Card<C>> print(card: C): C = category.print(
        card.with("name", name.trim()).with("notes", notes.trim()),
    )
    override fun blank(): Boolean = name.isBlank()
    override fun mentions(text: String): Boolean =
        name.contains(text, ignoreCase = true) || notes.contains(text, ignoreCase = true)
    override fun under(kind: Kind): Boolean = kind.covers(category)
}

/**
 * A named category, such as clothes or books.
 */
class Category(private val name: String) : Kind {
    override fun <C : Card<C>> print(card: C): C = card.with("category", name)
    override fun covers(other: Kind): Boolean = other.has(name)
    override fun has(text: String): Boolean = name == text
}
