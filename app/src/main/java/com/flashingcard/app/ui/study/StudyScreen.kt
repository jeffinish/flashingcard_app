package com.flashingcard.app.ui.study

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashingcard.app.data.local.CardEntity
import com.flashingcard.app.data.repository.DeckRepository
import com.flashingcard.app.markdown.MarkdownLatexText
import com.flashingcard.app.ui.components.FlashingTopAppBar
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    deckId: Long,
    repository: DeckRepository,
    onFinished: (correct: Int, wrong: Int) -> Unit,
    onExit: () -> Unit
) {
    var cards by remember { mutableStateOf<List<CardEntity>>(emptyList()) }
    var delaySeconds by remember { mutableIntStateOf(3) }
    var index by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    var remaining by remember { mutableIntStateOf(3) }
    var correct by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(0) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(deckId) {
        val deck = repository.getDeck(deckId)
        delaySeconds = deck?.revealDelaySeconds ?: 3
        cards = repository.getCards(deckId)
        remaining = delaySeconds
        loaded = true
        if (cards.isEmpty()) onFinished(0, 0)
    }

    LaunchedEffect(index, loaded, delaySeconds) {
        if (!loaded || cards.isEmpty()) return@LaunchedEffect
        revealed = false
        remaining = delaySeconds
        if (delaySeconds <= 0) return@LaunchedEffect
        while (remaining > 0) {
            delay(1000)
            remaining -= 1
        }
    }

    fun grade(wasCorrect: Boolean) {
        val nextCorrect = correct + if (wasCorrect) 1 else 0
        val nextWrong = wrong + if (wasCorrect) 0 else 1
        correct = nextCorrect
        wrong = nextWrong
        val nextIndex = index + 1
        if (nextIndex >= cards.size) {
            onFinished(nextCorrect, nextWrong)
        } else {
            index = nextIndex
        }
    }

    val current = cards.getOrNull(index)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FlashingTopAppBar(
                title = if (cards.isEmpty()) "Estudo" else "Card ${index + 1} / ${cards.size}",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onExit
            )
        }
    ) { padding ->
        if (current == null) {
            Text("Carregando…", modifier = Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LinearProgressIndicator(
                progress = { (index + 1).toFloat() / cards.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 4 } + fadeOut())
                },
                label = "studyCard"
            ) { cardIndex ->
                val card = cards.getOrNull(cardIndex) ?: return@AnimatedContent
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Frente",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MarkdownLatexText(
                            markdown = card.frontMd,
                            modifier = Modifier.fillMaxWidth(),
                            textSizeSp = 20.sp,
                            textColor = MaterialTheme.colorScheme.onSurface
                        )

                        AnimatedVisibility(
                            visible = revealed && cardIndex == index,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(20.dp))
                                Text(
                                    "Verso",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                MarkdownLatexText(
                                    markdown = card.backMd,
                                    modifier = Modifier.fillMaxWidth(),
                                    textSizeSp = 20.sp,
                                    textColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!revealed) {
                val canReveal = remaining <= 0
                Button(
                    onClick = { revealed = true },
                    enabled = canReveal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text(if (canReveal) "Ver resposta" else "Ver resposta (${remaining}s)")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { grade(false) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = MaterialTheme.shapes.large
                    ) { Text("Errei") }
                    Button(
                        onClick = { grade(true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = MaterialTheme.shapes.large
                    ) { Text("Acertei") }
                }
            }
        }
    }
}
