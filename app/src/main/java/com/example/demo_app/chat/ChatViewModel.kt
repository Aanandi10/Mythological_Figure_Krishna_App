package com.example.demo_app.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Role {
    USER, ASSISTANT
}

data class ChatMessage(
    val id: Long,
    val role: Role,
    val text: String,
    val sources: List<SourceRef> = emptyList(),
    val notes: List<String> = emptyList(),
    val isError: Boolean = false,
)

class ChatViewModel(
    private val client: RagClient = RagClient()
) : ViewModel() {

    private var nextId = 0L

    private val _messages = MutableStateFlow(
        listOf(ChatMessage(nextId++, Role.ASSISTANT, WELCOME))
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _activeClass = MutableStateFlow<String?>(null)
    val activeClass: StateFlow<String?> = _activeClass.asStateFlow()

    fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || _isLoading.value) return

        post(Role.USER, question)
        request(question, _activeClass.value)
    }

    // Opens the conversation in the context of the detected class.
    fun askAboutDetection(className: String) {
        if (_isLoading.value) return

        _activeClass.value = className

        post(
            Role.USER,
            "Tell me about ${className.replace('_', ' ')}"
        )

        request(null, className)
    }

    // Used when the user wants to leave detection context.
    fun clearClass() {
        _activeClass.value = null
    }

    private fun request(question: String?, className: String?) {
        _isLoading.value = true

        viewModelScope.launch {
            try {
                when (val outcome = client.ask(question, className)) {
                    is AskOutcome.Success -> {
                        post(
                            Role.ASSISTANT,
                            outcome.result.answer,
                            sources = outcome.result.sources,
                            notes = outcome.result.notes
                        )
                    }

                    is AskOutcome.Failure -> {
                        post(
                            Role.ASSISTANT,
                            outcome.message,
                            isError = true
                        )
                    }
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun post(
        role: Role,
        text: String,
        sources: List<SourceRef> = emptyList(),
        notes: List<String> = emptyList(),
        isError: Boolean = false
    ) {
        _messages.update {
            it + ChatMessage(
                nextId++,
                role,
                text,
                sources,
                notes,
                isError
            )
        }
    }

    companion object {
        const val WELCOME =
            "Ask me about Krishna's life, the Mahabharata, the Bhagavad Gita, " +
                    "or how Krishna is shown in Indian art."

        val SUGGESTIONS = listOf(
            "Who killed Kamsa?",
            "Why is Krishna called Makhanchor?",
            "What does the peacock feather mean?",
            "What is the Bhagavad Gita about?",
            "Who is Radha?"
        )
    }
}