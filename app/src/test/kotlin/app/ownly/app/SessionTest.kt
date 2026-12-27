package app.ownly.app

import app.ownly.domain.Category
import app.ownly.domain.Clock
import app.ownly.domain.Donate
import app.ownly.domain.Ids
import app.ownly.domain.Label
import app.ownly.domain.Nowhere
import app.ownly.domain.Place
import app.ownly.domain.Possessions
import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.emptyString
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.not

/**
 * Checks that a session loads and changes the inventory in the background and shows the result.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SessionTest {

    @Test
    fun showsAThingAfterAddingIt() = runTest {
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds("t${Random.nextInt()}"))
        }
        advanceUntilIdle()
        session.add(Label("Çoat ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
        advanceUntilIdle()
        assertThat("Session did not show the added thing", session.inventory().value.count(), equalTo(1))
    }

    @Test
    fun leavesTheInventoryAloneUntilTheBackgroundWorkRuns() = runTest {
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds("t${Random.nextInt()}"))
        }
        advanceUntilIdle()
        session.add(Label("Lamp ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
        assertThat("Session changed the inventory before the background work ran", session.inventory().value.count(), equalTo(0))
    }

    @Test
    fun loadsTheInventoryInTheBackground() = runTest {
        val tag = "l-${UUID.randomUUID()}"
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds(tag))
                .with(Label("Book ${Random.nextInt()}", Category("Books"), ""), Nowhere())
        }
        advanceUntilIdle()
        assertThat("Session did not show the loaded inventory", session.inventory().value.count(), equalTo(1))
    }

    @Test
    fun showsADecision() = runTest {
        val tag = "d-${UUID.randomUUID()}"
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds(tag))
                .with(Label("Hoodie ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
        }
        advanceUntilIdle()
        session.decide(tag, Donate())
        advanceUntilIdle()
        assertThat("Session still showed a donated thing as owned", session.inventory().value.count(), equalTo(0))
    }

    @Test
    fun undoesTheLastDecision() = runTest {
        val tag = "u-${UUID.randomUUID()}"
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds(tag))
                .with(Label("Jeans ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
        }
        advanceUntilIdle()
        session.decide(tag, Donate())
        session.undo()
        advanceUntilIdle()
        assertThat("Session did not bring the thing back after undo", session.inventory().value.count(), equalTo(1))
    }

    @Test
    fun reportsAChangeThatFailed() = runTest {
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds("t${Random.nextInt()}"))
        }
        advanceUntilIdle()
        session.add(Label(" \t ", Category("Other"), ""), Nowhere())
        advanceUntilIdle()
        assertThat("Session kept quiet about a change that failed", session.problem().value, not(emptyString()))
    }

    @Test
    fun showsAnEdit() = runTest {
        val tag = "e-${UUID.randomUUID()}"
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds(tag))
                .with(Label("Mug ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
        }
        advanceUntilIdle()
        session.revise(tag, Label("Mug ${Random.nextInt()}", Category("Kitchen"), ""), Place("Shelf"))
        advanceUntilIdle()
        assertThat("Session did not show the edited place", session.inventory().value.places(), contains("Shelf"))
    }

    @Test
    fun showsTheInventoryAReloadBringsBack() = runTest {
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds("t${Random.nextInt()}"))
        }
        advanceUntilIdle()
        session.reload {
            Possessions(FixedClock(Random.nextLong()), ListedIds("r${Random.nextInt()}", "s${Random.nextInt()}"))
                .with(Label("Ŕestored ${Random.nextInt()}", Category("Other"), ""), Nowhere())
                .with(Label("Ŕestored ${Random.nextInt()}", Category("Other"), ""), Nowhere())
        }
        advanceUntilIdle()
        assertThat("Session did not show the reloaded inventory", session.inventory().value.count(), equalTo(2))
    }

    @Test
    fun keepsTheInventoryWhileABackupRuns() = runTest {
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds("b${Random.nextInt()}"))
                .with(Label("Bag ${Random.nextInt()}", Category("Other"), ""), Nowhere())
        }
        advanceUntilIdle()
        session.backup { }
        advanceUntilIdle()
        assertThat("Session lost the inventory while a backup ran", session.inventory().value.count(), equalTo(1))
    }

    @Test
    fun reportsABackupThatFailed() = runTest {
        val session = Session(this, StandardTestDispatcher(testScheduler)) {
            Possessions(FixedClock(Random.nextLong()), ListedIds("f${Random.nextInt()}"))
        }
        advanceUntilIdle()
        session.backup { error("Disk is full ${UUID.randomUUID()}") }
        advanceUntilIdle()
        assertThat("Session kept quiet about a backup that failed", session.problem().value, not(emptyString()))
    }
}

/**
 * A clock that always shows the moment it was given.
 */
class FixedClock(private val moment: Long) : Clock {
    override fun now(): Long = moment
}

/**
 * A source of tags that hands out the given tags in order.
 */
class ListedIds(private val tags: Iterator<String>) : Ids {
    constructor(vararg tag: String) : this(tag.iterator())
    override fun next(): String = tags.next()
}
