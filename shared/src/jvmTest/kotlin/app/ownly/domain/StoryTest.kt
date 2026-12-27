package app.ownly.domain

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.emptyString
import org.hamcrest.Matchers.equalTo

/**
 * Checks that a story records, undoes and prints the events of a thing.
 */
class StoryTest {

    @Test
    fun isOverOnceDonated() {
        assertThat(
            "Story was not over after a donation",
            Story(Added(Random.nextLong())).with(Donated(Random.nextLong())).over(),
            equalTo(true),
        )
    }

    @Test
    fun isNotOverWhenKept() {
        assertThat(
            "Story was over after the thing was kept",
            Story(Added(Random.nextLong())).with(Kept(Random.nextLong())).over(),
            equalTo(false),
        )
    }

    @Test
    fun forgetsTheLastEventWhenUndone() {
        assertThat(
            "Story still ended in a sale after undo",
            Story(Added(Random.nextLong()))
                .with(Sold(Random.nextLong(), Amount(Random.nextLong(0, 99))))
                .undone()
                .over(),
            equalTo(false),
        )
    }

    @Test
    fun cannotUndoTheAddition() {
        assertFailsWith<IllegalStateException>("Story undid the moment the thing was added") {
            Story(Added(Random.nextLong())).undone()
        }
    }

    @Test
    fun printsWhenTheThingWasLetGo() {
        val moment = Random.nextLong()
        assertThat(
            "Story did not print when the thing was let go",
            Story(Added(Random.nextLong())).with(Trashed(moment)).print(FakeCard()).text("gone"),
            equalTo(moment.toString()),
        )
    }

    @Test
    fun printsTheStatusOfItsLastEvent() {
        assertThat(
            "Story did not print the donated status",
            Story(Added(Random.nextLong()))
                .with(Kept(Random.nextLong()))
                .with(Donated(Random.nextLong()))
                .print(FakeCard())
                .text("status"),
            equalTo("donated"),
        )
    }

    @Test
    fun rejectsANegativeSalePrice() {
        assertFailsWith<IllegalArgumentException>("Sale accepted a negative amount") {
            Sell(Amount(-Random.nextLong(1, 1_000_000))).event(Random.nextLong())
        }
    }

    @Test
    fun turnsAKeepVerdictIntoAReview() {
        val moment = Random.nextLong()
        assertThat(
            "Keep did not record the review moment",
            Story(Added(Random.nextLong())).with(Keep().event(moment)).print(FakeCard()).text("reviewed"),
            equalTo(moment.toString()),
        )
    }

    @Test
    fun printsNoAmountForAnUnpricedSale() {
        assertThat(
            "An unpriced sale printed an amount",
            Story(Added(Random.nextLong()))
                .with(Sell(NoPrice()).event(Random.nextLong()))
                .print(FakeCard())
                .text("amount"),
            emptyString(),
        )
    }

    @Test
    fun isNotHeldBeforeItWasAdded() {
        val moment = Random.nextLong(1_000, 1_000_000)
        assertThat(
            "Story claimed the thing was owned before it was added",
            Story(Added(moment)).held(moment - Random.nextLong(1, 1_000)),
            equalTo(false),
        )
    }

    @Test
    fun isHeldAfterItWasAdded() {
        val moment = Random.nextLong(0, 1_000_000)
        assertThat(
            "Story denied the thing was owned after it was added",
            Story(Added(moment)).with(Kept(moment + 5)).held(moment + Random.nextLong(0, 1_000)),
            equalTo(true),
        )
    }

    @Test
    fun isNotHeldOnceLetGo() {
        val moment = Random.nextLong(0, 1_000_000)
        assertThat(
            "Story claimed the thing was still owned after it was let go",
            Story(Added(moment)).with(Donated(moment + 10)).held(moment + 10 + Random.nextLong(0, 1_000)),
            equalTo(false),
        )
    }

    @Test
    fun knowsWhenItBegan() {
        val moment = Random.nextLong()
        assertThat(
            "Story did not know when the thing was added",
            Story(Added(moment)).with(Kept(Random.nextLong())).began(),
            equalTo(moment),
        )
    }

    @Test
    fun printsEveryEventOnItsOwnCard() {
        val moment = Random.nextLong()
        assertThat(
            "Story did not print each event on a card of its own",
            Story(Added(Random.nextLong())).with(Kept(moment)).with(Kept(Random.nextLong()))
                .chapters(FakeCard())[1]
                .text("reviewed"),
            equalTo(moment.toString()),
        )
    }

    @Test
    fun undoesTheDecisionMadeBeforeAnEdit() {
        assertThat(
            "Story did not take back the decision made before an edit",
            Story(Added(Random.nextLong()))
                .with(Kept(Random.nextLong(1, 99)))
                .with(Edited(Random.nextLong()))
                .undone()
                .reviewed(),
            equalTo(Long.MIN_VALUE),
        )
    }

    @Test
    fun cannotUndoAnEdit() {
        assertFailsWith<IllegalStateException>("Story undid an edit as if it were a decision") {
            Story(Added(Random.nextLong())).with(Edited(Random.nextLong())).undone()
        }
    }
}
