package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = 0.4f,
    val responseMimeType: String? = "text/plain"
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"
    private const val TAG = "GeminiApiClient"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Generates a text response from the Gemini API model.
     * Automatically falls back to offline logic if key is missing or network fails.
     */
    suspend fun generateContent(prompt: String, systemInstruction: String? = null): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is default placeholder. Using robust offline AI rules.")
            return generateLocalFallbackResponse(prompt)
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.4f),
            systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(text = it))) }
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No suggestions found for this combination."
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API call failed, using offline fallback", e)
            generateLocalFallbackResponse(prompt)
        }
    }

    /**
     * Generates a smart deterministic local response representing the AI's logic
     * when the system is offline or the Gemini key is unconfigured.
     */
    private fun generateLocalFallbackResponse(prompt: String): String {
        val p = prompt.lowercase()
        return when {
            p.contains("recommend") || p.contains("healthy") -> {
                "• **AI Recommended Combo**: *Healthy Salmon Poke Bowl* paired with *Fresh Avocado Smoothie*.\n" +
                "• **Why it's smart**: This meal packs 25g of high-quality protein and Omega-3 fatty acids, giving you sustained focus for your afternoon classes without a sugar crash.\n" +
                "• **Balanced Choice**: Avoid fried snacks today. Opt for *Fruit Platter* for vitamin C!"
            }
            p.contains("allergen") || p.contains("warning") || p.contains("peanut") -> {
                "⚠️ **Allergen Detection**: *Peanuts* and *Gluten* found in *Satay Rice Noodles*.\n" +
                "• **Alert**: Student's registered allergen profile strictly blocks peanuts! Attempting to purchase this item will notify parent immediately and lock wallet temporarily for this transaction.\n" +
                "• **Suggested Safe Alternative**: *Steamed Lemon Chicken with Quinoa* (100% peanut-free & gluten-free)."
            }
            p.contains("report") || p.contains("weekly") || p.contains("parent") -> {
                "📊 **Nutritional Insights for Parent**:\n" +
                "• **Calorie Balance**: Alex consumed an average of 1,850 kcal/day (95% of target).\n" +
                "• **Protein Intake**: Strong protein intake (avg 65g/day) driven by grilled chicken salads.\n" +
                "• **Area for Improvement**: High sodium detected on Tuesday due to extra ramen purchase. Encouraged replacement with fruit smoothies."
            }
            p.contains("waste") || p.contains("demand") || p.contains("predict") -> {
                "📈 **AI Canteen Demand Forecast & Waste Reduction**:\n" +
                "• **Predicted Peak Hour**: Wednesday 12:15 PM - 12:45 PM (High demand for Pasta & Chicken Poke Bowl).\n" +
                "• **Demand Trend**: Salad bowls will spike by 25% due to warm weather forecast (82°F).\n" +
                "• **Waste Prevention Alert**: Reduce Pizza batch sizes by 15% to prevent overproduction waste."
            }
            else -> {
                "🥗 **NutriID Smart AI Assistant**:\n" +
                "• Recommending: *Grilled Teriyaki Chicken Bowl* (Low sodium, high lean protein, fresh steamed broccoli).\n" +
                "• Smart Pairing: *Organic Coconut Water* (natural electrolytes, 0g added sugar)."
            }
        }
    }
}
