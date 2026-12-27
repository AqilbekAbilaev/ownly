package app.ownly.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddItemTest {

    @Test
    fun `a new item is owned and counted`() {
        val inventory = newInventory()

        val coat = inventory.add(name = "Black wool coat", category = Clothes)

        assertEquals(Status.OWNED, coat.status)
        assertEquals(1, inventory.ownedCount())
        assertEquals(listOf(coat), inventory.owned())
    }

    @Test
    fun `name and category are the only required fields`() {
        val item = newInventory().add(name = "Passport", category = Category("Documents"))

        assertNull(item.place)
        assertNull(item.notes)
        assertNull(item.photo)
    }

    @Test
    fun `name and place are trimmed, and a blank place means no place`() {
        val inventory = newInventory()

        val a = inventory.add(name = "  Gray hoodie  ", category = Clothes, place = "  Bedroom wardrobe ")
        val b = inventory.add(name = "Socks", category = Clothes, place = "   ")

        assertEquals("Gray hoodie", a.name)
        assertEquals("Bedroom wardrobe", a.place)
        assertNull(b.place)
    }

    @Test
    fun `a blank name is rejected`() {
        val inventory = newInventory()

        assertFailsWith<IllegalArgumentException> { inventory.add(name = "   ", category = Clothes) }
        assertEquals(0, inventory.ownedCount())
    }

    @Test
    fun `each item gets its own id and the time it was added`() {
        val clock = FakeClock(nowMillis = 5_000L)
        val inventory = newInventory(clock)

        val first = inventory.add(name = "iPhone 15", category = Electronics)
        clock.advance()
        val second = inventory.add(name = "MacBook Air", category = Electronics)

        assertTrue(first.id != second.id)
        assertEquals(5_000L, first.addedAt)
        assertEquals(6_000L, second.addedAt)
        assertNull(first.lastReviewedAt)
    }

    @Test
    fun `items are listed newest first`() {
        val clock = FakeClock()
        val inventory = newInventory(clock)

        inventory.add(name = "Old", category = Books); clock.advance()
        inventory.add(name = "New", category = Books)

        assertEquals(listOf("New", "Old"), inventory.owned().map { it.name })
    }
}
