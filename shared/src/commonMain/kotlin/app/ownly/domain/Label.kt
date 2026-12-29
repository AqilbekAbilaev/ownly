package app.ownly.domain

/**
 * What a thing is called, what kind of thing it is, and what else is worth remembering about it.
 */
interface Description {
    fun <C : Card<C>> print(card: C): C
    fun blank(): Boolean
    fun mentions(text: String): Boolean
    fun under(kind: Kind): Boolean
    fun moved(kind: Kind): Description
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
 * The name, category, notes and photos of one thing, as the owner gave them.
 */
class Label(
    private val name: String,
    private val category: Kind,
    private val notes: String,
    private val picture: Picture,
) : Description {
    constructor(name: String, category: Kind, notes: String) : this(name, category, notes, NoPhoto())
    override fun <C : Card<C>> print(card: C): C = picture.print(
        category.print(card.with("name", name.trim()).with("notes", notes.trim())),
    )
    override fun blank(): Boolean = name.isBlank()
    override fun mentions(text: String): Boolean =
        name.contains(text, ignoreCase = true) || notes.contains(text, ignoreCase = true)
    override fun under(kind: Kind): Boolean = kind.covers(category)
    override fun moved(kind: Kind): Description = Label(name, kind, notes, picture)
}

/**
 * A named category, such as clothes or books.
 */
class Category(private val name: String) : Kind {
    override fun <C : Card<C>> print(card: C): C = card.with("category", name)
    override fun covers(other: Kind): Boolean = other.has(name)
    override fun has(text: String): Boolean = name == text
}

/**
 * What a thing looks like, if the owner took any photos of it.
 */
interface Picture {
    fun <C : Card<C>> print(card: C): C
}

/**
 * Photos kept in the app's own storage, named by their paths, with the main one first.
 */
class Photos(private val paths: List<String>) : Picture {
    constructor(text: String) : this(text.lines().filter { it.isNotBlank() })
    override fun <C : Card<C>> print(card: C): C = card.with("photo", paths.first()).with("photos", paths.joinToString("\n"))
}

/**
 * The absence of a photo, for things nobody photographed.
 */
class NoPhoto : Picture {
    override fun <C : Card<C>> print(card: C): C = card
}
