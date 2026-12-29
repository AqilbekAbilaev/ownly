package app.ownly.domain

/**
 * The categories the owner sorts things into, always ending with Other.
 */
interface Catalog {
    fun with(name: String): Catalog
    fun renamed(from: String, to: String): Catalog
    fun without(name: String): Catalog
    fun names(): List<String>
    fun text(): String
}

/**
 * A catalog kept as an ordered list of category names, written as text with one name per line.
 */
class Categories(private val list: List<String>) : Catalog {
    constructor(text: String) : this(text.lines().filter { it.isNotBlank() && it != "Other" } + "Other")
    override fun with(name: String): Catalog {
        require(name.isNotBlank()) { "Catalog cannot hold a blank category" }
        require(list.none { it.equals(name.trim(), ignoreCase = true) }) { "Catalog already holds ${name.trim()}" }
        return Categories(list.filter { it != "Other" } + name.trim() + "Other")
    }
    override fun renamed(from: String, to: String): Catalog {
        require(from != "Other") { "Catalog cannot rename Other" }
        require(to.isNotBlank()) { "Catalog cannot rename $from to a blank name" }
        require(list.none { it != from && it.equals(to.trim(), ignoreCase = true) }) {
            "Catalog already holds ${to.trim()}"
        }
        return Categories(list.map { if (it == from) to.trim() else it })
    }
    override fun without(name: String): Catalog {
        require(name != "Other") { "Catalog cannot remove Other" }
        return Categories(list.filter { it != name })
    }
    override fun names(): List<String> = list
    override fun text(): String = list.joinToString("\n")
}
