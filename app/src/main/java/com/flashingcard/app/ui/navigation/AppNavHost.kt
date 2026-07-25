package com.flashingcard.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flashingcard.app.data.repository.DeckRepository
import com.flashingcard.app.ui.cards.AddEditCardScreen
import com.flashingcard.app.ui.decks.DeckDetailScreen
import com.flashingcard.app.ui.decks.DeckListScreen
import com.flashingcard.app.ui.study.SessionSummaryScreen
import com.flashingcard.app.ui.study.StudyScreen

object Routes {
    const val DECK_LIST = "decks"
    const val DECK_DETAIL = "decks/{deckId}"
    const val ADD_CARD = "decks/{deckId}/cards/new"
    const val EDIT_CARD = "decks/{deckId}/cards/{cardId}"
    const val STUDY = "study/{deckId}"
    const val SUMMARY = "summary/{deckId}/{correct}/{wrong}"

    fun deckDetail(deckId: Long) = "decks/$deckId"
    fun addCard(deckId: Long) = "decks/$deckId/cards/new"
    fun editCard(deckId: Long, cardId: Long) = "decks/$deckId/cards/$cardId"
    fun study(deckId: Long) = "study/$deckId"
    fun summary(deckId: Long, correct: Int, wrong: Int) = "summary/$deckId/$correct/$wrong"
}

private const val NavAnimMs = 280

@Composable
fun AppNavHost(repository: DeckRepository) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.DECK_LIST,
        enterTransition = {
            fadeIn(tween(NavAnimMs)) + slideInHorizontally(tween(NavAnimMs)) { it / 8 }
        },
        exitTransition = {
            fadeOut(tween(NavAnimMs)) + slideOutHorizontally(tween(NavAnimMs)) { -it / 8 }
        },
        popEnterTransition = {
            fadeIn(tween(NavAnimMs)) + slideInHorizontally(tween(NavAnimMs)) { -it / 8 }
        },
        popExitTransition = {
            fadeOut(tween(NavAnimMs)) + slideOutHorizontally(tween(NavAnimMs)) { it / 8 }
        }
    ) {
        composable(Routes.DECK_LIST) {
            DeckListScreen(
                repository = repository,
                onOpenDeck = { id -> navController.navigate(Routes.deckDetail(id)) }
            )
        }
        composable(
            route = Routes.DECK_DETAIL,
            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
        ) { entry ->
            val deckId = entry.arguments!!.getLong("deckId")
            DeckDetailScreen(
                deckId = deckId,
                repository = repository,
                onBack = { navController.popBackStack() },
                onStudy = { navController.navigate(Routes.study(deckId)) },
                onAddCard = { navController.navigate(Routes.addCard(deckId)) },
                onEditCard = { cardId -> navController.navigate(Routes.editCard(deckId, cardId)) }
            )
        }
        composable(
            route = Routes.ADD_CARD,
            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
        ) { entry ->
            val deckId = entry.arguments!!.getLong("deckId")
            AddEditCardScreen(
                deckId = deckId,
                cardId = null,
                repository = repository,
                onDone = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.EDIT_CARD,
            arguments = listOf(
                navArgument("deckId") { type = NavType.LongType },
                navArgument("cardId") { type = NavType.LongType }
            )
        ) { entry ->
            val deckId = entry.arguments!!.getLong("deckId")
            val cardId = entry.arguments!!.getLong("cardId")
            AddEditCardScreen(
                deckId = deckId,
                cardId = cardId,
                repository = repository,
                onDone = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.STUDY,
            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
        ) { entry ->
            val deckId = entry.arguments!!.getLong("deckId")
            StudyScreen(
                deckId = deckId,
                repository = repository,
                onFinished = { correct, wrong ->
                    navController.navigate(Routes.summary(deckId, correct, wrong)) {
                        popUpTo(Routes.deckDetail(deckId)) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onExit = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.SUMMARY,
            arguments = listOf(
                navArgument("deckId") { type = NavType.LongType },
                navArgument("correct") { type = NavType.IntType },
                navArgument("wrong") { type = NavType.IntType }
            )
        ) { entry ->
            val deckId = entry.arguments!!.getLong("deckId")
            val correct = entry.arguments!!.getInt("correct")
            val wrong = entry.arguments!!.getInt("wrong")
            SessionSummaryScreen(
                correct = correct,
                wrong = wrong,
                onDone = {
                    navController.navigate(Routes.deckDetail(deckId)) {
                        popUpTo(Routes.DECK_LIST)
                    }
                }
            )
        }
    }
}
