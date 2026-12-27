package app.ownly.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class BrowseTest {

    private fun sample(): Inventory {
        val clock = FakeClock()
        val inventory = newInventory(clock)
        fun add(name: String, category: Category, place: String?, notes: String? = null) {
            inventory.add(name = name, category = category, place = place, notes = notes); clock.advance()
        }
        add("Black wool coat", Clothes, "Hallway wardrobe", notes = "Size M, bought in Istanbul")
        add("Gray hoodie", Clothes, "Bedroom wardrobe")
        add("MacBook Air", Electronics, "Desk")
        add("Sony headphones", Electronics, "Desk")
        add("Atomic Habits", Books, "Bookshelf")
        add("Linen shirt", Clothes, "Bedroom wardrobe")
        return inventory
    }

    @Test
    fun `counts owned items by category`() {
        val inventory = sample()
        inventory.decide(inventory.owned().first { it.name == "Gray hoodie" }.id, Decision.DONATE)

        assertEquals(mapOf(Clothes to 2, Electronics to 2, Books to 1), inventory.countByCategory())
    }

    @Test
    fun `filters by category`() {
        val result = sample().browse(category = Electronics)

        assertEquals(setOf("MacBook Air", "Sony headphones"), result.map { it.name }.toSet())
    }

    @Test
    fun `filters by place`() {
        val result = sample().browse(place = "Bedroom wardrobe")

        assertEquals(setOf("Gray hoodie", "Linen shirt"), result.map { it.name }.toSet())
    }

    @Test
    fun `search matches name, notes and place, ignoring case`() {
        val inventory = sample()

        assertEquals(listOf("Black wool coat"), inventory.browse(query = "istanbul").map { it.name })
        assertEquals(listOf("Atomic Habits"), inventory.browse(query = "HABITS").map { it.name })
        assertEquals(2, inventory.browse(query = "desk").size)
    }

    @Test
    fun `filters combine`() {
        val result = sample().browse(query = "shirt", category = Clothes, place = "Bedroom wardrobe")

        assertEquals(listOf("Linen shirt"), result.map { it.name })
    }

    @Test
    fun `browse never shows items that were let go`() {
        val inventory = sample()
        inventory.decide(inventory.owned().first { it.name == "MacBook Air" }.id, Decision.SELL)

        assertEquals(listOf("Sony headphones"), inventory.browse(category = Electronics).map { it.name })
    }

    @Test
    fun `place suggestions are the places in use, most used first`() {
        assertEquals(
            listOf("Bedroom wardrobe", "Desk", "Bookshelf", "Hallway wardrobe"),
            sample().placeSuggestions(),
        )
    }
}
