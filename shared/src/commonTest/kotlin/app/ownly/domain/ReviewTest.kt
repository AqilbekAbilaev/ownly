package app.ownly.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ReviewTest {

    @Test
    fun `keeping an item marks it reviewed and leaves it owned`() {
        val clock = FakeClock()
        val inventory = newInventory(clock)
        val coat = inventory.add(name = "Coat", category = Clothes)
        clock.advance()

        val kept = inventory.decide(coat.id, Decision.KEEP)

        assertEquals(Status.OWNED, kept.status)
        assertEquals(clock.nowMillis, kept.lastReviewedAt)
        assertNull(kept.letGoAt)
        assertEquals(1, inventory.ownedCount())
    }

    @Test
    fun `donating, selling or trashing moves an item out of owned and into let go`() {
        val clock = FakeClock()
        val inventory = newInventory(clock)
        val hoodie = inventory.add(name = "Hoodie", category = Clothes)
        val shoes = inventory.add(name = "Running shoes", category = Clothes)
        val charger = inventory.add(name = "Old charger", category = Electronics)
        inventory.add(name = "Coat", category = Clothes)
        clock.advance()

        assertEquals(Status.DONATED, inventory.decide(hoodie.id, Decision.DONATE).status)
        assertEquals(Status.SOLD, inventory.decide(shoes.id, Decision.SELL).status)
        assertEquals(Status.TRASHED, inventory.decide(charger.id, Decision.TRASH).status)

        assertEquals(listOf("Coat"), inventory.owned().map { it.name })
        assertEquals(1, inventory.ownedCount())
        assertEquals(3, inventory.letGo().size)
        inventory.letGo().forEach { assertEquals(clock.nowMillis, it.letGoAt) }
    }

    @Test
    fun `a sale can record the amount received`() {
        val inventory = newInventory()
        val shoes = inventory.add(name = "Running shoes", category = Clothes)

        val sold = inventory.decide(shoes.id, Decision.SELL, amountReceived = 150_000L)

        assertEquals(150_000L, sold.amountReceived)
    }

    @Test
    fun `only a sale can have an amount, and it cannot be negative`() {
        val inventory = newInventory()
        val a = inventory.add(name = "A", category = Clothes)
        val b = inventory.add(name = "B", category = Clothes)

        assertFailsWith<IllegalArgumentException> { inventory.decide(a.id, Decision.DONATE, amountReceived = 10L) }
        assertFailsWith<IllegalArgumentException> { inventory.decide(b.id, Decision.SELL, amountReceived = -1L) }
        assertEquals(2, inventory.ownedCount())
    }

    @Test
    fun `an item already let go cannot be decided again`() {
        val inventory = newInventory()
        val a = inventory.add(name = "A", category = Clothes)
        inventory.decide(a.id, Decision.TRASH)

        assertFailsWith<IllegalStateException> { inventory.decide(a.id, Decision.KEEP) }
    }

    @Test
    fun `deciding on an unknown item fails`() {
        assertFailsWith<NoSuchElementException> { newInventory().decide(ItemId("nope"), Decision.KEEP) }
    }

    @Test
    fun `undo restores the item exactly as it was before the last decision`() {
        val clock = FakeClock()
        val inventory = newInventory(clock)
        val jeans = inventory.add(name = "Blue jeans", category = Clothes)
        clock.advance()
        inventory.decide(jeans.id, Decision.DONATE)

        val restored = inventory.undoLastDecision()

        assertEquals(jeans, restored)
        assertEquals(listOf(jeans), inventory.owned())
        assertEquals(emptyList(), inventory.letGo())
    }

    @Test
    fun `undo works back through several decisions, then returns null`() {
        val inventory = newInventory()
        val a = inventory.add(name = "A", category = Clothes)
        val b = inventory.add(name = "B", category = Clothes)
        inventory.decide(a.id, Decision.KEEP)
        inventory.decide(b.id, Decision.TRASH)

        assertEquals(b, inventory.undoLastDecision())
        assertEquals(a, inventory.undoLastDecision())
        assertNull(inventory.undoLastDecision())
    }

    @Test
    fun `let go history is newest first`() {
        val clock = FakeClock()
        val inventory = newInventory(clock)
        val a = inventory.add(name = "First gone", category = Clothes)
        val b = inventory.add(name = "Second gone", category = Clothes)
        clock.advance(); inventory.decide(a.id, Decision.DONATE)
        clock.advance(); inventory.decide(b.id, Decision.TRASH)

        assertEquals(listOf("Second gone", "First gone"), inventory.letGo().map { it.name })
    }
}
