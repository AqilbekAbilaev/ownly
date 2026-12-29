package app.ownly.app

import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.equalTo

/**
 * Checks that the photos of one thing are added, removed and put in order by their rules.
 */
class ReelTest {

    @Test
    fun addsPhotosAfterTheOnesItHas() {
        val first = "photos/ä-${UUID.randomUUID()}.jpg"
        val second = "photos/ß-${UUID.randomUUID()}.jpg"
        assertThat("Reel did not add the photo at the end", Reel(listOf(first)).with(listOf(second)).paths(), contains(first, second))
    }

    @Test
    fun keepsNoMoreThanTenPhotos() {
        assertThat(
            "Reel did not stop at ten photos",
            Reel(List(Random.nextInt(1, 10)) { "a$it-${UUID.randomUUID()}" }).with(List(Random.nextInt(10, 30)) { "b$it" }).paths().size,
            equalTo(10),
        )
    }

    @Test
    fun tellsHowManyPhotosStillFit() {
        val count = Random.nextInt(0, 10)
        assertThat("Reel did not count the free places", Reel(List(count) { "ø$it" }).room(), equalTo(10 - count))
    }

    @Test
    fun removesAPhoto() {
        val path = "photos/ķ-${UUID.randomUUID()}.jpg"
        assertThat("Reel kept a removed photo", Reel(listOf("å", path, "ü")).without(path).paths(), contains("å", "ü"))
    }

    @Test
    fun movesTheMainPhotoToTheFront() {
        val path = "photos/ł-${UUID.randomUUID()}.jpg"
        assertThat("Reel did not put the main photo first", Reel(listOf("é", "î", path)).led(path).paths(), contains(path, "é", "î"))
    }
}
