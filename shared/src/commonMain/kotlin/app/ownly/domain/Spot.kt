package app.ownly.domain

/**
 * Where a thing is kept.
 */
interface Spot {
    fun <C : Card<C>> print(card: C): C
    fun covers(other: Spot): Boolean
    fun has(text: String): Boolean
    fun mentions(text: String): Boolean
    fun lodged(tally: Tally): Tally
}

/**
 * A running count of how often each place is used, for suggesting places while adding things.
 */
interface Tally {
    fun with(text: String): Tally
    fun list(): List<String>
}

/**
 * A named place in the home, such as the bedroom wardrobe.
 */
class Place(private val name: String) : Spot {
    override fun <C : Card<C>> print(card: C): C = if (name.isBlank()) card else card.with("place", name.trim())
    override fun covers(other: Spot): Boolean = name.isNotBlank() && other.has(name.trim())
    override fun has(text: String): Boolean = name.trim() == text
    override fun mentions(text: String): Boolean = name.contains(text, ignoreCase = true)
    override fun lodged(tally: Tally): Tally = if (name.isBlank()) tally else tally.with(name.trim())
}

/**
 * The absence of a place, for things whose place was never written down.
 */
class Nowhere : Spot {
    override fun <C : Card<C>> print(card: C): C = card
    override fun covers(other: Spot): Boolean = false
    override fun has(text: String): Boolean = false
    override fun mentions(text: String): Boolean = false
    override fun lodged(tally: Tally): Tally = tally
}

/**
 * The places in use, ranked by how many things they hold and then from A to Z.
 */
class Places(private val counts: Map<String, Int>) : Tally {
    constructor() : this(emptyMap())
    override fun with(text: String): Tally = Places(counts + (text to counts.getOrElse(text) { 0 } + 1))
    override fun list(): List<String> = counts.entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .map { it.key }
}
