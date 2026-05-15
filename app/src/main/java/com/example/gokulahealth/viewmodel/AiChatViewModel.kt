package com.example.gokulahealth.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gokulahealth.BuildConfig
import com.example.gokulahealth.GokulaApp
import com.example.gokulahealth.network.GeminiApiService
import com.example.gokulahealth.network.GeminiRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class ChatMessage(
    val text: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class AiChatViewModel(
    application: Application,
    private val cattleId: Int,
    private val cattleName: String
) : AndroidViewModel(application) {

    private val db = (application as GokulaApp).database
    private val geminiService = GeminiApiService.create()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        addMessage(
            ChatMessage(
                text = "👋 Hello! I'm your AI veterinary assistant for $cattleName. " +
                        "Ask me anything about her health, milk yield, or vaccinations!",
                isFromUser = false
            )
        )
    }

    fun sendMessage(userQuestion: String) {
        if (userQuestion.isBlank()) return

        addMessage(ChatMessage(text = userQuestion, isFromUser = true))
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val context = buildCattleContext()

                val prompt = """
                    You are a helpful veterinary assistant for a dairy farmer in rural India.
                    Give practical, simple advice suitable for a small-scale farmer.
                    Keep answers concise and actionable — maximum 3-4 sentences.
                    If a situation seems medically serious, always recommend consulting a vet.
                    
                    === Cattle Information ===
                    $context
                    
                    === Farmer's Question ===
                    $userQuestion
                """.trimIndent()

                val request = GeminiRequest(
                    contents = listOf(
                        GeminiRequest.Content(
                            parts = listOf(GeminiRequest.Part(text = prompt))
                        )
                    )
                )

                val response = geminiService.generateContent(
                    apiKey = BuildConfig.GEMINI_API_KEY,
                    request = request
                )

                if (response.isSuccessful) {
                    val aiText = response.body()
                        ?.candidates
                        ?.firstOrNull()
                        ?.content
                        ?.parts
                        ?.firstOrNull()
                        ?.text
                        ?: "I couldn't generate a response. Please try again."
                    addMessage(ChatMessage(text = aiText, isFromUser = false))
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    addMessage(
                        ChatMessage(
                            text = "⚠️ Error ${response.code()}: $errorBody",
                            isFromUser = false
                        )
                    )
                }
            } catch (e: Exception) {
                addMessage(
                    ChatMessage(
                        text = "📵 I'm offline right now. Your data is still being saved. " +
                                "Ask me again when you have internet.",
                        isFromUser = false
                    )
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun buildCattleContext(): String {
        val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        val cattle = db.cattleDao().getCattleById(cattleId)

        val milkEntries = db.milkEntryDao()
            .getMilkEntriesForCattle(cattleId)
            .first()
            .take(10)

        val vaccinations = db.vaccinationDao()
            .getUpcomingVaccinations(System.currentTimeMillis())
            .filter { it.cattleId == cattleId }

        val startOfMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis
        val monthlyAvg = db.milkEntryDao()
            .getMonthlyAverage(cattleId, startOfMonth) ?: 0f

        return buildString {
            cattle?.let {
                appendLine("Name: ${it.name}")
                appendLine("Breed: ${it.breed}")
                appendLine("Gender: ${it.gender}")
                appendLine("Date of Birth: ${dateFormatter.format(Date(it.dateOfBirth))}")
            }
            appendLine("Monthly Average Yield: ${"%.1f".format(monthlyAvg)} liters/day")

            if (milkEntries.isNotEmpty()) {
                appendLine("\nRecent Milk Yield (last ${milkEntries.size} entries):")
                milkEntries.forEach { entry ->
                    appendLine("  ${dateFormatter.format(Date(entry.date))}: " +
                            "${entry.totalLiters}L total " +
                            "(Morning: ${entry.morningLiters}L, " +
                            "Evening: ${entry.eveningLiters}L)")
                }
            } else {
                appendLine("\nNo milk entries recorded yet.")
            }

            if (vaccinations.isNotEmpty()) {
                appendLine("\nUpcoming Vaccinations:")
                vaccinations.forEach { vac ->
                    appendLine("  ${vac.vaccineName} — due " +
                            dateFormatter.format(Date(vac.scheduledDate)))
                }
            } else {
                appendLine("\nNo upcoming vaccinations scheduled.")
            }
        }
    }

    private fun addMessage(message: ChatMessage) {
        _messages.value = _messages.value + message
    }

    class Factory(
        private val cattleId: Int,
        private val cattleName: String
    ) : ViewModelProvider.AndroidViewModelFactory() {
        fun create(application: Application): AiChatViewModel {
            return AiChatViewModel(application, cattleId, cattleName)
        }
    }
}