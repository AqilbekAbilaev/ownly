package app.ownly.app

import java.util.UUID
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.equalTo

/**
 * Checks that a round of review shows every thing once and takes decisions back in order.
 */
class RoundTest {

    @Test
    fun ignoresASecondDecisionOnTheSameThing() {
        val first = "ƒ-${UUID.randomUUID()}"
        val second = "ş-${UUID.randomUUID()}"
        assertThat(
            "Round skipped a thing after two decisions on the one before it",
            Round(listOf(first, second)).with(first, "kept").with(first, "donated").left(),
            contains(second),
        )
    }

    @Test
    fun bringsBackTheLastDecidedThing() {
        val first = "ą-${UUID.randomUUID()}"
        val second = "ß-${UUID.randomUUID()}"
        assertThat(
            "Round did not bring back the thing decided last",
            Round(listOf(first, second)).with(first, "kept").with(second, "sold").undone().left(),
            contains(second),
        )
    }

    @Test
    fun remembersWhatWasDecidedLast() {
        val tag = "ł-${UUID.randomUUID()}"
        val note = "trashed “Çup ${UUID.randomUUID()}”"
        assertThat("Round did not remember its last decision", Round(listOf(tag)).with(tag, note).last(), equalTo(note))
    }
}
