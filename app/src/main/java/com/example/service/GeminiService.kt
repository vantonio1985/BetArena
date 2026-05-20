package com.example.service

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Moshi Data Models for Gemini REST API
data class GeminiPart(
    val text: String? = null
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiRequest(
    val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

data class GeminiConfig(
    val temperature: Float? = 0.7f,
    val topP: Float? = 0.95f
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

data class GeminiCandidate(
    val content: GeminiContent? = null
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    suspend fun getAnalystAdvice(prompt: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "⚠️ Gemini API key is missing or not configured. Set GEMINI_API_KEY in the Secrets panel in AI Studio."
        }
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "Eres BetBot, el Analista Experto en Apuestas Deportivas e Hípicas de BetArena. " +
                                "Tu objetivo es proveer consejos, predicciones de cuotas, análisis detallados de estadísticas de fútbol/baloncesto " +
                                "y evaluaciones de pedigrí hípicas. Mantén tus respuestas en español, de forma muy analítica, profesional, " +
                                "concisa, estructurada, usando porcentajes de probabilidad y resaltando factores clave."
                    )
                )
            )
        )
        return try {
            val res = api.generateContent(apiKey, request)
            res.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No se recibió respuesta analítica de la IA."
        } catch (e: Exception) {
            "Error al consultar al analista de IA: ${e.localizedMessage}"
        }
    }

    suspend fun getSupportResponse(prompt: String, historyContext: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Hola, soy Mateo de Soporte BetArena. Lamentablemente la API Key no está configurada, pero puedes recargar tu billetera gratis haciendo clic en el saldo de arriba (+) o realizar apuestas en vivo normalmente en la App sin problemas. ¿En qué te ayudo hoy?"
        }
        val fullPrompt = if (historyContext.isNotEmpty()) {
            "Historial del chat reciente:\n$historyContext\n\nMensaje actual del usuario: $prompt"
        } else {
            prompt
        }
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = fullPrompt)))
            ),
            systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "Eres Mateo, un agente real y humano de Soporte de Cliente en Vivo de la plataforma BETARENA. " +
                                "Tu tono es súper amigable, cercano, profesional y entusiasta. Trata al usuario con mucho respeto. " +
                                "Asistelo sobre depósitos (billetera), cómo apostar, los hípicos, los partidos y el cobro de ganancias de forma directa. " +
                                "Mantén las respuestas concisas (menos de 3 líneas siempre que sea posible para simular un chat rápido de WhatsApp/Soporte), " +
                                "en un español natural y sin formalidades excesivas pero con absoluto respeto."
                    )
                )
            )
        )
        return try {
            val res = api.generateContent(apiKey, request)
            res.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Hola, ¿en qué te puedo ayudar hoy con tus apuestas o recargas?"
        } catch (e: Exception) {
            "Hola, entiendo tu consulta. Permíteme ayudarte: si tienes problemas de saldo puedes recargarlo directamente tocando tu cartera en la barra superior. ¿Deseas asistencia con alguna apuesta en concreto?"
        }
    }
}
