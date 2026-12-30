package app.ownly.domain

import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.emptyString
import org.hamcrest.Matchers.equalTo

/**
 * Checks that a label trims, searches and categorises correctly.
 */
class LabelTest {

    @Test
    fun trimsTheNameItPrints() {
        assertThat(
            "Label did not trim its name",
            Label("  Grày hoodie \t", Category("Clothes"), "").print(FakeCard()).text("name"),
            equalTo("Grày hoodie"),
        )
    }

    @Test
    fun isBlankWithOnlySpaces() {
        assertThat(
            "Label did not see that its name was blank",
            Label(" \n\t ", Category("Clothes"), "").blank(),
            equalTo(true),
        )
    }

    @Test
    fun mentionsWordsInItsNotesIgnoringCase() {
        assertThat(
            "Label did not find a word from its notes",
            Label("Coat ${Random.nextInt()}", Category("Clothes"), "Bought in ISTANBUL, size M").mentions("istanbul"),
            equalTo(true),
        )
    }

    @Test
    fun doesNotMentionAbsentWords() {
        assertThat(
            "Label claimed a word it does not contain",
            Label("Mug ${Random.nextInt()}", Category("Kitchen"), "blue").mentions("ŕed-${UUID.randomUUID()}"),
            equalTo(false),
        )
    }

    @Test
    fun belongsToItsCategory() {
        assertThat(
            "Label did not belong to its own category",
            Label("Pan ${Random.nextInt()}", Category("Kïtchen"), "").under(Category("Kïtchen")),
            equalTo(true),
        )
    }

    @Test
    fun doesNotBelongToAnotherCategory() {
        assertThat(
            "Label belonged to a category it is not in",
            Label("Pan ${Random.nextInt()}", Category("Kitchen"), "").under(Category("Bööks")),
            equalTo(false),
        )
    }

    @Test
    fun printsItsPhoto() {
        val path = "photos/ƥhoto-${UUID.randomUUID()}.jpg"
        assertThat(
            "Label did not print the path of its photo",
            Label("Coat ${Random.nextInt()}", Category("Clothes"), "", Photos(path)).print(FakeCard()).text("photo"),
            equalTo(path),
        )
    }

    @Test
    fun printsTheFirstPhotoAsTheMainOne() {
        val path = "photos/måin-${UUID.randomUUID()}.jpg"
        assertThat(
            "Label did not print its first photo as the main one",
            Label("Tent ${Random.nextInt()}", Category("Tools"), "", Photos(listOf(path, "photos/${UUID.randomUUID()}.jpg")))
                .print(FakeCard())
                .text("photo"),
            equalTo(path),
        )
    }

    @Test
    fun printsEveryPhotoOnItsOwnLine() {
        val paths = List(Random.nextInt(2, 10)) { "photos/ñ-${UUID.randomUUID()}.jpg" }
        assertThat(
            "Label did not print every photo",
            Label("Bag ${Random.nextInt()}", Category("Clothes"), "", Photos(paths)).print(FakeCard()).text("photos"),
            equalTo(paths.joinToString("\n")),
        )
    }

    @Test
    fun printsNothingWithoutAPhoto() {
        assertThat(
            "Label without a photo printed one",
            Label("Hat ${Random.nextInt()}", Category("Clothes"), "", NoPhoto()).print(FakeCard()).text("photo"),
            emptyString(),
        )
    }

    @Test
    fun movesToAnotherCategory() {
        assertThat(
            "Label did not print its new category after moving",
            Label("Pan ${Random.nextInt()}", Category("Kitchen"), "")
                .moved(Category("Çooking"))
                .print(FakeCard())
                .text("category"),
            equalTo("Çooking"),
        )
    }
}
