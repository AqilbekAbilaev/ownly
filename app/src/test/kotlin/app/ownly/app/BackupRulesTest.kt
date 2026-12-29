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
    fun copiesPhotosOnlyStraightToAnotherPhoneOnAndroidNine() {
        assertThat(
            "Android 9 did not limit the photos to copying straight to another phone",
            Rules("fullBackupContent", "xml-v28").included("full-backup-content"),
            hasItem("file:photos/:deviceToDeviceTransfer"),
        )
    }

    @Test
    fun backsUpTheDatabaseOnAndroidNine() {
        assertThat(
            "Android 9 did not back up the database without conditions",
            Rules("fullBackupContent", "xml-v28").included("full-backup-content"),
            hasItem("database:.:"),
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
private class Rules(private val attribute: String, private val folder: String) {
    constructor(attribute: String) : this(attribute, "xml")
    fun excluded(section: String): List<String> = entries(section, "exclude")
        .map { "${it.getAttribute("domain")}:${it.getAttribute("path")}" }
    fun included(section: String): List<String> = entries(section, "include")
        .map { "${it.getAttribute("domain")}:${it.getAttribute("path")}:${it.getAttribute("requireFlags")}" }
    private fun entries(section: String, tag: String): List<Element> = elements(
        File("src/main/res/$folder/${named().removePrefix("@xml/")}.xml"),
        section,
    ).flatMap { part -> part.getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } } }
    private fun named(): String = elements(File("src/main/AndroidManifest.xml"), "application")
        .first()
        .getAttribute("android:$attribute")
    private fun elements(file: File, tag: String): List<Element> =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getElementsByTagName(tag)
            .let { list -> (0 until list.length).map { list.item(it) as Element } }
}
