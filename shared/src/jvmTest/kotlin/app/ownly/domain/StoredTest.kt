package app.ownly.domain

import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.equalTo

/**
 * Checks that a stored inventory behaves exactly like the inventory it wraps, while telling its ledger every change.
 */
class StoredTest {

    @Test
    fun countsLikeTheInventoryItWraps() {
        assertThat(
            "Stored inventory miscounted the thing that was added",
            Stored(Possessions(FakeClock(Random.nextLong()), FakeIds("t${Random.nextInt()}")), FakeLedger())
                .with(Label("Scarf ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
                .count(),
            equalTo(1),
        )
    }

    @Test
    fun tellsTheLedgerAboutAnAddedThing() {
        val tag = "ä-${UUID.randomUUID()}"
        val ledger = FakeLedger()
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), ledger)
            .with(Label("Kettle ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
        assertThat(
            "Stored inventory did not tell its ledger about the added thing",
            ledger.lines(),
            contains("admit $tag"),
        )
    }

    @Test
    fun tellsTheLedgerAboutADecision() {
        val tag = "đ-${UUID.randomUUID()}"
        val ledger = FakeLedger()
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), ledger)
            .with(Label("Chair ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
            .decided(tag, Trash())
        assertThat(
            "Stored inventory did not tell its ledger about the decision",
            ledger.lines(),
            contains("admit $tag", "record $tag"),
        )
    }

    @Test
    fun tellsTheLedgerToEraseOnUndo() {
        val tag = "ŭ-${UUID.randomUUID()}"
        val ledger = FakeLedger()
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), ledger)
            .with(Label("Rug ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
            .decided(tag, Keep())
            .undone()
        assertThat(
            "Stored inventory did not tell its ledger to erase the undone decision",
            ledger.lines(),
            contains("admit $tag", "record $tag", "erase"),
        )
    }

    @Test
    fun rejectsABlankName() {
        assertFailsWith<IllegalArgumentException>("Stored inventory accepted a thing with a blank name") {
            Stored(Possessions(FakeClock(Random.nextLong()), FakeIds("b${Random.nextInt()}")), FakeLedger())
                .with(Label(" \t", Category("Other"), ""), Nowhere())
        }
    }

    @Test
    fun handsBackAThingByItsTag() {
        val tag = "ŝ-${UUID.randomUUID()}"
        assertThat(
            "Stored inventory did not hand back the thing with the asked tag",
            Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), FakeLedger())
                .with(Label("Sock ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
                .thing(tag)
                .tagged(tag),
            equalTo(true),
        )
    }

    @Test
    fun tellsTheLedgerAboutAnEdit() {
        val tag = "ę-${UUID.randomUUID()}"
        val ledger = FakeLedger()
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), ledger)
            .with(Label("Desk ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
            .revised(tag, Label("Standing desk ${Random.nextInt()}", Category("Furniture"), ""), Place("Office"))
        assertThat(
            "Stored inventory did not tell its ledger about the edit",
            ledger.lines(),
            contains("admit $tag", "revise $tag"),
        )
    }

    @Test
    fun tellsTheLedgerAboutEachRecategorisedThing() {
        val first = "ŀ-${UUID.randomUUID()}"
        val second = "ŉ-${UUID.randomUUID()}"
        val ledger = FakeLedger()
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(first, second)), ledger)
            .with(Label("Spoon ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
            .with(Label("Fork ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
            .recategorised(Category("Kitchen"), Category("Cutlery"))
        assertThat(
            "Stored inventory did not tell its ledger about every moved thing",
            ledger.lines(),
            contains("admit $first", "admit $second", "revise $first", "revise $second"),
        )
    }
}
