package com.flashingcard.app.ui.cards

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.flashingcard.app.data.local.CardEntity
import com.flashingcard.app.data.repository.DeckRepository
import com.flashingcard.app.ui.components.FlashingTopAppBar
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    deckId: Long,
    cardId: Long?,
    repository: DeckRepository,
    onDone: () -> Unit
) {
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }
    var position by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(cardId) {
        if (cardId != null) {
            repository.getCard(cardId)?.let {
                front = it.frontMd
                back = it.backMd
                position = it.position
            }
        } else {
            position = repository.getCards(deckId).size
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FlashingTopAppBar(
                title = if (cardId == null) "Novo card" else "Editar card",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onDone
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = front,
                onValueChange = { front = it },
                label = { Text("Frente (Markdown)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                shape = MaterialTheme.shapes.medium
            )
            OutlinedTextField(
                value = back,
                onValueChange = { back = it },
                label = { Text("Verso (Markdown)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                minLines = 4,
                shape = MaterialTheme.shapes.medium
            )
            Button(
                onClick = {
                    scope.launch {
                        repository.upsertCard(
                            CardEntity(
                                id = cardId ?: 0L,
                                deckId = deckId,
                                frontMd = front.trim(),
                                backMd = back.trim(),
                                position = position
                            )
                        )
                        onDone()
                    }
                },
                enabled = front.isNotBlank() || back.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .height(52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Salvar")
            }
        }
    }
}
