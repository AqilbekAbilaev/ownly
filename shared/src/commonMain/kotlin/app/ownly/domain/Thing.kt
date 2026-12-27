package app.ownly.domain

/**
 * One physical thing the owner has, or once had.
 */
interface Thing {
    fun <C : Card<C>> print(card: C): C
    fun <C : Card<C>> chapters(card: C): List<C>
    fun owned(): Boolean
    fun reviewed(): Long
    fun held(moment: Long): Boolean
    fun began(): Long
    fun tagged(text: String): Boolean
    fun decided(event: Event): Thing
    fun revised(description: Description, place: Spot): Thing
    fun moved(kind: Kind): Thing
    fun undone(): Thing
    fun under(kind: Kind): Boolean
    fun at(spot: Spot): Boolean
    fun mentions(text: String): Boolean
    fun lodged(tally: Tally): Tally
}

/**
 * A thing made of its tag, its description, its place and its story.
 */
class Belonging(
    private val tag: String,
    private val label: Description,
    private val spot: Spot,
    private val story: History,
) : Thing {
    override fun <C : Card<C>> print(card: C): C = story.print(spot.print(label.print(card.with("tag", tag))))
    override fun <C : Card<C>> chapters(card: C): List<C> = story.chapters(card)
    override fun owned(): Boolean = !story.over()
    override fun reviewed(): Long = story.reviewed()
    override fun held(moment: Long): Boolean = story.held(moment)
    override fun began(): Long = story.began()
    override fun tagged(text: String): Boolean = tag == text
    override fun decided(event: Event): Thing {
        check(!story.over()) { "Thing $tag cannot change after it was let go" }
        return Belonging(tag, label, spot, story.with(event))
    }
    override fun revised(description: Description, place: Spot): Thing {
        check(!story.over()) { "Thing $tag cannot be edited after it was let go" }
        return Belonging(tag, description, place, story)
    }
    override fun moved(kind: Kind): Thing = Belonging(tag, label.moved(kind), spot, story)
    override fun undone(): Thing = Belonging(tag, label, spot, story.undone())
    override fun under(kind: Kind): Boolean = label.under(kind)
    override fun at(spot: Spot): Boolean = spot.covers(this.spot)
    override fun mentions(text: String): Boolean = label.mentions(text) || spot.mentions(text)
    override fun lodged(tally: Tally): Tally = spot.lodged(tally)
}
