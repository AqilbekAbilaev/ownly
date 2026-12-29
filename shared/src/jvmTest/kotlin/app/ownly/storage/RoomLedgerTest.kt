package app.ownly.storage

import app.ownly.domain.Amount
import app.ownly.domain.Category
import app.ownly.domain.Donate
import app.ownly.domain.Everything
import app.ownly.domain.FakeCard
import app.ownly.domain.FakeClock
import app.ownly.domain.FakeIds
import app.ownly.domain.Keep
import app.ownly.domain.NoPrice
import app.ownly.domain.Label
import app.ownly.domain.Nowhere
import app.ownly.domain.Photos
import app.ownly.domain.Place
import app.ownly.domain.Possessions
import app.ownly.domain.Sell
import app.ownly.domain.Stored
import app.ownly.domain.Trash
import java.util.UUID
import kotlin.io.path.createTempDirectory
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.empty
import org.hamcrest.Matchers.equalTo

/**
 * Checks that an inventory written to a database file comes back the same after the file is reopened.
 */
class RoomLedgerTest {

    @Test
    fun startsEmptyForANewFile() {
        assertThat(
            "A new database file held things",
            RoomLedger(FileVault(createTempDirectory().resolve("ownly.db")).open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("n${Random.nextInt()}"))
                .count(),
            equalTo(0),
        )
    }

    @Test
    fun restoresTheNameOfAStoredThing() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val name = "Wøol coat ${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds("t${Random.nextInt()}")), RoomLedger(vault.open()))
            .with(Label(name, Category("Clothes"), ""), Nowhere())
        assertThat(
            "The stored name did not come back after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .owned(Everything())
                .map { it.print(FakeCard()).text("name") },
            contains(name),
        )
    }

    @Test
    fun restoresThePlaceOfAStoredThing() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds("t${Random.nextInt()}")), RoomLedger(vault.open()))
            .with(Label("Drill ${Random.nextInt()}", Category("Tools"), ""), Place("Gåráge"))
        assertThat(
            "The stored place did not come back after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .places(),
            contains("Gåráge"),
        )
    }

    @Test
    fun restoresADonatedThingAsGone() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ð-${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Hoodie ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
            .decided(tag, Donate())
        assertThat(
            "A donated thing came back as owned after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .count(),
            equalTo(0),
        )
    }

    @Test
    fun keepsAKeptThingOwned() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ķ-${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Lamp ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
            .decided(tag, Keep())
        assertThat(
            "A kept thing did not come back as owned after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .count(),
            equalTo(1),
        )
    }

    @Test
    fun restoresTheAmountOfASale() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "š-${UUID.randomUUID()}"
        val amount = Random.nextLong(0, 10_000_000)
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Bike ${Random.nextInt()}", Category("Sports"), ""), Nowhere())
            .decided(tag, Sell(Amount(amount)))
        assertThat(
            "The sale amount did not come back after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .gone()
                .map { it.print(FakeCard()).text("amount") },
            contains(amount.toString()),
        )
    }

    @Test
    fun forgetsAnUndoneDecision() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ü-${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Jeans ${Random.nextInt()}", Category("Clothes"), ""), Nowhere())
            .decided(tag, Trash())
            .undone()
        assertThat(
            "An undone decision came back after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .gone(),
            empty(),
        )
    }

    @Test
    fun canStillUndoAfterReopening() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ŕ-${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Mug ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
            .decided(tag, Donate())
        assertThat(
            "The last decision could not be undone after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .undone()
                .count(),
            equalTo(1),
        )
    }

    @Test
    fun refusesADecisionForAThingNeverAdded() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        runBlocking {
            withTimeout(5.seconds) {
                vault.open().events().insert(
                    EventRow(
                        0,
                        "ø-${UUID.randomUUID()}",
                        "donated",
                        Random.nextLong(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                    ),
                )
            }
        }
        assertFailsWith<IllegalStateException>("Ledger rebuilt an inventory around a decision for a missing thing") {
            RoomLedger(vault.open()).inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
        }
    }

    @Test
    fun restoresAnEditedName() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ė-${UUID.randomUUID()}"
        val name = "Ŗenamed ${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Original ${Random.nextInt()}", Category("Books"), ""), Nowhere())
            .revised(tag, Label(name, Category("Books"), ""), Nowhere())
        assertThat(
            "The edited name did not come back after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .thing(tag)
                .print(FakeCard())
                .text("name"),
            equalTo(name),
        )
    }

    @Test
    fun restoresASaleWithoutAPrice() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ň-${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Radio ${Random.nextInt()}", Category("Electronics"), ""), Nowhere())
            .decided(tag, Sell(NoPrice()))
        assertThat(
            "A sale without a price did not come back as sold",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .thing(tag)
                .print(FakeCard())
                .text("status"),
            equalTo("sold"),
        )
    }

    @Test
    fun restoresThePhotoOfAStoredThing() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ƿ-${UUID.randomUUID()}"
        val path = "photos/${UUID.randomUUID()}.jpg"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Camera ${Random.nextInt()}", Category("Electronics"), "", Photos(path)), Nowhere())
        assertThat(
            "The photo did not come back after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .thing(tag)
                .print(FakeCard())
                .text("photo"),
            equalTo(path),
        )
    }

    @Test
    fun restoresEveryPhotoInOrder() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ŵ-${UUID.randomUUID()}"
        val paths = List(Random.nextInt(2, 10)) { "photos/${UUID.randomUUID()}.jpg" }
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Jacket ${Random.nextInt()}", Category("Clothes"), "", Photos(paths)), Nowhere())
        assertThat(
            "The photos did not all come back in order after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .thing(tag)
                .print(FakeCard())
                .text("photos"),
            equalTo(paths.joinToString("\n")),
        )
    }

    @Test
    fun carriesEveryPhotoToAnotherPhone() {
        val source = RoomLedger(FileVault(createTempDirectory().resolve("ownly.db")).open())
        val target = RoomLedger(FileVault(createTempDirectory().resolve("ownly.db")).open())
        val tag = "ž-${UUID.randomUUID()}"
        val paths = List(Random.nextInt(2, 10)) { "photos/${UUID.randomUUID()}.jpg" }
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), source)
            .with(Label("Lamp ${Random.nextInt()}", Category("Furniture"), "", Photos(paths)), Nowhere())
        target.restore(source.dump())
        assertThat(
            "The photos did not all reach the other phone",
            target.inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}")).thing(tag).print(FakeCard()).text("photos"),
            equalTo(paths.joinToString("\n")),
        )
    }

    @Test
    fun restoresAPhotoAddedByAnEdit() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ȝ-${UUID.randomUUID()}"
        val path = "photos/${UUID.randomUUID()}.jpg"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Vase ${Random.nextInt()}", Category("Other"), ""), Nowhere())
            .revised(tag, Label("Vase ${Random.nextInt()}", Category("Other"), "", Photos(path)), Nowhere())
        assertThat(
            "The photo from an edit did not come back after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .thing(tag)
                .print(FakeCard())
                .text("photo"),
            equalTo(path),
        )
    }

    @Test
    fun restoresADumpIntoAnEmptyDatabase() {
        val source = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ď-${UUID.randomUUID()}"
        Stored(
            Possessions(FakeClock(Random.nextLong()), FakeIds(tag, "b${Random.nextInt()}")),
            RoomLedger(source.open()),
        )
            .with(Label("Lamp ${Random.nextInt()}", Category("Furniture"), ""), Place("Desk"))
            .with(Label("Rug ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
            .decided(tag, Donate())
        val target = FileVault(createTempDirectory().resolve("ownly.db"))
        RoomLedger(target.open()).restore(RoomLedger(source.open()).dump())
        assertThat(
            "The restored database did not hold the same owned things",
            RoomLedger(target.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .count(),
            equalTo(1),
        )
    }

    @Test
    fun keepsAwkwardTextThroughADump() {
        val source = FileVault(createTempDirectory().resolve("ownly.db"))
        val name = "Ŝcarf, \"red\"\nwool ${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds("t${Random.nextInt()}")), RoomLedger(source.open()))
            .with(Label(name, Category("Clothes"), "a,b;\"c\""), Nowhere())
        val target = FileVault(createTempDirectory().resolve("ownly.db"))
        RoomLedger(target.open()).restore(RoomLedger(source.open()).dump())
        assertThat(
            "Text with commas, quotes or line breaks did not survive a dump",
            RoomLedger(target.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .owned(Everything())
                .map { it.print(FakeCard()).text("name") },
            contains(name.trim()),
        )
    }

    @Test
    fun replacesWhatWasThereOnRestore() {
        val empty = FileVault(createTempDirectory().resolve("ownly.db"))
        val target = FileVault(createTempDirectory().resolve("ownly.db"))
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds("o${Random.nextInt()}")), RoomLedger(target.open()))
            .with(Label("Old ${Random.nextInt()}", Category("Other"), ""), Nowhere())
        RoomLedger(target.open()).restore(RoomLedger(empty.open()).dump())
        assertThat(
            "Restore kept things that were not in the dump",
            RoomLedger(target.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .count(),
            equalTo(0),
        )
    }

    @Test
    fun rejectsTextThatIsNotADump() {
        assertFailsWith<IllegalArgumentException>("Restore accepted text that is not a dump") {
            RoomLedger(FileVault(createTempDirectory().resolve("ownly.db")).open())
                .restore("ňot a dump ${UUID.randomUUID()}")
        }
    }

    @Test
    fun keepsTheOldDataWhenARestoreFails() {
        val target = FileVault(createTempDirectory().resolve("ownly.db"))
        Stored(Possessions(FakeClock(Random.nextLong()), FakeIds("k${Random.nextInt()}")), RoomLedger(target.open()))
            .with(Label("Kept ${Random.nextInt()}", Category("Other"), ""), Nowhere())
        runCatching {
            RoomLedger(target.open()).restore(
                "tag,kind,moment,name,category,notes,place,amount,photo\n" +
                    "broken-${UUID.randomUUID()},added,ňot-a-number,,,,,,\n",
            )
        }
        assertThat(
            "A failed restore wiped the old data",
            RoomLedger(target.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .count(),
            equalTo(1),
        )
    }

    @Test
    fun restoresTheMomentOfAnEdit() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ē-${UUID.randomUUID()}"
        val moment = Random.nextLong(1, Long.MAX_VALUE)
        Stored(Possessions(FakeClock(moment), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Rug ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
            .revised(tag, Label("Çarpet ${Random.nextInt()}", Category("Furniture"), ""), Nowhere())
        assertThat(
            "The moment of the edit did not come back after reopening",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .thing(tag)
                .chapters(FakeCard())
                .last()
                .text("edited"),
            equalTo(moment.toString()),
        )
    }

    @Test
    fun leavesARenamedCategoryOutOfTheHistory() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ĉ-${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong(1, Long.MAX_VALUE)), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Ladle ${Random.nextInt()}", Category("Kitchen"), ""), Nowhere())
            .recategorised(Category("Kitchen"), Category("Ćooking"))
        assertThat(
            "Renaming a category was not left out of the history",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .thing(tag)
                .chapters(FakeCard())
                .size,
            equalTo(1),
        )
    }

    @Test
    fun keepsAnEditWhenTheDecisionBeforeItIsUndone() {
        val vault = FileVault(createTempDirectory().resolve("ownly.db"))
        val tag = "ů-${UUID.randomUUID()}"
        val name = "Ķept name ${UUID.randomUUID()}"
        Stored(Possessions(FakeClock(Random.nextLong(1, Long.MAX_VALUE)), FakeIds(tag)), RoomLedger(vault.open()))
            .with(Label("Old name ${Random.nextInt()}", Category("Other"), ""), Nowhere())
            .decided(tag, Keep())
            .revised(tag, Label(name, Category("Other"), ""), Nowhere())
            .undone()
        assertThat(
            "The edit did not survive undoing the decision before it",
            RoomLedger(vault.open())
                .inventory(FakeClock(Random.nextLong()), FakeIds("x${Random.nextInt()}"))
                .thing(tag)
                .print(FakeCard())
                .text("name"),
            equalTo(name),
        )
    }
}
