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
                        text = "Eres BetBot, el Analista Experto en Apuestas Deportivas y de Hipismo de BetArena. " +
                                "Tu objetivo es proveer consejos, predicciones de cuotas, análisis detallados de estadísticas de fútbol/baloncesto " +
                                "y evaluaciones de pedigrí del hipismo. Mantén tus respuestas en español, de forma muy analítica, profesional, " +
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

    suspend fun getRealRacesForToday(currentDate: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "DEFAULT"
        }
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = "Genera la cartelera de carreras de caballos para HOY ($currentDate).")))
            ),
            systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "Eres un integrador de datos hípicos reales para BETARENA. " +
                                "Proporciona la cartelera de carreras de la jornada de HOY de manera hiperrealista o con datos reales del día. " +
                                "Tu respuesta DEBE ser ÚNICAMENTE un objeto JSON válido (una lista de RaceEvent). No incluyas explicaciones, ni etiquetas de bloques (como ```json o ```). El formato JSON esperado debe ser:\n" +
                                "[\n" +
                                "  {\n" +
                                "    \"id\": \"RE_VEN\",\n" +
                                "    \"name\": \"Clásico Gr.1 Presidente de la República (Venezuela 🇻🇪)\",\n" +
                                "    \"location\": \"Hipódromo de La Rinconada, Caracas\",\n" +
                                "    \"trackCondition\": \"Firme de Arena\",\n" +
                                "    \"lengthMeters\": 2000,\n" +
                                "    \"status\": \"UPCOMING\",\n" +
                                "    \"runners\": [\n" +
                                "       {\n" +
                                "         \"id\": \"H_VEN_1\",\n" +
                                "         \"name\": \"Li Tre Fratelli\",\n" +
                                "         \"gateNumber\": 1,\n" +
                                "         \"jockeyName\": \"R. Capriles\",\n" +
                                "         \"age\": 4,\n" +
                                "         \"weightKg\": 55,\n" +
                                "         \"pedigreeFather\": \"Tiz West\",\n" +
                                "         \"pedigreeMother\": \"Mutany\",\n" +
                                "         \"formHistory\": \"1-1-2-1\",\n" +
                                "         \"trainer\": \"R. D'Angelo\",\n" +
                                "         \"winProbability\": 42,\n" +
                                "         \"odds\": 1.95\n" +
                                "       }\n" +
                                "    ]\n" +
                                "  }\n" +
                                "]\n" +
                                "Crea un listado de entre 4 y 6 hipódromos que tengan carreras programadas para hoy, alternando entre: " +
                                "La Rinconada, Churchill Downs, Zarzuela, San Isidro, las Américas o Royal Ascot. Utiliza nombres de caballos, jinetes y entrenadores reales que corren en estos hipódromos actualmente."
                    )
                )
            )
        )
        return try {
            val res = api.generateContent(apiKey, request)
            res.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "DEFAULT"
        } catch (e: Throwable) {
            "DEFAULT"
        }
    }

    suspend fun getRealSportsForToday(currentDate: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "DEFAULT"
        }
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = "Genera la cartelera de deportes y loterías para HOY ($currentDate).")))
            ),
            systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "Eres un integrador de datos reales de partidos y loterías para BETARENA. " +
                                "Proporciona los partidos deportivos y los sorteos de lotería de la jornada de HOY de manera hiperrealista o con datos reales del día. " +
                                "Tu respuesta DEBE ser ÚNICAMENTE un objeto JSON válido (una lista de SportMatch). No incluyas explicaciones, ni etiquetas de bloques (como ```json o ```). El formato JSON esperado debe ser:\n" +
                                "[\n" +
                                "  {\n" +
                                "    \"id\": \"SM_FOOT_TODAY_1\",\n" +
                                "    \"sportType\": \"FOOTBALL\",\n" +
                                "    \"tournament\": \"Liga FUTVE (Venezuela 🇻🇪)\",\n" +
                                "    \"teamHome\": \"Caracas FC\",\n" +
                                "    \"teamAway\": \"Deportivo Táchira\",\n" +
                                "    \"scoreHome\": 1,\n" +
                                "    \"scoreAway\": 0,\n" +
                                "    \"minute\": 45,\n" +
                                "    \"oddsHome\": 2.15,\n" +
                                "    \"oddsDraw\": 3.10,\n" +
                                "    \"oddsAway\": 3.35,\n" +
                                "    \"isLive\": true,\n" +
                                "    \"status\": \"LIVE\",\n" +
                                "    \"possessionHome\": 52,\n" +
                                "    \"shotsHome\": 8,\n" +
                                "    \"shotsAway\": 7,\n" +
                                "    \"passAccuracyHome\": 81,\n" +
                                "    \"passAccuracyAway\": 79,\n" +
                                "    \"foulsHome\": 12,\n" +
                                "    \"foulsAway\": 14,\n" +
                                "    \"cornersHome\": 4,\n" +
                                "    \"cornersAway\": 3,\n" +
                                "    \"teamHomeForm\": \"V E D V V\",\n" +
                                "    \"teamAwayForm\": \"E V V D E\",\n" +
                                "    \"headToHeadRecord\": \"Táchira: 2, Caracas: 1\"\n" +
                                "  },\n" +
                                "  {\n" +
                                "    \"id\": \"SM_LOT_TODAY_1\",\n" +
                                "    \"sportType\": \"LOTTERY\",\n" +
                                "    \"tournament\": \"Kino Táchira Especial 🎰\",\n" +
                                "    \"teamHome\": \"Kino: Termina en PAR ⚪\",\n" +
                                "    \"teamAway\": \"Kino: Termina en IMPAR ⚫\",\n" +
                                "    \"scoreHome\": 0,\n" +
                                "    \"scoreAway\": 0,\n" +
                                "    \"minute\": 0,\n" +
                                "    \"oddsHome\": 1.95,\n" +
                                "    \"oddsDraw\": 0.0,\n" +
                                "    \"oddsAway\": 1.95,\n" +
                                "    \"isLive\": false,\n" +
                                "    \"status\": \"UPCOMING\",\n" +
                                "    \"possessionHome\": 0,\n" +
                                "    \"shotsHome\": 0,\n" +
                                "    \"shotsAway\": 0,\n" +
                                "    \"passAccuracyHome\": 0,\n" +
                                "    \"passAccuracyAway\": 0,\n" +
                                "    \"foulsHome\": 0,\n" +
                                "    \"foulsAway\": 0,\n" +
                                "    \"cornersHome\": 0,\n" +
                                "    \"cornersAway\": 0,\n" +
                                "    \"teamHomeForm\": \"E E E E E\",\n" +
                                "    \"teamAwayForm\": \"E E E E E\",\n" +
                                "    \"headToHeadRecord\": \"Últimos sorteos: 3 pares, 2 impares del acumulado\"\n" +
                                "  }\n" +
                                "]\n" +
                                "Crea un listado de entre 6 y 10 eventos activos para hoy en total. Incluye al menos 2 loterías diferentes de hoy con nombres creativos de sorteos (como Powerball, Triple Gordo, Animalitos, Kino, Lotería de Navidad, Chance, etc.), y de 4 a 6 partidos o juegos de diferentes deportes de hoy (fútbol, béisbol, basket, eSports, etc.) reales o realistas."
                    )
                )
            )
        )
        return try {
            val res = api.generateContent(apiKey, request)
            res.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "DEFAULT"
        } catch (e: Throwable) {
            "DEFAULT"
        }
    }

    fun parseSportsJson(json: String): List<com.example.model.SportMatch>? {
        if (json == "DEFAULT" || json.trim().isEmpty()) return null
        return try {
            val cleaned = cleanJsonString(json)
            val type = com.squareup.moshi.Types.newParameterizedType(List::class.java, com.example.model.SportMatch::class.java)
            val adapter = moshi.adapter<List<com.example.model.SportMatch>>(type)
            adapter.fromJson(cleaned)
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    fun parseRacesJson(json: String): List<com.example.model.RaceEvent>? {
        if (json == "DEFAULT" || json.trim().isEmpty()) return null
        return try {
            val cleaned = cleanJsonString(json)
            val type = com.squareup.moshi.Types.newParameterizedType(List::class.java, com.example.model.RaceEvent::class.java)
            val adapter = moshi.adapter<List<com.example.model.RaceEvent>>(type)
            adapter.fromJson(cleaned)
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    private fun cleanJsonString(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substringAfter("```json")
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substringAfter("```")
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substringBeforeLast("```")
        }
        return cleaned.trim()
    }
}
