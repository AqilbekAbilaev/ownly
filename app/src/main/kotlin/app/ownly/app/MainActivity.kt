package app.ownly.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.ownly.domain.Clock
import app.ownly.domain.Ids
import app.ownly.domain.Stored
import app.ownly.storage.RoomLedger
import app.ownly.storage.Vault
import java.util.UUID
import kotlinx.coroutines.Dispatchers

/**
 * The single window of the app, which opens the database and shows the screens.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        enableEdgeToEdge()
        val session = Session(lifecycleScope, Dispatchers.IO.limitedParallelism(1)) {
            val ledger = RoomLedger(
                Room.databaseBuilder<Vault>(
                    applicationContext,
                    getDatabasePath("ownly.db").also { it.parentFile?.mkdirs() }.absolutePath,
                )
                    .setDriver(BundledSQLiteDriver())
                    .build(),
            )
            Stored(ledger.inventory(SystemClock(), RandomIds()), ledger)
        }
        val album = Album(applicationContext)
        setContent {
            OwnlyTheme {
                Surface(Modifier.fillMaxSize()) {
                    Ownly(session, album)
                }
            }
        }
    }
}

@Composable
fun Ownly(session: Session, album: Album) {
    val inventory by session.inventory().collectAsStateWithLifecycle()
    val problem by session.problem().collectAsStateWithLifecycle()
    var route by remember { mutableStateOf("things") }
    var tag by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
        when (route) {
            "add" -> {
                BackHandler { route = "things" }
                AddScreen("New item", Face(), album, true, inventory.places(), { label, spot -> session.add(label, spot) }, { route = "things" })
            }
            "detail" -> {
                BackHandler { route = "things" }
                DetailScreen(
                    inventory.thing(tag).print(Face()),
                    album,
                    onBack = { route = "things" },
                    onEdit = { route = "edit" },
                    onLetGo = { verdict -> session.decide(tag, verdict); route = "things" },
                )
            }
            "edit" -> {
                BackHandler { route = "detail" }
                AddScreen(
                    "Edit item",
                    inventory.thing(tag).print(Face()),
                    album,
                    false,
                    inventory.places(),
                    { label, spot -> session.revise(tag, label, spot) },
                    { route = "detail" },
                )
            }
            else -> Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    if (route == "review") {
                        ReviewScreen(inventory, album, { thing, verdict -> session.decide(thing, verdict) }, { session.undo() })
                    } else if (route == "progress") {
                        ProgressScreen(inventory, onOpen = { tag = it; route = "detail" })
                    } else {
                        ThingsScreen(inventory, album, onAdd = { route = "add" }, onOpen = { tag = it; route = "detail" })
                    }
                }
                NavigationBar(containerColor = Color.White) {
                    listOf("things" to "Things", "review" to "Review", "progress" to "Progress").forEach { (key, label) ->
                        NavigationBarItem(
                            selected = route == key,
                            onClick = { route = key },
                            icon = {},
                            label = { Text(label, fontWeight = if (route == key) FontWeight.Bold else FontWeight.Normal) },
                        )
                    }
                }
            }
        }
        if (problem.isNotEmpty()) {
            Text(
                problem,
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).background(Accent, RoundedCornerShape(12.dp)).padding(14.dp),
            )
        }
    }
}

/**
 * The phone's own clock.
 */
class SystemClock : Clock {
    override fun now(): Long = System.currentTimeMillis()
}

/**
 * A source of random tags that never repeat in practice.
 */
class RandomIds : Ids {
    override fun next(): String = UUID.randomUUID().toString()
}
