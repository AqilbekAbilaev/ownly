package app.ownly.domain

/**
 * The source of the current moment, in milliseconds since the epoch.
 */
interface Clock {
    fun now(): Long
}

/**
 * The source of fresh tags that tell things apart.
 */
interface Ids {
    fun next(): String
}
