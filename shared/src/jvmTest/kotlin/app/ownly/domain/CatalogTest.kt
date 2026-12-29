package app.ownly.domain

import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.equalTo

/**
 * Checks that the list of categories grows, renames and shrinks by its rules.
 */
class CatalogTest {

    @Test
    fun addsANewCategoryBeforeOther() {
        val name = "Ćameras ${UUID.randomUUID()}"
        assertThat(
            "Catalog did not add the new category before Other",
            Categories(listOf("Clothes", "Other")).with(name).names(),
            contains("Clothes", name, "Other"),
        )
    }

    @Test
    fun readsItselfBackFromText() {
        val name = "Gården ${UUID.randomUUID()}"
        assertThat(
            "Catalog did not come back from its own text",
            Categories(Categories(listOf("Tools", name, "Other")).text()).names(),
            contains("Tools", name, "Other"),
        )
    }

    @Test
    fun endsWithOtherWhenTheTextLeavesItOut() {
        val name = "Pläntš ${UUID.randomUUID()}"
        assertThat(
            "Catalog read from text did not end with Other",
            Categories("\r\n$name\r\n\n").names(),
            contains(name, "Other"),
        )
    }

    @Test
    fun rejectsARepeatedNameIgnoringCase() {
        assertFailsWith<IllegalArgumentException>("Catalog accepted a category it already has") {
            Categories(listOf("Bööks", "Other")).with("  bÖÖKS ")
        }
    }

    @Test
    fun rejectsABlankName() {
        assertFailsWith<IllegalArgumentException>("Catalog accepted a blank category") {
            Categories(listOf("Other")).with(" \t")
        }
    }

    @Test
    fun renamesACategoryInPlace() {
        assertThat(
            "Catalog did not rename the category where it stood",
            Categories(listOf("Clothes", "Kitchen", "Other"))
                .renamed("Kitchen", "Cooking ${Random.nextInt()}")
                .names()
                .indexOfFirst { it.startsWith("Cooking") },
            equalTo(1),
        )
    }

    @Test
    fun refusesToRenameOther() {
        assertFailsWith<IllegalArgumentException>("Catalog renamed Other") {
            Categories(listOf("Clothes", "Other")).renamed("Other", "Misc ${Random.nextInt()}")
        }
    }

    @Test
    fun removesACategory() {
        assertThat(
            "Catalog kept a removed category",
            Categories(listOf("Clothes", "Tools", "Other")).without("Tools").names(),
            contains("Clothes", "Other"),
        )
    }

    @Test
    fun refusesToRemoveOther() {
        assertFailsWith<IllegalArgumentException>("Catalog removed Other") {
            Categories(listOf("Clothes", "Other")).without("Other")
        }
    }
}
