package com.flashingcard.app.markdown

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownDeckParserTest {

    @Test
    fun parsesFrontmatterAndCardsWithLatex() {
        val md = """
            ---
            title: Geometria Básica
            revealDelaySeconds: 5
            ---

            Qual a relação de Pitágoras?

            ???

            Para um triângulo retângulo: ${'$'}a^2 + b^2 = c^2${'$'}

            ---

            Defina o Teorema de Tales.

            ???

            ${'$'}${'$'}
            \frac{DE}{BC} = \frac{AD}{AB}
            ${'$'}${'$'}
        """.trimIndent()

        val parsed = MarkdownDeckParser.parse(md, fallbackTitle = "fallback")

        assertEquals("Geometria Básica", parsed.title)
        assertEquals(5, parsed.revealDelaySeconds)
        assertEquals(2, parsed.cards.size)
        assertTrue(parsed.cards[0].frontMd.contains("Pitágoras"))
        assertTrue(parsed.cards[0].backMd.contains("a^2"))
        assertTrue(parsed.cards[1].backMd.contains("frac"))
    }

    @Test
    fun usesFallbackWhenNoFrontmatter() {
        val md = """
            Pergunta simples

            ???

            Resposta simples
        """.trimIndent()

        val parsed = MarkdownDeckParser.parse(md, fallbackTitle = "FromFile")
        assertEquals("FromFile", parsed.title)
        assertEquals(3, parsed.revealDelaySeconds)
        assertEquals(1, parsed.cards.size)
        assertEquals("Pergunta simples", parsed.cards[0].frontMd)
        assertEquals("Resposta simples", parsed.cards[0].backMd)
    }

    @Test
    fun emptyInputYieldsEmptyDeck() {
        val parsed = MarkdownDeckParser.parse("  ", fallbackTitle = "Empty")
        assertEquals("Empty", parsed.title)
        assertTrue(parsed.cards.isEmpty())
    }
}
