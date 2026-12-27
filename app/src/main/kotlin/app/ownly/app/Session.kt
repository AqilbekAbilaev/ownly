package app.ownly.app

import app.ownly.domain.Description
import app.ownly.domain.Inventory
import app.ownly.domain.Kind
import app.ownly.domain.Query
import app.ownly.domain.Spot
import app.ownly.domain.Thing
import app.ownly.domain.Verdict
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * The inventory shown on screen, loaded and changed in the background so the screen never waits on the database.
 */
class Session(
    private val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher,
    source: () -> Inventory,
) {
    private val state = MutableStateFlow<Inventory>(Unloaded())
    private val trouble = MutableStateFlow("")
    init {
        change { source() }
    }
    fun inventory(): StateFlow<Inventory> = state
    fun problem(): StateFlow<String> = trouble
    fun add(description: Description, spot: Spot) = change { it.with(description, spot) }
    fun decide(tag: String, verdict: Verdict) = change { it.decided(tag, verdict) }
    fun revise(tag: String, description: Description, spot: Spot) = change { it.revised(tag, description, spot) }
    fun undo() = change { it.undone() }
    fun recategorise(from: Kind, to: Kind) = change { it.recategorised(from, to) }
    fun reload(source: () -> Inventory) = change { source() }
    fun backup(step: () -> Unit) = change { step(); it }
    private fun change(step: (Inventory) -> Inventory) {
        scope.launch(dispatcher) {
            runCatching { step(state.value) }
                .onSuccess { state.value = it; trouble.value = "" }
                .onFailure { trouble.value = it.message ?: "The change could not be made" }
        }
    }
}

/**
 * The empty inventory shown for the moment before the stored one has loaded.
 */
class Unloaded : Inventory {
    override fun with(description: Description, spot: Spot): Inventory = error("Inventory is still loading")
    override fun decided(tag: String, verdict: Verdict): Inventory = error("Inventory is still loading")
    override fun revised(tag: String, description: Description, spot: Spot): Inventory = error("Inventory is still loading")
    override fun recategorised(from: Kind, to: Kind): Inventory = error("Inventory is still loading")
    override fun undone(): Inventory = error("Inventory is still loading")
    override fun count(): Int = 0
    override fun count(kind: Kind): Int = 0
    override fun owned(query: Query): List<Thing> = emptyList()
    override fun due(query: Query): List<Thing> = emptyList()
    override fun gone(): List<Thing> = emptyList()
    override fun places(): List<String> = emptyList()
    override fun thing(tag: String): Thing = throw NoSuchElementException("Inventory is still loading")
    override fun latest(): Thing = throw NoSuchElementException("Inventory is still loading")
    override fun counts(moments: List<Long>): List<Int> = moments.map { 0 }
    override fun began(): Long = throw NoSuchElementException("Inventory is still loading")
}
