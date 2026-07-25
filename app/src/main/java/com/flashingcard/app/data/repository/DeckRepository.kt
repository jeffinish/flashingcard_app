package com.flashingcard.app.data.repository

import com.flashingcard.app.data.local.CardDao
import com.flashingcard.app.data.local.CardEntity
import com.flashingcard.app.data.local.DeckDao
import com.flashingcard.app.data.local.DeckEntity
import com.flashingcard.app.markdown.ParsedDeck
import kotlinx.coroutines.flow.Flow

class DeckRepository(
    private val deckDao: DeckDao,
    private val cardDao: CardDao
) {
    fun observeDecks(): Flow<List<DeckEntity>> = deckDao.observeAll()
    fun observeDeck(id: Long): Flow<DeckEntity?> = deckDao.observeById(id)
    fun observeCards(deckId: Long): Flow<List<CardEntity>> = cardDao.observeByDeck(deckId)
    fun observeCardCount(deckId: Long): Flow<Int> = cardDao.observeCount(deckId)

    suspend fun getDeck(id: Long): DeckEntity? = deckDao.getById(id)
    suspend fun getCards(deckId: Long): List<CardEntity> = cardDao.getByDeck(deckId)
    suspend fun getCard(id: Long): CardEntity? = cardDao.getById(id)

    suspend fun createDeck(title: String, revealDelaySeconds: Int = 3): Long {
        val now = System.currentTimeMillis()
        return deckDao.insert(
            DeckEntity(
                title = title,
                revealDelaySeconds = revealDelaySeconds,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateDeck(deck: DeckEntity) {
        deckDao.update(deck.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteDeck(id: Long) {
        deckDao.deleteById(id)
    }

    suspend fun upsertCard(card: CardEntity): Long {
        val now = System.currentTimeMillis()
        return if (card.id == 0L) {
            cardDao.insert(card.copy(createdAt = now, updatedAt = now))
        } else {
            cardDao.update(card.copy(updatedAt = now))
            card.id
        }
    }

    suspend fun deleteCard(card: CardEntity) {
        cardDao.delete(card)
    }

    /** Import replaces all cards when targeting an existing deck. */
    suspend fun importParsedDeck(parsed: ParsedDeck, targetDeckId: Long? = null): Long {
        val now = System.currentTimeMillis()
        val deckId = if (targetDeckId != null) {
            val existing = deckDao.getById(targetDeckId)
                ?: error("Deck $targetDeckId not found")
            deckDao.update(
                existing.copy(
                    title = parsed.title,
                    revealDelaySeconds = parsed.revealDelaySeconds,
                    updatedAt = now
                )
            )
            cardDao.deleteByDeck(targetDeckId)
            targetDeckId
        } else {
            deckDao.insert(
                DeckEntity(
                    title = parsed.title,
                    revealDelaySeconds = parsed.revealDelaySeconds,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }

        val cards = parsed.cards.mapIndexed { index, c ->
            CardEntity(
                deckId = deckId,
                frontMd = c.frontMd,
                backMd = c.backMd,
                position = index,
                createdAt = now,
                updatedAt = now
            )
        }
        if (cards.isNotEmpty()) {
            cardDao.insertAll(cards)
        }
        return deckId
    }
}
