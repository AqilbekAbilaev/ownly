package app.ownly.app

import app.ownly.domain.Category
import app.ownly.domain.Clock
import app.ownly.domain.Donate
import app.ownly.domain.Inventory
import app.ownly.domain.Label
import app.ownly.domain.Nowhere
import app.ownly.domain.Possessions
import java.time.Duration
import java.time.ZoneOffset
import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.equalTo

/**
 * Checks that a decline compares the things owned now with those owned on logging day.
 */
class DeclineTest {

    @Test
    fun countsWhatWasOwnedWhenLoggingDayEnded() {
        val days = Random.nextLong(100, 9000)
        val size = Random.nextInt(2, 9)
        val tags = List(size) { UUID.randomUUID().toString() }
        assertThat(
            "Decline did not count the things owned at the end of logging day",
            Decline(
                tags.fold<String, Inventory>(Possessions(FixedClock(Duration.ofDays(days).toMillis()), ListedIds(tags.iterator()))) { all, tag ->
                    all.with(Label("Çup $tag", Category("Kitchen"), ""), Nowhere())
                },
                Duration.ofDays(days + 5).toMillis(),
                ZoneOffset.UTC,
            ).first(),
            equalTo(size),
        )
    }

    @Test
    fun countsWhatWasLetGoSinceLoggingDay() {
        val days = Random.nextLong(100, 9000)
        val tag = UUID.randomUUID().toString()
        assertThat(
            "Decline did not count the thing let go after logging day",
            Decline(
                Possessions(
                    ListedClock(Duration.ofDays(days).toMillis(), Duration.ofDays(days + 2).toMillis()),
                    ListedIds(tag),
                )
                    .with(Label("Ĺamp ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
                    .decided(tag, Donate()),
                Duration.ofDays(days + 5).toMillis(),
                ZoneOffset.UTC,
            ).lost(),
            equalTo(1),
        )
    }

    @Test
    fun startsItsLineWhenLoggingDayEnds() {
        val days = Random.nextLong(100, 9000)
        assertThat(
            "Decline did not start its line at the end of logging day",
            Decline(
                Possessions(FixedClock(Duration.ofDays(days).plusHours(7).toMillis()), ListedIds("d${Random.nextInt()}"))
                    .with(Label("Rüg ${Random.nextInt()}", Category("Furniture"), ""), Nowhere()),
                Duration.ofDays(days + 40).toMillis(),
                ZoneOffset.UTC,
            ).moments().first(),
            equalTo(Duration.ofDays(days + 1).toMillis() - 1),
        )
    }
}

/**
 * A clock that shows the given moments one after another.
 */
class ListedClock(private val moments: Iterator<Long>) : Clock {
    constructor(vararg moment: Long) : this(moment.iterator())
    override fun now(): Long = moments.next()
}
