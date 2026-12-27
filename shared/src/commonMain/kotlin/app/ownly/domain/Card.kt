package app.ownly.domain

/**
 * A surface that things print themselves onto, such as a screen card or a row in an export.
 */
interface Card<C : Card<C>> {
    fun with(key: String, value: String): C
}
