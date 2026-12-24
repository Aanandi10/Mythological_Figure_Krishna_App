package com.example.demo_app.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Chat UI. Assumes edge-to-edge (the default in new Compose templates: enableEdgeToEdge()
 * in MainActivity), which is what makes imePadding() move the input above the keyboard.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val loading by viewModel.isLoading.collectAsStateWithLifecycle()
    val activeClass by viewModel.activeClass.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val showSuggestions = messages.size == 1 && !loading
    // disclaimer + messages + (suggestions) + (typing indicator)
    val itemCount = 1 + messages.size + (if (showSuggestions) 1 else 0) + (if (loading) 1 else 0)

    LaunchedEffect(itemCount) {
        listState.animateScrollToItem(itemCount - 1)
    }

    Scaffold(
        modifier = modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = { Text("Ask about Krishna") },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
            )
        },
        bottomBar = {
            InputBar(
                enabled = !loading,
                activeClass = activeClass,
                onClearClass = viewModel::clearClass,
                onSend = viewModel::send,
            )
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "disclaimer") { DisclaimerBanner() }
            items(messages, key = { it.id }) { MessageBubble(it) }
            if (showSuggestions) item(key = "suggestions") { SuggestionList(onPick = viewModel::send) }
            if (loading) item(key = "typing") { TypingIndicator() }
        }
    }
}

@Composable
private fun DisclaimerBanner() {
    Text(
        text = "",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    val isUser = msg.role == Role.USER
    val colors = MaterialTheme.colorScheme
    val container = when {
        msg.isError -> colors.errorContainer
        isUser -> colors.primaryContainer
        else -> colors.surfaceVariant
    }
    val content = when {
        msg.isError -> colors.onErrorContainer
        isUser -> colors.onPrimaryContainer
        else -> colors.onSurfaceVariant
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = container,
            contentColor = content,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                SelectionContainer {
                    Text(msg.text, style = MaterialTheme.typography.bodyLarge)
                }
                if (msg.sources.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text("Based on", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    msg.sources.forEach { s ->
                        val tag = if (s.generalContext) " (general context)" else ""
                        Text("• ${s.docId} · ${s.title}$tag", style = MaterialTheme.typography.bodySmall)
                    }
                }
                msg.notes.forEach { note ->
                    Spacer(Modifier.height(4.dp))
                    Text(note, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                }
            }
        }
    }
}

@Composable
private fun SuggestionList(onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Try asking:", style = MaterialTheme.typography.labelLarge)
        ChatViewModel.SUGGESTIONS.forEach { q ->
            SuggestionChip(onClick = { onPick(q) }, label = { Text(q) })
        }
    }
}

@Composable
private fun TypingIndicator() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        Spacer(Modifier.width(10.dp))
        Text(
            "Thinking... this can take up to a minute",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InputBar(
    enabled: Boolean,
    activeClass: String?,
    onClearClass: () -> Unit,
    onSend: (String) -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }
    val canSend = enabled && text.isNotBlank()

    Surface(tonalElevation = 3.dp, modifier = Modifier.navigationBarsPadding()) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            if (activeClass != null) {
                InputChip(
                    selected = true,
                    onClick = onClearClass,
                    label = { Text("Subject: ${activeClass.replace('_', ' ')}") },
                    trailingIcon = {
                        Icon(Icons.Filled.Close, contentDescription = "Clear subject", modifier = Modifier.size(18.dp))
                    },
                )
                Spacer(Modifier.height(6.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask a question...") },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (canSend) {
                            onSend(text)
                            text = ""
                        }
                    }),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        onSend(text)
                        text = ""
                    },
                    enabled = canSend,
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }
}
