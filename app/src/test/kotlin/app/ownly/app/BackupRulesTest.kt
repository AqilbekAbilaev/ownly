package app.ownly.app

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.hasItem
import org.w3c.dom.Element

/**
 * Checks that Android's own backup covers the database without the photos that would push it over the limit.
 */
class BackupRulesTest {

    @Test
    fun leavesPhotosOutOfTheCloudBackup() {
        assertThat(
            "Cloud backup did not leave the photos out",
            Rules("dataExtractionRules").excluded("cloud-backup"),
            hasItem("file:photos/"),
        )
    }

    @Test
    fun leavesPhotosOutOfTheBackupOnOlderPhones() {
        assertThat(
            "Backup on older phones did not leave the photos out",
            Rules("fullBackupContent").excluded("full-backup-content"),
            hasItem("file:photos/"),
        )
    }

    @Test
    fun keepsPhotosWhenCopyingToAnotherPhone() {
        assertThat(
            "Copying to another phone did not keep the photos",
            Rules("dataExtractionRules").excluded("device-transfer").size,
            equalTo(0),
        )
    }
}

/**
 * The backup rules that the app's manifest names in one of its attributes.
 */
private class Rules(private val attribute: String) {
    fun excluded(section: String): List<String> = elements(
        File("src/main/res/xml/${named().removePrefix("@xml/")}.xml"),
        section,
    ).flatMap { part ->
        part.getElementsByTagName("exclude").let { list -> (0 until list.length).map { list.item(it) as Element } }
    }.map { "${it.getAttribute("domain")}:${it.getAttribute("path")}" }
    private fun named(): String = elements(File("src/main/AndroidManifest.xml"), "application")
        .first()
        .getAttribute("android:$attribute")
    private fun elements(file: File, tag: String): List<Element> =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getElementsByTagName(tag)
            .let { list -> (0 until list.length).map { list.item(it) as Element } }
}
