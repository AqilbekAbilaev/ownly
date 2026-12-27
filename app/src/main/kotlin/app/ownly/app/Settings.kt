package app.ownly.app

import android.content.Context
import app.ownly.domain.Catalog
import app.ownly.domain.Categories

/**
 * The owner's choices that live outside the inventory, kept in the app's private preferences.
 */
class Settings(private val context: Context) {
    fun catalog(): Catalog = Categories(
        context.getSharedPreferences("ownly", Context.MODE_PRIVATE)
            .getString("categories", null)
            ?.split("\n")
            ?.filter { it.isNotBlank() }
            ?: Starting,
    )
    fun locked(): Boolean = context.getSharedPreferences("ownly", Context.MODE_PRIVATE).getBoolean("lock", false)
    fun lock(on: Boolean) {
        context.getSharedPreferences("ownly", Context.MODE_PRIVATE).edit().putBoolean("lock", on).apply()
    }
    fun save(catalog: Catalog) {
        context.getSharedPreferences("ownly", Context.MODE_PRIVATE).edit().putString("categories", catalog.names().joinToString("\n")).apply()
    }
}
