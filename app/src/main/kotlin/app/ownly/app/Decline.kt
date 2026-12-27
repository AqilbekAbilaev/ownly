package app.ownly.app

import app.ownly.domain.Inventory
import java.time.Instant
import java.time.ZoneId

/**
 * The fall in the number of owned things from the end of logging day until now.
 */
class Decline(private val inventory: Inventory, private val now: Long, private val zone: ZoneId) {
    fun first(): Int = inventory.counts(listOf(start())).first()
    fun lost(): Int = first() - inventory.count()
    fun moments(): List<Long> = (0L..12L).map { start() + (now - start()) * it / 12 }
    private fun start(): Long = minOf(
        now,
        Instant.ofEpochMilli(inventory.began()).atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1,
    )
}
