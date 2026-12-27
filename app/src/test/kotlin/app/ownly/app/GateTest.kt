package app.ownly.app

import kotlin.random.Random
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.equalTo

/**
 * Checks when the app lock keeps the screen hidden and when it lets the owner in.
 */
class GateTest {

    @Test
    fun neverLocksWhenTurnedOff() {
        assertThat(
            "The lock hid the screen while it was turned off",
            Gate(false, Random.nextBoolean()).shut().locked(),
            equalTo(false),
        )
    }

    @Test
    fun locksWhenTheAppLeavesTheScreen() {
        assertThat(
            "The lock let the screen show after the app went to the background",
            Gate(true, true).shut().locked(),
            equalTo(true),
        )
    }

    @Test
    fun opensOnceTheOwnerIsLetIn() {
        assertThat(
            "The lock stayed shut after the owner was let in",
            Gate(true, false).opened().locked(),
            equalTo(false),
        )
    }

    @Test
    fun staysOpenWhenTurnedOnDuringUse() {
        assertThat(
            "Turning the lock on hid the screen right away",
            Gate(false, true).switched(true).locked(),
            equalTo(false),
        )
    }

    @Test
    fun startsShutWhenTurnedOn() {
        assertThat("The lock showed the screen before the owner was let in", Gate(true).locked(), equalTo(true))
    }

    @Test
    fun knowsWhetherItIsOn() {
        assertThat("The lock forgot that it was turned on", Gate(false, true).switched(true).on(), equalTo(true))
    }
}
