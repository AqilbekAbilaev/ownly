package app.ownly.storage

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.nio.file.Path

/**
 * A database file in a temporary directory, opened fresh each time it is asked for.
 */
class FileVault(private val path: Path) {
    fun open(): Vault = Room.databaseBuilder<Vault>(name = path.toString()).setDriver(BundledSQLiteDriver()).build()
}
