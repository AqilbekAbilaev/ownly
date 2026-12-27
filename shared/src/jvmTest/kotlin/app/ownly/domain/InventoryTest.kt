package app.ownly.domain

import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.empty
import org.hamcrest.Matchers.equalTo

/**
 * Checks that an inventory adds, decides, undoes, counts and finds things correctly.
 */
class InventoryTest {

    @Test
    fun countsAThingAddedToIt() {
        assertThat(
            "Inventory did not count the thing that was added",
            Possessions(FakeClock(Random.nextLong()), FakeIds("ŧag-${UUID.randomUUID()}"))
                .with(Label("Çoat ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
                .count(),
            equalTo(1),
        )
    }

    @Test
    fun rejectsABlankName() {
        assertFailsWith<IllegalArgumentException>("Inventory accepted a thing with a blank name") {
            Possessions(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .with(Label(" \t ", Category("Bööks"), ""), Nowhere())
        }
    }

    @Test
    fun listsOwnedThingsNewestFirst() {
        val first = "Öld ${UUID.randomUUID()}"
        val second = "Néw ${UUID.randomUUID()}"
        assertThat(
            "Inventory did not list the newest thing first",
            Possessions(FakeClock(Random.nextLong()), FakeIds("a${Random.nextInt()}", "b${Random.nextInt()}"))
                .with(Label(first, Category("Tools"), ""), Nowhere())
                .with(Label(second, Category("Tools"), ""), Nowhere())
                .owned(Everything())
                .map { it.print(FakeCard()).text("name") },
            contains(second, first),
        )
    }

    @Test
    fun stopsCountingADonatedThing() {
        val tag = "ðonate-${UUID.randomUUID()}"
        assertThat(
            "Inventory still counted a thing that was donated",
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag))
                .with(Label("Hoodie ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
                .decided(tag, Donate())
                .count(),
            equalTo(0),
        )
    }

    @Test
    fun keepsCountingAKeptThing() {
        val tag = "këep-${UUID.randomUUID()}"
        assertThat(
            "Inventory stopped counting a thing that was kept",
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag))
                .with(Label("Lamp ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
                .decided(tag, Keep())
                .count(),
            equalTo(1),
        )
    }

    @Test
    fun listsThingsLetGoNewestFirst() {
        val first = "ƒirst-${UUID.randomUUID()}"
        val second = "šecond-${UUID.randomUUID()}"
        assertThat(
            "Inventory did not list the most recent thing let go first",
            Possessions(FakeClock(Random.nextLong()), FakeIds(first, second))
                .with(Label("Gone ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .with(Label("Gone ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .decided(first, Trash())
                .decided(second, Donate())
                .gone()
                .map { it.tagged(second) },
            contains(true, false),
        )
    }

    @Test
    fun failsOnAnUnknownTag() {
        assertFailsWith<NoSuchElementException>("Inventory decided on a thing it does not hold") {
            Possessions(FakeClock(Random.nextLong()), FakeIds("ķnown-${Random.nextInt()}"))
                .with(Label("Mug ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .decided("üñknown-${UUID.randomUUID()}", Keep())
        }
    }

    @Test
    fun restoresAThingOnUndo() {
        val tag = "ündo-${UUID.randomUUID()}"
        assertThat(
            "Inventory did not bring back the thing after undo",
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag))
                .with(Label("Jeans ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
                .decided(tag, Sell(Amount(Random.nextLong(0, 1_000_000))))
                .undone()
                .count(),
            equalTo(1),
        )
    }

    @Test
    fun undoesOnlyTheLastDecision() {
        val kept = "ķept-${UUID.randomUUID()}"
        val trashed = "ŧrashed-${UUID.randomUUID()}"
        assertThat(
            "Inventory undid more than the last decision",
            Possessions(FakeClock(Random.nextLong()), FakeIds(kept, trashed))
                .with(Label("Pen ${Random.nextInt()}", Category("Other"), ""), Nowhere())
                .with(Label("Cup ${Random.nextInt()}", Category("Other"), ""), Nowhere())
                .decided(kept, Trash())
                .decided(trashed, Trash())
                .undone()
                .gone()
                .map { it.tagged(kept) },
            contains(true),
        )
    }

    @Test
    fun refusesToUndoWithNothingDecided() {
        assertFailsWith<IllegalStateException>("Inventory undid a decision that was never made") {
            Possessions(FakeClock(Random.nextLong()), FakeIds("ń${Random.nextInt()}"))
                .with(Label("Bag ${Random.nextInt()}", Category("Shoes and bags"), ""), Nowhere())
                .undone()
        }
    }

    @Test
    fun countsOwnedThingsInACategory() {
        assertThat(
            "Inventory miscounted the things in a category",
            Possessions(
                FakeClock(Random.nextLong()),
                FakeIds("a${Random.nextInt()}", "b${Random.nextInt()}", "c${Random.nextInt()}"),
            )
                .with(Label("Shirt ${Random.nextInt()}", Category("Çlothes"), ""), Nowhere())
                .with(Label("Phone ${Random.nextInt()}", Category("Electronics"), ""), Nowhere())
                .with(Label("Scarf ${Random.nextInt()}", Category("Çlothes"), ""), Nowhere())
                .count(Category("Çlothes")),
            equalTo(2),
        )
    }

    @Test
    fun suggestsTheMostUsedPlacesFirst() {
        assertThat(
            "Inventory did not suggest the most used place first",
            Possessions(
                FakeClock(Random.nextLong()),
                FakeIds("a${Random.nextInt()}", "b${Random.nextInt()}", "c${Random.nextInt()}"),
            )
                .with(Label("Book ${Random.nextInt()}", Category("Books"), ""), Place("Ǻttic"))
                .with(Label("Book ${Random.nextInt()}", Category("Books"), ""), Place("Shelf"))
                .with(Label("Book ${Random.nextInt()}", Category("Books"), ""), Place("Shelf"))
                .places(),
            contains("Shelf", "Ǻttic"),
        )
    }

    @Test
    fun findsOwnedThingsMatchingAQuery() {
        val tag = "đesk-${UUID.randomUUID()}"
        assertThat(
            "Inventory did not find the thing kept at the asked place",
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag, "other-${Random.nextInt()}"))
                .with(Label("Laptop ${Random.nextInt()}", Category("Electronics"), ""), Place("Désk"))
                .with(Label("Kettle ${Random.nextInt()}", Category("Kitchen"), ""), Place("Kitchen"))
                .owned(AtPlace(Place("Désk")))
                .map { it.tagged(tag) },
            contains(true),
        )
    }

    @Test
    fun hasNothingGoneAtFirst() {
        assertThat(
            "Inventory reported things let go before any decision",
            Possessions(FakeClock(Random.nextLong()), FakeIds("f${Random.nextInt()}"))
                .with(Label("Fork ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .gone(),
            empty(),
        )
    }

    @Test
    fun handsBackAThingByItsTag() {
        val tag = "ħ-${UUID.randomUUID()}"
        assertThat(
            "Inventory did not hand back the thing with the asked tag",
            Possessions(FakeClock(Random.nextLong()), FakeIds("other-${Random.nextInt()}", tag))
                .with(Label("Spoon ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .with(Label("Fork ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .thing(tag)
                .tagged(tag),
            equalTo(true),
        )
    }

    @Test
    fun handsBackAThingThatWasLetGo() {
        val tag = "ĝ-${UUID.randomUUID()}"
        assertThat(
            "Inventory did not hand back a thing that was let go",
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag))
                .with(Label("Cup ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .decided(tag, Trash())
                .thing(tag)
                .owned(),
            equalTo(false),
        )
    }

    @Test
    fun refusesToHandBackAnUnknownTag() {
        assertFailsWith<NoSuchElementException>("Inventory handed back a thing it does not hold") {
            Possessions(FakeClock(Random.nextLong()), FakeIds("k${Random.nextInt()}"))
                .with(Label("Bowl ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .thing("ŭnknown-${UUID.randomUUID()}")
        }
    }

    @Test
    fun handsBackTheLatestAddedThing() {
        val tag = "ł-${UUID.randomUUID()}"
        assertThat(
            "Inventory did not hand back the thing added last",
            Possessions(FakeClock(Random.nextLong()), FakeIds("first-${Random.nextInt()}", tag))
                .with(Label("Plate ${Random.nextInt()}", Category("Kitchen"), ""), Place("Ćupboard"))
                .with(Label("Glass ${Random.nextInt()}", Category("Kitchen"), ""), Place("Ćupboard"))
                .latest()
                .tagged(tag),
            equalTo(true),
        )
    }

    @Test
    fun hasNoLatestThingWhenEmpty() {
        assertFailsWith<NoSuchElementException>("Inventory handed back a latest thing while empty") {
            Possessions(FakeClock(Random.nextLong()), FakeIds("e${Random.nextInt()}")).latest()
        }
    }

    @Test
    fun showsTheNewNameAfterAnEdit() {
        val tag = "é-${UUID.randomUUID()}"
        val name = "Ŋew name ${UUID.randomUUID()}"
        assertThat(
            "Inventory did not show the edited name",
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag))
                .with(Label("Old name ${Random.nextInt()}", Category("Other"), ""), Nowhere())
                .revised(tag, Label(name, Category("Other"), ""), Nowhere())
                .thing(tag)
                .print(FakeCard())
                .text("name"),
            equalTo(name),
        )
    }

    @Test
    fun rejectsAnEditWithABlankName() {
        val tag = "ƀ-${UUID.randomUUID()}"
        assertFailsWith<IllegalArgumentException>("Inventory accepted an edit with a blank name") {
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag))
                .with(Label("Named ${Random.nextInt()}", Category("Other"), ""), Nowhere())
                .revised(tag, Label("  ", Category("Other"), ""), Nowhere())
        }
    }

    @Test
    fun keepsAnEditWhenTheLastDecisionIsUndone() {
        val tag = "ǩ-${UUID.randomUUID()}"
        val name = "Ŕenamed ${UUID.randomUUID()}"
        assertThat(
            "Undo took back an edit instead of only the decision",
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag))
                .with(Label("Before ${Random.nextInt()}", Category("Tools"), ""), Nowhere())
                .decided(tag, Keep())
                .revised(tag, Label(name, Category("Tools"), ""), Nowhere())
                .undone()
                .thing(tag)
                .print(FakeCard())
                .text("name"),
            equalTo(name),
        )
    }

    @Test
    fun putsThingsNeverReviewedFirstInTheReviewQueue() {
        val fresh = "ƒresh-${UUID.randomUUID()}"
        val seen = "šeen-${UUID.randomUUID()}"
        assertThat(
            "Review queue did not start with the thing never reviewed",
            Possessions(FakeClock(Random.nextLong()), FakeIds(seen, fresh))
                .with(Label("Seen ${Random.nextInt()}", Category("Other"), ""), Nowhere())
                .with(Label("Fresh ${Random.nextInt()}", Category("Other"), ""), Nowhere())
                .decided(seen, Keep())
                .due(Everything())
                .map { it.tagged(fresh) },
            contains(true, false),
        )
    }

    @Test
    fun putsTheLongestUnreviewedThingFirstAmongReviewedOnes() {
        val old = "ŏld-${UUID.randomUUID()}"
        val recent = "ŕecent-${UUID.randomUUID()}"
        val moment = Random.nextLong(0, 1_000_000)
        assertThat(
            "Review queue did not start with the thing reviewed longest ago",
            Possessions(
                listOf(
                    Belonging(
                        recent,
                        Label("Recent ${Random.nextInt()}", Category("Other"), ""),
                        Nowhere(),
                        Story(Added(moment)).with(Kept(moment + 9)),
                    ),
                    Belonging(
                        old,
                        Label("Old ${Random.nextInt()}", Category("Other"), ""),
                        Nowhere(),
                        Story(Added(moment)).with(Kept(moment + 1)),
                    ),
                ),
                emptyList(),
                FakeClock(Random.nextLong()),
                FakeIds("x${Random.nextInt()}"),
            )
                .due(Everything())
                .map { it.tagged(old) },
            contains(true, false),
        )
    }

    @Test
    fun leavesThingsOutsideTheQueryOutOfTheReviewQueue() {
        assertThat(
            "Review queue held a thing from another category",
            Possessions(FakeClock(Random.nextLong()), FakeIds("a${Random.nextInt()}", "b${Random.nextInt()}"))
                .with(Label("Shirt ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
                .with(Label("Pan ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .due(InCategory(Category("Kitchen")))
                .size,
            equalTo(1),
        )
    }

    @Test
    fun countsWhatWasOwnedAtEachMoment() {
        val moment = Random.nextLong(0, 1_000_000)
        assertThat(
            "Inventory miscounted what was owned over time",
            Possessions(
                listOf(
                    Belonging(
                        "a${Random.nextInt()}",
                        Label("A", Category("Other"), ""),
                        Nowhere(),
                        Story(Added(moment)).with(Trashed(moment + 20)),
                    ),
                    Belonging(
                        "b${Random.nextInt()}",
                        Label("B", Category("Other"), ""),
                        Nowhere(),
                        Story(Added(moment + 10)),
                    ),
                ),
                emptyList(),
                FakeClock(Random.nextLong()),
                FakeIds("x${Random.nextInt()}"),
            )
                .counts(listOf(moment - 1, moment, moment + 10, moment + 20)),
            contains(0, 1, 2, 1),
        )
    }

    @Test
    fun knowsWhenTheFirstThingWasAdded() {
        val moment = Random.nextLong(0, 1_000_000)
        assertThat(
            "Inventory did not know when the first thing was added",
            Possessions(
                listOf(
                    Belonging(
                        "late${Random.nextInt()}",
                        Label("Late", Category("Other"), ""),
                        Nowhere(),
                        Story(Added(moment + 50)),
                    ),
                    Belonging(
                        "early${Random.nextInt()}",
                        Label("Early", Category("Other"), ""),
                        Nowhere(),
                        Story(Added(moment)),
                    ),
                ),
                emptyList(),
                FakeClock(Random.nextLong()),
                FakeIds("x${Random.nextInt()}"),
            )
                .began(),
            equalTo(moment),
        )
    }

    @Test
    fun hasNoBeginningWhenEmpty() {
        assertFailsWith<NoSuchElementException>("Inventory claimed a beginning while empty") {
            Possessions(FakeClock(Random.nextLong()), FakeIds("e${Random.nextInt()}")).began()
        }
    }

    @Test
    fun movesThingsToARenamedCategory() {
        assertThat(
            "Inventory did not move things into the renamed category",
            Possessions(FakeClock(Random.nextLong()), FakeIds("a${Random.nextInt()}", "b${Random.nextInt()}"))
                .with(Label("Pot ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .with(Label("Pan ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .recategorised(Category("Kitchen"), Category("Ćooking"))
                .count(Category("Ćooking")),
            equalTo(2),
        )
    }

    @Test
    fun leavesOtherCategoriesAloneWhenRecategorising() {
        assertThat(
            "Inventory moved a thing from a category it was not asked to move",
            Possessions(FakeClock(Random.nextLong()), FakeIds("a${Random.nextInt()}", "b${Random.nextInt()}"))
                .with(Label("Pot ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .with(Label("Shirt ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
                .recategorised(Category("Kitchen"), Category("Other"))
                .count(Category("Clothes")),
            equalTo(1),
        )
    }

    @Test
    fun notesWhenAThingWasEdited() {
        val tag = "ñ-${UUID.randomUUID()}"
        val moment = Random.nextLong()
        assertThat(
            "Inventory did not note when the thing was edited",
            Possessions(FakeClock(moment), FakeIds(tag))
                .with(Label("Kettle ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .revised(tag, Label("Teapot ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
                .thing(tag)
                .chapters(FakeCard())
                .last()
                .text("edited"),
            equalTo(moment.toString()),
        )
    }
}
