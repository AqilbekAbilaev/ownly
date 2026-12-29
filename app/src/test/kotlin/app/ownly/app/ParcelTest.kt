package app.ownly.app

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlin.io.path.createTempDirectory
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.equalTo

/**
 * Checks that one zip carries every text and photo to another phone.
 */
class ParcelTest {

    @Test
    fun carriesTheCategories() {
        val text = "Çamping ${UUID.randomUUID()}\nOther"
        val out = ByteArrayOutputStream()
        Parcel(createTempDirectory().toFile()).write(out, mapOf("events.csv" to "é${Random.nextInt()}", "categories.txt" to text))
        assertThat(
            "Parcel did not carry the categories",
            Parcel(createTempDirectory().toFile()).read(ByteArrayInputStream(out.toByteArray()))["categories.txt"],
            equalTo(text),
        )
    }

    @Test
    fun carriesThePhotos() {
        val name = "${UUID.randomUUID()}.jpg"
        val bytes = Random.nextBytes(Random.nextInt(1, 9000))
        val source = createTempDirectory().toFile()
        val target = createTempDirectory().toFile()
        source.resolve("photos").mkdirs()
        source.resolve("photos/$name").writeBytes(bytes)
        val out = ByteArrayOutputStream()
        Parcel(source).write(out, mapOf("events.csv" to "ü${Random.nextInt()}"))
        Parcel(target).read(ByteArrayInputStream(out.toByteArray()))
        assertThat("Parcel did not carry the photo", target.resolve("photos/$name").readBytes(), equalTo(bytes))
    }

    @Test
    fun rejectsAZipWithoutEvents() {
        val out = ByteArrayOutputStream()
        Parcel(createTempDirectory().toFile()).write(out, mapOf("categories.txt" to "Bøoks ${Random.nextInt()}"))
        assertThat(
            "Parcel did not explain that the events are missing",
            assertFailsWith<IllegalArgumentException> {
                Parcel(createTempDirectory().toFile()).read(ByteArrayInputStream(out.toByteArray()))
            }.message,
            containsString("events.csv"),
        )
    }
}
