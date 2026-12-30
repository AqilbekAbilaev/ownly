package app.ownly.app

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricManager
import androidx.fragment.app.FragmentActivity
import java.time.LocalDate
import java.time.ZoneId
import androidx.compose.ui.unit.sp
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.ownly.domain.Categories
import app.ownly.domain.Category
import app.ownly.domain.Catalog
import app.ownly.domain.Clock
import app.ownly.domain.Everything
import app.ownly.domain.Ids
import app.ownly.domain.Stored
import app.ownly.storage.RoomLedger
import app.ownly.storage.Vault
import java.util.UUID
import kotlinx.coroutines.Dispatchers

/**
 * The single window of the app, which opens the database and shows the screens.
 */
class MainActivity : FragmentActivity() {
    private var gate by mutableStateOf<Lock>(Gate(false))
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.WHITE, android.graphics.Color.BLACK),
        )
        val ledger by lazy {
            RoomLedger(
                Room.databaseBuilder<Vault>(
                    applicationContext,
                    getDatabasePath("ownly.db").also { it.parentFile?.mkdirs() }.absolutePath,
                )
                    .setDriver(BundledSQLiteDriver())
                    .build(),
            )
        }
        val session = Session(lifecycleScope, Dispatchers.IO.limitedParallelism(1)) {
            Stored(ledger.inventory(SystemClock(), RandomIds()), ledger)
        }
        val parcel = Parcel(filesDir)
        val settings = Settings(applicationContext)
        val keeper = Keeper(
            export = { uri ->
                session.backup {
                    val texts = mapOf("events.csv" to ledger.dump(), "categories.txt" to settings.catalog().text())
                    parcel.write(
                        checkNotNull(contentResolver.openOutputStream(uri)) { "Export could not open $uri for writing" },
                        texts,
                    )
                }
            },
            import = { uri ->
                session.reload {
                    val texts = parcel.read(
                        checkNotNull(contentResolver.openInputStream(uri)) { "Import could not open $uri for reading" },
                    )
                    ledger.restore(texts.getValue("events.csv"))
                    texts["categories.txt"]?.let { settings.save(Categories(it)) }
                    Stored(ledger.inventory(SystemClock(), RandomIds()), ledger)
                }
            },
        )
        val album = Album(applicationContext)
        gate = Gate(settings.locked(), state?.getBoolean("open") == true || !settings.locked())
        setContent {
            OwnlyTheme {
                val holder = rememberSaveableStateHolder()
                Surface(Modifier.fillMaxSize()) {
                    if (gate.locked()) {
                        LockScreen { unlock() }
                    } else {
                        holder.SaveableStateProvider("ownly") {
                            Ownly(session, album, settings, keeper, gate.on()) { on -> toggle(settings, on) }
                        }
                    }
                }
            }
        }
    }
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) gate = gate.shut()
    }
    override fun onSaveInstanceState(state: Bundle) {
        super.onSaveInstanceState(state)
        state.putBoolean("open", isChangingConfigurations && !gate.locked())
    }
    private fun ready(): Boolean = BiometricManager.from(this).canAuthenticate(KEYS) == BiometricManager.BIOMETRIC_SUCCESS
    private fun toggle(settings: Settings, on: Boolean) {
        if (on && !ready()) {
            Toast.makeText(this, "Set a screen lock on this phone first", Toast.LENGTH_LONG).show()
        } else {
            settings.lock(on)
            gate = gate.switched(on)
        }
    }
    private fun unlock() {
        if (!ready()) {
            gate = gate.opened()
        } else {
            BiometricPrompt(
                this,
                ContextCompat.getMainExecutor(this),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        gate = gate.opened()
                    }
                },
            ).authenticate(
                BiometricPrompt.PromptInfo.Builder().setTitle("Unlock Ownly").setAllowedAuthenticators(KEYS).build(),
            )
        }
    }
}

private const val KEYS = BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL

@Composable
fun LockScreen(onUnlock: () -> Unit) {
    LaunchedEffect(Unit) { onUnlock() }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Heading("Ownly is locked", 24.sp)
        TextButton(onClick = onUnlock, modifier = Modifier.padding(top = 12.dp)) { Text("Unlock", color = Ink) }
    }
}

private val Tabs = listOf("things", "review", "progress")

@Composable
fun Ownly(session: Session, album: Album, settings: Settings, keeper: Keeper, locking: Boolean, onLock: (Boolean) -> Unit) {
    val inventory by session.inventory().collectAsStateWithLifecycle()
    val problem by session.problem().collectAsStateWithLifecycle()
    var route by rememberSaveable { mutableStateOf("things") }
    var tab by rememberSaveable { mutableStateOf("things") }
    var tag by rememberSaveable { mutableStateOf("") }
    var visit by rememberSaveable { mutableStateOf(0) }
    var page by rememberSaveable { mutableStateOf(0) }
    var catalog by remember(inventory) { mutableStateOf(settings.catalog()) }
    var trouble by remember { mutableStateOf("") }
    val empty = inventory.count() == 0 && inventory.gone().isEmpty()
    val today = remember(inventory) {
        val midnight = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        inventory.owned(Everything()).count { it.began() >= midnight }
    }
    fun shelve(change: () -> Catalog) {
        runCatching(change).onSuccess { catalog = it; settings.save(it); trouble = "" }.onFailure { trouble = it.message.orEmpty() }
    }
    fun open(next: String) {
        if (next in Tabs) tab = next
        if (next == "add" || next == "edit") visit++
        page = 0
        route = next
    }
    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            if (route in Tabs) "tabs" else route,
            transitionSpec = { travel(initialState, targetState) },
            label = "screen",
        ) { shown ->
            val sides = WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom + if (shown == "detail") WindowInsetsSides.Bottom else WindowInsetsSides.Top
            Box(Modifier.fillMaxSize().background(Color.White).windowInsetsPadding(if (shown == "photo") WindowInsets(0) else WindowInsets.safeDrawing.only(sides))) {
                when (shown) {
                    "add" -> {
                        BackHandler { open("things") }
                        key(visit) {
                            AddScreen("New item", Face(), album, catalog.names(), true, inventory.places(), today, { label, spot -> if (route == "add") session.add(label, spot) }, { open("things") })
                        }
                    }
                    "photo" -> {
                        if (!empty) {
                            PhotoScreen(inventory.thing(tag).print(Face()), album, page) { last -> open("detail"); page = last }
                        }
                    }
                    "detail" -> {
                        BackHandler { open("things") }
                        if (!empty) {
                            DetailScreen(
                                inventory.thing(tag).print(Face()),
                                inventory.thing(tag).chapters(Face()),
                                album,
                                page,
                                onPhoto = { open("photo"); page = it },
                                onBack = { open("things") },
                                onEdit = { open("edit") },
                                onLetGo = { verdict -> if (route == "detail") session.decide(tag, verdict); open("things") },
                            )
                        }
                    }
                    "edit" -> {
                        BackHandler { open("detail") }
                        if (!empty) {
                            key(visit) {
                                AddScreen(
                                    "Edit item",
                                    inventory.thing(tag).print(Face()),
                                    album,
                                    catalog.names(),
                                    false,
                                    inventory.places(),
                                    today,
                                    { label, spot -> if (route == "edit") session.revise(tag, label, spot) },
                                    { open("detail") },
                                )
                            }
                        }
                    }
                    "settings" -> {
                        BackHandler { open("things") }
                        Column(Modifier.fillMaxSize()) {
                            IconButton(onClick = { open("things") }, modifier = Modifier.padding(start = 4.dp, top = 4.dp)) {
                                Icon(BackIcon, "Back", tint = Ink)
                            }
                            SettingsScreen(
                                catalog,
                                onAdd = { name -> shelve { catalog.with(name) } },
                                onRename = { from, to ->
                                    shelve { catalog.renamed(from, to).also { session.recategorise(Category(from), Category(to.trim())) } }
                                },
                                onRemove = { name ->
                                    shelve { catalog.without(name).also { session.recategorise(Category(name), Category("Other")) } }
                                },
                                extra = {
                                    Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Lock with fingerprint or PIN", color = Ink, modifier = Modifier.weight(1f))
                                        Switch(
                                            checked = locking,
                                            onCheckedChange = onLock,
                                            colors = SwitchDefaults.colors(uncheckedThumbColor = Muted, uncheckedBorderColor = Muted),
                                        )
                                    }
                                    BackupSection(keeper)
                                },
                            )
                        }
                    }
                    else -> Column(Modifier.fillMaxSize()) {
                        AnimatedContent(tab, Modifier.weight(1f), transitionSpec = { swap() }, label = "tab") { page ->
                            if (page == "review") {
                                ReviewScreen(inventory, album, catalog.names(), { thing, verdict -> session.decide(thing, verdict) }, { session.undo() })
                            } else if (page == "progress") {
                                ProgressScreen(inventory, onOpen = { tag = it; open("detail") })
                            } else {
                                ThingsScreen(
                                    inventory,
                                    album,
                                    catalog.names(),
                                    onAdd = { open("add") },
                                    onSettings = { open("settings") },
                                    onOpen = { tag = it; open("detail") },
                                )
                            }
                        }
                        BottomBar(tab) { open(it) }
                    }
                }
            }
        }
        if (problem.isNotEmpty() || trouble.isNotEmpty()) {
            Text(
                problem.ifEmpty { trouble },
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(16.dp).background(Accent, RoundedCornerShape(12.dp)).padding(14.dp),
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

/**
 * The two ways out of and back into the phone: export to a zip, and import from one.
 */
class Keeper(val export: (Uri) -> Unit, val import: (Uri) -> Unit)

@Composable
fun BackupSection(keeper: Keeper) {
    var importing by remember { mutableStateOf<Uri?>(null) }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        uri?.let(keeper.export)
    }
    val opener = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> importing = uri }
    Text("Backup", color = Muted, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = { saver.launch("ownly-${LocalDate.now()}.zip") }) { Text("Export", color = Ink) }
        OutlinedButton(onClick = { opener.launch(arrayOf("application/zip", "application/octet-stream")) }) { Text("Import", color = Ink) }
    }
    Text("Export saves everything, photos included, as one zip file.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
    importing?.let { uri ->
        AlertDialog(
            onDismissRequest = { importing = null },
            title = { Text("Replace everything?") },
            text = { Text("Importing replaces all things on this phone with the ones in the file.") },
            confirmButton = { TextButton(onClick = { keeper.import(uri); importing = null }) { Text("Import", color = Accent) } },
            dismissButton = { TextButton(onClick = { importing = null }) { Text("Cancel", color = Muted) } },
        )
    }
}
