package app.ownly.storage

/**
 * Comma-separated text with a fixed header, quoting any field that holds a comma, a quote or a line break.
 */
class Table(private val text: String) {
    constructor(rows: List<List<String>>) : this(
        (listOf(HEADER) + rows).joinToString("") { row -> row.joinToString(",") { quoted(it) } + "\n" },
    )
    fun text(): String = text
    fun rows(): List<List<String>> {
        val lines = parsed()
        require(lines.firstOrNull() == HEADER) { "Restore found no Ownly header in the file" }
        return lines.drop(1).onEach {
            require(it.size == HEADER.size) { "Restore found a row with ${it.size} fields instead of ${HEADER.size}" }
        }
    }
    private fun parsed(): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var quoting = false
        var index = 0
        while (index < text.length) {
            val char = text[index]
            when {
                quoting && char == '"' && text.getOrNull(index + 1) == '"' -> { field.append('"'); index++ }
                quoting && char == '"' -> quoting = false
                quoting -> field.append(char)
                char == '"' -> quoting = true
                char == ',' -> { row.add(field.toString()); field.clear() }
                char == '\n' -> { row.add(field.toString()); field.clear(); rows.add(row.toList()); row.clear() }
                char != '\r' -> field.append(char)
            }
            index++
        }
        require(!quoting) { "Restore found a quoted field that never ends" }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            rows.add(row.toList())
        }
        return rows
    }
}

private val HEADER = listOf("tag", "kind", "moment", "name", "category", "notes", "place", "amount", "photo")

private fun quoted(field: String): String = if (field.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
    "\"" + field.replace("\"", "\"\"") + "\""
} else {
    field
}
