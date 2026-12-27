package app.ownly.app

/**
 * One pass through the things due for review, with a note of every decision made so far.
 */
class Round(private val tags: List<String>, private val notes: List<Pair<String, String>>) {
    constructor(tags: List<String>) : this(tags, emptyList())
    fun with(tag: String, note: String): Round = if (tag in left()) Round(tags, notes + (tag to note)) else this
    fun undone(): Round = Round(tags, notes.dropLast(1))
    fun left(): List<String> = tags - notes.map { it.first }.toSet()
    fun last(): String = notes.lastOrNull()?.second.orEmpty()
    fun done(): Int = notes.size
    fun size(): Int = tags.size
}
