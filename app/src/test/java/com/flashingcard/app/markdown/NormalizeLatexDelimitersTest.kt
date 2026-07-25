package com.flashingcard.app.markdown

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NormalizeLatexDelimitersTest {
    @Test
    fun convertsInlineDollarToBlock() {
        val out = normalizeLatexDelimiters("Para ${'$'}a^2 + b^2 = c^2${'$'} ok")
        assertTrue(out.contains("$${'$'}a^2 + b^2 = c^2$${'$'}"))
        assertFalse(out.contains(" ${'$'}a^2"))
    }

    @Test
    fun leavesExistingBlocksAlone() {
        val src = "x\n\n$$\n\\frac{a}{b}\n$$\n"
        assertEquals(src, normalizeLatexDelimiters(src))
    }
}
