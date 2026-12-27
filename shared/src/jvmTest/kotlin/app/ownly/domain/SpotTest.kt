package app.ownly.domain

import java.util.UUID
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.empty
import org.hamcrest.Matchers.equalTo

/**
 * Checks that places match, search and rank correctly.
 */
class SpotTest {

    @Test
    fun coversTheSamePlaceDespiteSpaces() {
        assertThat(
            "Place did not match the same place written with spaces",
            Place(" Bédroom wardrobe ").covers(Place("Bédroom wardrobe")),
            equalTo(true),
        )
    }

    @Test
    fun doesNotCoverAnotherPlace() {
        assertThat(
            "Place matched a different place",
            Place("Desk").covers(Place("Désk-${UUID.randomUUID()}")),
            equalTo(false),
        )
    }

    @Test
    fun nowhereCoversNothing() {
        assertThat(
            "Nowhere matched a real place",
            Nowhere().covers(Place("Attic")),
            equalTo(false),
        )
    }

    @Test
    fun aBlankPlaceAddsNoSuggestion() {
        assertThat(
            "A blank place was suggested",
            Place("  \t ").lodged(Places()).list(),
            empty(),
        )
    }

    @Test
    fun breaksTiesBetweenPlacesAlphabetically() {
        assertThat(
            "Places with equal use were not listed A to Z",
            Places().with("Shelf").with("Attic").with("Desk").list(),
            contains("Attic", "Desk", "Shelf"),
        )
    }

    @Test
    fun mentionsWordsInThePlace() {
        assertThat(
            "Place did not find a word in its name",
            Place("Hallway WARDROBE").mentions("wardrobe"),
            equalTo(true),
        )
    }
}
