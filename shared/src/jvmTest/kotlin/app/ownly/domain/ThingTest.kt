package app.ownly.domain

import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.equalTo

/**
 * Checks that a thing knows its state and prints itself correctly.
 */
class ThingTest {

    @Test
    fun printsItsName() {
        val name = "Wööl coat ${UUID.randomUUID()}"
        assertThat(
            "Thing did not print its name",
            Belonging(
                "t${Random.nextInt()}",
                Label(name, Category("Clothes"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .print(FakeCard())
                .text("name"),
            equalTo(name),
        )
    }

    @Test
    fun staysOwnedWhenKept() {
        assertThat(
            "Thing was not owned after being kept",
            Belonging(
                "t${Random.nextInt()}",
                Label("Hat ${Random.nextInt()}", Category("Clothes"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .decided(Kept(Random.nextLong()))
                .owned(),
            equalTo(true),
        )
    }

    @Test
    fun isNotOwnedOnceTrashed() {
        assertThat(
            "Thing was still owned after being trashed",
            Belonging(
                "t${Random.nextInt()}",
                Label("Cable ${Random.nextInt()}", Category("Electronics"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .decided(Trashed(Random.nextLong()))
                .owned(),
            equalTo(false),
        )
    }

    @Test
    fun refusesADecisionOnceLetGo() {
        assertFailsWith<IllegalStateException>("Thing accepted a decision after it was let go") {
            Belonging(
                "t${Random.nextInt()}",
                Label("Vase ${Random.nextInt()}", Category("Other"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .decided(Donated(Random.nextLong()))
                .decided(Kept(Random.nextLong()))
        }
    }

    @Test
    fun knowsItsTag() {
        val tag = "ţag-${UUID.randomUUID()}"
        assertThat(
            "Thing did not recognise its own tag",
            Belonging(
                tag,
                Label("Key ${Random.nextInt()}", Category("Other"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .tagged(tag),
            equalTo(true),
        )
    }

    @Test
    fun printsWhereItIsKept() {
        assertThat(
            "Thing did not print its place",
            Belonging(
                "t${Random.nextInt()}",
                Label("Drill ${Random.nextInt()}", Category("Tools"), ""),
                Place("  Gärage "),
                Story(Added(Random.nextLong())),
            )
                .print(FakeCard())
                .text("place"),
            equalTo("Gärage"),
        )
    }

    @Test
    fun printsTheAmountItSoldFor() {
        val amount = Random.nextLong(0, 10_000_000)
        assertThat(
            "Thing did not print the amount it sold for",
            Belonging(
                "t${Random.nextInt()}",
                Label("Bike ${Random.nextInt()}", Category("Sports"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .decided(Sold(Random.nextLong(), Amount(amount)))
                .print(FakeCard())
                .text("amount"),
            equalTo(amount.toString()),
        )
    }

    @Test
    fun becomesOwnedAgainWhenUndone() {
        assertThat(
            "Thing was not owned again after its decision was undone",
            Belonging(
                "t${Random.nextInt()}",
                Label("Sofa ${Random.nextInt()}", Category("Furniture"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .decided(Sold(Random.nextLong(), Amount(Random.nextLong(0, 100))))
                .undone()
                .owned(),
            equalTo(true),
        )
    }

    @Test
    fun printsItsNewPlaceAfterARevision() {
        assertThat(
            "Thing did not print the place it was moved to",
            Belonging(
                "t${Random.nextInt()}",
                Label("Box ${Random.nextInt()}", Category("Other"), ""),
                Place("Attic"),
                Story(Added(Random.nextLong())),
            )
                .revised(Label("Box ${Random.nextInt()}", Category("Other"), ""), Place("Çellar"))
                .print(FakeCard())
                .text("place"),
            equalTo("Çellar"),
        )
    }

    @Test
    fun refusesARevisionOnceLetGo() {
        assertFailsWith<IllegalStateException>("Thing accepted an edit after it was let go") {
            Belonging(
                "t${Random.nextInt()}",
                Label("Old ${Random.nextInt()}", Category("Other"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .decided(Trashed(Random.nextLong()))
                .revised(Label("New ${Random.nextInt()}", Category("Other"), ""), Nowhere())
        }
    }

    @Test
    fun printsAChapterForEveryDecision() {
        assertThat(
            "Thing did not print one chapter for each thing that happened to it",
            Belonging(
                "t${Random.nextInt()}",
                Label("Çap ${Random.nextInt()}", Category("Clothes"), ""),
                Nowhere(),
                Story(Added(Random.nextLong())),
            )
                .decided(Kept(Random.nextLong()))
                .decided(Donated(Random.nextLong()))
                .chapters(FakeCard())
                .size,
            equalTo(3),
        )
    }
}
