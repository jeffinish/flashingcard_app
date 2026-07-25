package com.flashingcard.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.flashingcard.app.data.local.AppDatabase
import com.flashingcard.app.data.local.CardEntity
import com.flashingcard.app.markdown.MarkdownDeckParser
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented-style CRUD check. Runs as unit test only if Robolectric is present;
 * otherwise use androidTest. Kept simple with in-memory Room via ApplicationProvider
 * when available — for JVM unit we use a lighter parser+repo smoke in MarkdownDeckParserTest.
 *
 * This file is reserved for androidTest; see DeckRepositoryJvmTest for JVM-safe checks.
 */
@RunWith(AndroidJUnit4::class)
class DeckRepositoryInstrumentedTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: DeckRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = DeckRepository(db.deckDao(), db.cardDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun crudAndImport() = runBlocking {
        val id = repo.createDeck("Test", 4)
        repo.upsertCard(CardEntity(deckId = id, frontMd = "Q", backMd = "A", position = 0))
        assertEquals(1, repo.getCards(id).size)

        val parsed = MarkdownDeckParser.parse(
            """
            ---
            title: Imported
            revealDelaySeconds: 2
            ---
            F1
            ???
            B1
            ---
            F2
            ???
            B2
            """.trimIndent()
        )
        repo.importParsedDeck(parsed, targetDeckId = id)
        val cards = repo.getCards(id)
        assertEquals("Imported", repo.getDeck(id)!!.title)
        assertEquals(2, cards.size)
        assertEquals(2, repo.getDeck(id)!!.revealDelaySeconds)

        repo.deleteDeck(id)
        assertEquals(null, repo.getDeck(id))
    }
}
