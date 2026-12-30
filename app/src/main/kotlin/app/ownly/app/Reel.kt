package app.ownly.app

/**
 * The photos of one thing in order, up to ten of them, with the main one first.
 */
class Reel(private val list: List<String>) {
    fun with(paths: List<String>): Reel = Reel((list + paths).take(10))
    fun without(path: String): Reel = Reel(list - path)
    fun led(path: String): Reel = Reel(listOf(path) + (list - path))
    fun room(): Int = 10 - list.size
    fun paths(): List<String> = list
}
