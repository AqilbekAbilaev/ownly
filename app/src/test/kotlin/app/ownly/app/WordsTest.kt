package app.ownly.app

import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.equalTo

/**
 * Checks that moments, amounts and events read the way the design words them.
 */
class WordsTest {

    @Test
    fun leavesTheYearOutOfARecentDay() {
        val today = LocalDate.of(Random.nextInt(2001, 2090), 1, 22)
        assertThat(
            "Recent day was not shortened to its day and month",
            brief(today.minusDays(20).atTime(9, 41).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli().toString(), today),
            equalTo("2 Jan"),
        )
    }

    @Test
    fun keepsTheYearOfADayLongPast() {
        val year = Random.nextInt(2001, 2090)
        assertThat(
            "Day long past did not keep its year",
            brief(
                LocalDate.of(year, 3, 7).atTime(23, 5).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli().toString(),
                LocalDate.of(year + 2, 3, 7),
            ),
            equalTo("7 Mar $year"),
        )
    }

    @Test
    fun groupsTheDigitsOfAnAmount() {
        val thousands = Random.nextInt(100, 999)
        assertThat("Amount did not group its digits", money("${thousands}050"), equalTo("$thousands,050 UZS"))
    }

    @Test
    fun namesAReviewThatKeptTheThing() {
        assertThat(
            "Review that kept the thing was not named",
            chapter(Face().with("reviewed", Random.nextLong().toString())),
            equalTo("Kept in review"),
        )
    }

    @Test
    fun namesAFarewellByItsStatus() {
        assertThat(
            "Farewell was not named by its status",
            chapter(Face().with("reviewed", Random.nextLong().toString()).with("status", "trashed")),
            equalTo("Trashed"),
        )
    }

    @Test
    fun namesTheDayAThingWasAdded() {
        assertThat(
            "Addition was not named",
            chapter(Face().with("added", Random.nextLong().toString()).with("status", "owned")),
            equalTo("Added"),
        )
    }

    @Test
    fun namesAnEdit() {
        assertThat("Edit was not named", chapter(Face().with("edited", Random.nextLong().toString())), equalTo("Edited"))
    }
}
