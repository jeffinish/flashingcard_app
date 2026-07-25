package com.flashingcard.app

import android.app.Application
import com.flashingcard.app.data.local.AppDatabase
import com.flashingcard.app.data.repository.DeckRepository
import com.flashingcard.app.markdown.MarkdownDeckParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FlashingCardApp : Application() {
    lateinit var repository: DeckRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(this)
        repository = DeckRepository(db.deckDao(), db.cardDao())
        // ponytail: seed demo deck once so first-run validation doesn't depend on SAF
        CoroutineScope(Dispatchers.IO).launch {
            if (repository.observeDecks().first().isEmpty()) {
                val md = assets.open("geometria.md").bufferedReader().use { it.readText() }
                repository.importParsedDeck(MarkdownDeckParser.parse(md, "Geometria Básica"))
            }
        }
    }
}
