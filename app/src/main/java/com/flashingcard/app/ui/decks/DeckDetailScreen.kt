package com.flashingcard.app.ui.decks

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.flashingcard.app.data.local.CardEntity
import com.flashingcard.app.data.repository.DeckRepository
import com.flashingcard.app.markdown.MarkdownDeckParser
import com.flashingcard.app.ui.components.FlashingTopAppBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckDetailScreen(
    deckId: Long,
    repository: DeckRepository,
    onBack: () -> Unit,
    onStudy: () -> Unit,
    onAddCard: () -> Unit,
    onEditCard: (Long) -> Unit
) {
    val deck by repository.observeDeck(deckId).collectAsState(initial = null)
    val cards by repository.observeCards(deckId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var titleDraft by remember(deck?.title) { mutableStateOf(deck?.title.orEmpty()) }
    var timerDraft by remember(deck?.revealDelaySeconds) {
        mutableStateOf(deck?.revealDelaySeconds?.toString().orEmpty())
    }
    var cardToDelete by remember { mutableStateOf<CardEntity?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val reimportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Não foi possível ler o arquivo")
                }
                val name = uri.lastPathSegment
                    ?.substringAfterLast('/')
                    ?.removeSuffix(".md")
                    ?: deck?.title
                    ?: "Imported Deck"
                val parsed = MarkdownDeckParser.parse(text, fallbackTitle = name)
                repository.importParsedDeck(parsed, targetDeckId = deckId)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Falha ao reimportar"
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FlashingTopAppBar(
                title = deck?.title ?: "Deck",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onBack,
                actions = {
                    IconButton(onClick = {
                        reimportLauncher.launch(
                            arrayOf("text/*", "text/markdown", "application/octet-stream")
                        )
                    }) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Reimportar .md")
                    }
                    IconButton(onClick = onAddCard) {
                        Icon(Icons.Default.Add, contentDescription = "Adicionar card")
                    }
                }
            )
        }
    ) { padding ->
        val current = deck
        if (current == null) {
            Text("Deck não encontrado", modifier = Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = titleDraft,
                        onValueChange = { titleDraft = it },
                        label = { Text("Título") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )
                    OutlinedTextField(
                        value = timerDraft,
                        onValueChange = { timerDraft = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Timer (segundos)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    TextButton(
                        onClick = {
                            scope.launch {
                                val seconds = timerDraft.toIntOrNull()?.coerceIn(0, 300)
                                    ?: current.revealDelaySeconds
                                repository.updateDeck(
                                    current.copy(
                                        title = titleDraft.ifBlank { current.title },
                                        revealDelaySeconds = seconds
                                    )
                                )
                            }
                        },
                        modifier = Modifier.padding(top = 4.dp)
                    ) { Text("Salvar alterações") }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onStudy,
                enabled = cards.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Text("Estudar (${cards.size})", modifier = Modifier.padding(start = 8.dp))
            }

            Text(
                "Cards",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(cards, key = { it.id }) { card ->
                    Card(
                        onClick = { onEditCard(card.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                card.frontMd.lineSequence().firstOrNull().orEmpty()
                                    .ifBlank { "(vazio)" },
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            IconButton(onClick = { cardToDelete = card }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Excluir card",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    cardToDelete?.let { card ->
        AlertDialog(
            onDismissRequest = { cardToDelete = null },
            shape = MaterialTheme.shapes.large,
            title = { Text("Excluir card?") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        repository.deleteCard(card)
                        cardToDelete = null
                    }
                }) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { cardToDelete = null }) { Text("Cancelar") }
            }
        )
    }

    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            shape = MaterialTheme.shapes.large,
            title = { Text("Erro") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) { Text("OK") }
            }
        )
    }
}
