package app.ownly.app

/**
 * The app lock's state, which decides whether the screen stays hidden until the owner is let in.
 */
interface Lock {
    fun shut(): Lock
    fun opened(): Lock
    fun switched(on: Boolean): Lock
    fun locked(): Boolean
    fun on(): Boolean
}

/**
 * A lock that is either turned on or off, and either open or shut right now.
 */
class Gate(private val active: Boolean, private val open: Boolean) : Lock {
    constructor(active: Boolean) : this(active, !active)
    override fun shut(): Lock = Gate(active, !active)
    override fun opened(): Lock = Gate(active, true)
    override fun switched(on: Boolean): Lock = Gate(on, true)
    override fun locked(): Boolean = active && !open
    override fun on(): Boolean = active
}
