package app.ownly.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.random.Random
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.closeTo
import org.hamcrest.Matchers.equalTo

/**
 * Checks that a photo is enlarged and moved without ever leaving the window.
 */
class LensTest {

    @Test
    fun neverShrinksAPhotoBelowTheWindow() {
        assertThat(
            "Lens made the photo smaller than the window",
            Lens(Size(1080f, 2400f), Size(1537f, 2049f)).moved(Random.nextDouble(0.1, 0.9).toFloat(), Offset.Zero, Offset.Zero).scale(),
            equalTo(1f),
        )
    }

    @Test
    fun stopsEnlargingAtFiveTimes() {
        assertThat(
            "Lens enlarged the photo without a limit",
            Lens(Size(1080f, 2400f), Size(2049f, 1537f)).moved(Random.nextInt(6, 90).toFloat(), Offset.Zero, Offset.Zero).scale(),
            equalTo(5f),
        )
    }

    @Test
    fun keepsThePointUnderTheFingersInPlace() {
        val spot = Random.nextInt(-400, 400).toFloat()
        assertThat(
            "Lens moved the point under the fingers",
            Lens(Size(1080f, 1440f), Size(1536f, 2048f)).moved(3f, Offset(spot, 0f), Offset.Zero).shift().x.toDouble(),
            closeTo(spot * -2.0, 0.01),
        )
    }

    @Test
    fun stopsAtTheEdgeOfAnEnlargedPhoto() {
        assertThat(
            "Lens moved the photo past its own edge",
            Lens(Size(1000f, 1000f), Size(500f, 500f)).moved(2f, Offset.Zero, Offset(Random.nextInt(600, 9000).toFloat(), 0f)).shift().x,
            equalTo(500f),
        )
    }

    @Test
    fun holdsAPhotoStillWhereItIsSmallerThanTheWindow() {
        assertThat(
            "Lens moved a flat photo up or down inside a tall window",
            Lens(Size(1000f, 3000f), Size(2000f, 1000f)).moved(2f, Offset.Zero, Offset(0f, Random.nextInt(10, 900).toFloat())).shift().y,
            equalTo(0f),
        )
    }

    @Test
    fun returnsAnEnlargedPhotoToItsFullView() {
        val spot = Offset(Random.nextInt(-300, 300).toFloat(), Random.nextInt(-300, 300).toFloat())
        assertThat(
            "Lens did not return to the full view on the second toggle",
            Lens(Size(1080f, 2400f), Size(1537f, 2049f)).toggled(spot).toggled(spot).scale(),
            equalTo(1f),
        )
    }
}
