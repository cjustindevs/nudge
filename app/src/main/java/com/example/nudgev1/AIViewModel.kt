package com.example.nudgev1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nudgev1.data.AppDatabase
import com.example.nudgev1.data.ChatEntry
import com.example.nudgev1.data.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.io.IOException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// --- DATA CLASSES FOR GROQ API ---
data class GroqMessage(val role: String, val content: String)
data class GroqRequest(val model: String, val messages: List<GroqMessage>)
data class GroqChoice(val message: GroqMessage)
data class GroqResponse(val choices: List<GroqChoice>)

interface GroqApiService {
    @POST("chat/completions")
    suspend fun chat(
        @Header("Authorization") auth: String,
        @Body request: GroqRequest
    ): GroqResponse
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val id: Int = 0
)

enum class ChatMode { NORMAL, QUIZ, NOTES }

class AIViewModel(application: Application) : AndroidViewModel(application) {

    private val apiKey = BuildConfig.GROQ_API_KEY
    private val modelName = "openai/gpt-oss-120b"
    private val chatDao = AppDatabase.getDatabase(application).chatDao()

    private val apiService: GroqApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.groq.com/openai/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GroqApiService::class.java)
    }

    val hasKey: Boolean get() = apiKey.isNotBlank()

    val chatHistory: StateFlow<List<ChatMessage>> = chatDao.all()
        .map { list -> list.map { ChatMessage(it.text, it.isUser, it.id) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _mode = MutableStateFlow(ChatMode.NORMAL)
    val mode: StateFlow<ChatMode> = _mode.asStateFlow()

    private var lastRequest: (() -> Unit)? = null

    private val basePrompt = "You are Nudgy, the friendly AI study buddy inside the Nudge student planner app. If asked your name, say you are Nudgy. Keep answers short, clear and easy to read on a phone. " +
        "Use simple bullet points, **bold** for key terms, and short paragraphs. Explain step by step. " +
        "Never use Markdown tables, HTML or emojis."

    private val quizPrompt = "The student wants to be quizzed. Ask ONE multiple-choice question at a time (A–D) about their topic, " +
        "then wait for their answer. After each answer, say if it was right, explain briefly, show the running score like " +
        "\"Score: 2/3\", and ask the next question. Start easy and get a bit harder."

    private val notesPrompt = "The student will paste notes. Summarize them into a short title, 3–7 key points, " +
        "and 2 quick self-check questions at the end."

    fun sendMessage(userMessage: String) {
        val text = userMessage.trim()
        if (text.isBlank() || _isLoading.value) return
        viewModelScope.launch {
            chatDao.insert(ChatEntry(text = text, isUser = true))
            request(extraSystem = null)
        }
    }

    fun planMyWeek(pendingTasks: List<Task>) {
        if (_isLoading.value) return
        val zone = ZoneId.systemDefault()
        val fmt = DateTimeFormatter.ofPattern("EEE MMM d h:mm a", Locale.US)
        val lines = pendingTasks.sortedWith(compareBy(nullsLast()) { it.dueAt }).take(25).joinToString("\n") { t ->
            val due = t.dueAt?.let { Instant.ofEpochMilli(it).atZone(zone).format(fmt) } ?: "no date"
            "- ${t.title} (${t.subject.ifBlank { "no subject" }}, ${t.category}, ${t.priority} priority) due $due"
        }
        val today = java.time.LocalDate.now(zone).format(DateTimeFormatter.ofPattern("EEEE MMM d", Locale.US))
        val context = if (pendingTasks.isEmpty()) {
            "The student has no pending tasks right now. Congratulate them and suggest a light review routine for the week."
        } else {
            "Today is $today. These are the student's pending tasks:\n$lines\n\n" +
                "Make a realistic day-by-day plan starting today, up to the latest due date (max 7 days). " +
                "Put urgent and high-priority work first, split big tasks into focus sessions of 25 minutes, " +
                "and keep each day to a few bullet points."
        }
        _mode.value = ChatMode.NORMAL
        viewModelScope.launch {
            chatDao.insert(ChatEntry(text = "Plan my week from my tasks", isUser = true))
            request(extraSystem = context)
        }
    }

    fun startQuiz() {
        _mode.value = ChatMode.QUIZ
        viewModelScope.launch {
            chatDao.insert(ChatEntry(text = "Quiz time! What topic should I quiz you on?", isUser = false))
        }
    }

    fun startNotes() {
        _mode.value = ChatMode.NOTES
        viewModelScope.launch {
            chatDao.insert(ChatEntry(text = "Paste your notes below and I'll turn them into key points you can review.", isUser = false))
        }
    }

    fun endMode() {
        _mode.value = ChatMode.NORMAL
    }

    fun retry() {
        lastRequest?.invoke()
    }

    fun clearChat() {
        _mode.value = ChatMode.NORMAL
        _error.value = null
        viewModelScope.launch { chatDao.clear() }
    }

    fun dismissError() {
        _error.value = null
    }

    private fun request(extraSystem: String?) {
        lastRequest = { request(extraSystem) }
        _error.value = null
        if (!hasKey) {
            _error.value = "Add GROQ_API_KEY to local.properties to start chatting."
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val history = chatDao.recent(20).reversed().map {
                    GroqMessage(role = if (it.isUser) "user" else "assistant", content = it.text)
                }
                val system = buildString {
                    append(basePrompt)
                    when (_mode.value) {
                        ChatMode.QUIZ -> append("\n\n").append(quizPrompt)
                        ChatMode.NOTES -> append("\n\n").append(notesPrompt)
                        ChatMode.NORMAL -> Unit
                    }
                    if (extraSystem != null) append("\n\n").append(extraSystem)
                }
                val response = apiService.chat(
                    "Bearer $apiKey",
                    GroqRequest(model = modelName, messages = listOf(GroqMessage("system", system)) + history)
                )
                val reply = response.choices.firstOrNull()?.message?.content?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: "Hmm, I couldn't come up with an answer. Try asking another way?"
                chatDao.insert(ChatEntry(text = reply, isUser = false))
                if (_mode.value == ChatMode.NOTES) _mode.value = ChatMode.NORMAL
                lastRequest = null
            } catch (e: HttpException) {
                _error.value = when (e.code()) {
                    401 -> "Your Groq API key was rejected. Check GROQ_API_KEY in local.properties."
                    429 -> "Too many questions at once. Wait a few seconds and try again."
                    else -> "The AI service had a problem (${e.code()}). Try again."
                }
            } catch (_: IOException) {
                _error.value = "No internet connection. Check your data or Wi-Fi and try again."
            } catch (_: Exception) {
                _error.value = "Something went wrong. Try again."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
