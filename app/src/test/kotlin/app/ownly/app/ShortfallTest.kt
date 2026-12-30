package app.ownly.app

import kotlin.random.Random
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.equalTo

/**
 * Checks that the owner is told about every chosen photo that was not kept.
 */
class ShortfallTest {

    @Test
    fun staysSilentWhenEveryPhotoWasKept() {
        assertThat("Shortfall complained although nothing was lost", Shortfall(0, 0).text(), equalTo(""))
    }

    @Test
    fun namesASingleUnreadablePhoto() {
        assertThat("Shortfall did not mention the unreadable photo", Shortfall(1, 0).text(), equalTo("1 photo could not be read"))
    }

    @Test
    fun countsPhotosThatDidNotFit() {
        val count = Random.nextInt(2, 40)
        assertThat("Shortfall did not count the photos over the limit", Shortfall(0, count).text(), equalTo("$count photos did not fit"))
    }

    @Test
    fun tellsAboutBothLossesTogether() {
        val unread = Random.nextInt(2, 10)
        val extra = Random.nextInt(2, 40)
        assertThat(
            "Shortfall left out one of the two losses",
            Shortfall(unread, extra).text(),
            equalTo("$unread photos could not be read, $extra photos did not fit"),
        )
    }
}
