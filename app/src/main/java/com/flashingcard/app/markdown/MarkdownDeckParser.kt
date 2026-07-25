package com.flashingcard.app.markdown

data class ParsedCard(
    val frontMd: String,
    val backMd: String
)

data class ParsedDeck(
    val title: String,
    val revealDelaySeconds: Int,
    val cards: List<ParsedCard>
)

/**
 * Markdown deck format:
 * - Optional YAML frontmatter with `title` and `revealDelaySeconds`
 * - Cards separated by a line that is exactly `---`
 * - Front/back inside a card separated by a line that is exactly `???`
 */
object MarkdownDeckParser {
    private val FRONTMATTER = Regex("""(?s)\A---\s*\n(.*?)\n---\s*\n?(.*)""")

    fun parse(raw: String, fallbackTitle: String = "Untitled Deck"): ParsedDeck {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return ParsedDeck(fallbackTitle, 3, emptyList())
        }

        val (meta, body) = extractFrontmatter(trimmed)
        val title = meta["title"]?.takeIf { it.isNotBlank() } ?: fallbackTitle
        val delay = meta["revealDelaySeconds"]?.toIntOrNull()?.coerceIn(0, 300) ?: 3

        val cardBlocks = splitCards(body)
        val cards = cardBlocks.mapNotNull { block ->
            val parts = splitFrontBack(block)
            val front = parts.first.trim()
            val back = parts.second.trim()
            if (front.isEmpty() && back.isEmpty()) null
            else ParsedCard(frontMd = front, backMd = back)
        }

        return ParsedDeck(title = title, revealDelaySeconds = delay, cards = cards)
    }

    private fun extractFrontmatter(text: String): Pair<Map<String, String>, String> {
        val match = FRONTMATTER.matchEntire(text) ?: return emptyMap<String, String>() to text
        val yaml = match.groupValues[1]
        val body = match.groupValues[2]
        val meta = yaml.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .mapNotNull { line ->
                val idx = line.indexOf(':')
                if (idx <= 0) null
                else {
                    val key = line.substring(0, idx).trim()
                    val value = line.substring(idx + 1).trim().trim('"').trim('\'')
                    key to value
                }
            }
            .toMap()
        return meta to body
    }

    private fun splitCards(body: String): List<String> {
        val lines = body.replace("\r\n", "\n").lines()
        val blocks = mutableListOf<StringBuilder>()
        var current = StringBuilder()
        for (line in lines) {
            if (line.trim() == "---") {
                if (current.toString().isNotBlank()) {
                    blocks += current
                    current = StringBuilder()
                }
            } else {
                if (current.isNotEmpty()) current.append('\n')
                current.append(line)
            }
        }
        if (current.toString().isNotBlank()) blocks += current
        return blocks.map { it.toString() }
    }

    private fun splitFrontBack(block: String): Pair<String, String> {
        val lines = block.replace("\r\n", "\n").lines()
        val idx = lines.indexOfFirst { it.trim() == "???" }
        if (idx < 0) {
            return block.trim() to ""
        }
        val front = lines.take(idx).joinToString("\n")
        val back = lines.drop(idx + 1).joinToString("\n")
        return front to back
    }
}
