package app.ownly.app

/**
 * The chosen photos that were not kept, either because they could not be read or because the thing was full.
 */
class Shortfall(private val unread: Int, private val extra: Int) {
    fun text(): String = listOf(unread to "could not be read", extra to "did not fit")
        .filter { (count, _) -> count > 0 }
        .joinToString(", ") { (count, reason) -> "$count ${if (count == 1) "photo" else "photos"} $reason" }
}
