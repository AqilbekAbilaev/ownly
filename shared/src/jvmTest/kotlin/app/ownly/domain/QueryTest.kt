package app.ownly.domain

import kotlin.random.Random
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.equalTo

/**
 * Checks that each browsing query admits exactly the things it should.
 */
class QueryTest {

    @Test
    fun everythingAdmitsAnyThing() {
        assertThat(
            "Everything turned a thing away",
            Everything().admits(
                Belonging(
                    "t${Random.nextInt()}",
                    Label("Any ${Random.nextInt()}", Category("Other"), ""),
                    Nowhere(),
                    Story(Added(Random.nextLong())),
                ),
            ),
            equalTo(true),
        )
    }

    @Test
    fun inCategoryAdmitsThingsOfThatCategory() {
        assertThat(
            "Category query turned away a thing of its category",
            InCategory(Category("Bööks")).admits(
                Belonging(
                    "t${Random.nextInt()}",
                    Label("Novel ${Random.nextInt()}", Category("Bööks"), ""),
                    Nowhere(),
                    Story(Added(Random.nextLong())),
                ),
            ),
            equalTo(true),
        )
    }

    @Test
    fun mentioningSearchesTheName() {
        assertThat(
            "Search did not find a word in the name",
            Mentioning("HABITS").admits(
                Belonging(
                    "t${Random.nextInt()}",
                    Label("Atomic Habits", Category("Books"), ""),
                    Nowhere(),
                    Story(Added(Random.nextLong())),
                ),
            ),
            equalTo(true),
        )
    }

    @Test
    fun mentioningSearchesThePlace() {
        assertThat(
            "Search did not find a word in the place",
            Mentioning("desk").admits(
                Belonging(
                    "t${Random.nextInt()}",
                    Label("Lamp ${Random.nextInt()}", Category("Furniture"), ""),
                    Place("Désk drawer desk"),
                    Story(Added(Random.nextLong())),
                ),
            ),
            equalTo(true),
        )
    }

    @Test
    fun bothNeedsEveryPartToAgree() {
        assertThat(
            "Combined query admitted a thing that failed one part",
            Both(InCategory(Category("Clothes")), AtPlace(Place("Attic"))).admits(
                Belonging(
                    "t${Random.nextInt()}",
                    Label("Shirt ${Random.nextInt()}", Category("Clothes"), ""),
                    Place("Wardrobe"),
                    Story(Added(Random.nextLong())),
                ),
            ),
            equalTo(false),
        )
    }
}
