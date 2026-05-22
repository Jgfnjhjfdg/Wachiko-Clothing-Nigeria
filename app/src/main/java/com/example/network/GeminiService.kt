package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object GeminiService {
    private const val TAG = "GeminiService"
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private const val MODEL_NAME = "gemini-3.5-flash"

    // Helper to call Direct REST API for Gemini Content Generation
    suspend fun getStylingAdvice(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is placeholder. Using smart offline fashion model advice.")
            return@withContext getLocalFallbackAdvice(prompt)
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"

        val systemInstruction = "You are the Head Designer and Royal Style Consultant at Wachiko Clothing, high-end bespoke Northern Nigerian fashion house. Suggest traditional Northern styles (Babban Riga, Kaftans, Senators, Jalabiyas), specific premium fabric matches (Atiku, Brocade, cashmere), elegant color combinations (e.g., matching Fula caps), and embroidery choices. Be extremely polite, respectful, and articulate, using royal and luxurious terminology."

        // Build request payload using standard JSONObject to avoid compiling serializable models if plugins miss
        try {
            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemInstruction)
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                })
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Unsuccessful API Call: ${response.code} $errBody")
                    return@withContext "Ah, we met a slight network issue at the tailoring workshop, but here is a royal recommendation:\n\n${getLocalFallbackAdvice(prompt)}"
                }

                val responseStr = response.body?.string() ?: ""
                val responseObj = JSONObject(responseStr)
                val candidates = responseObj.getJSONArray("candidates")
                if (candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.getJSONObject("content")
                    val parts = contentObj.getJSONArray("parts")
                    if (parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).getString("text")
                    }
                }
                return@withContext "Wachiko tailoring consultant is carefully reviewing your request. Please select your fabrics and check back shortly!"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini Call: ${e.message}", e)
            return@withContext "Dear Client, our atelier is currently fully booked with Eid orders, but here is an premium design pairing matched by our masters:\n\n${getLocalFallbackAdvice(prompt)}"
        }
    }

    // High quality local fallback logic based on key traditional words detected to make it responsive & premium offline!
    private fun getLocalFallbackAdvice(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("wedding") || lower.contains("marriage") || lower.contains("groom") -> {
                """
                👑 **Royal Wachiko Wedding Consultation** 👑
                
                For high-density wedding ceremonies (especially as the Groom or an honored guest), we recommend **The Royal Imperial Babban Riga** in a classic shade of **Royal White or Rich Cream Brocade**.
                
                **Fabric:** Hand-selected 8 Yards Premium Swiss Shadda or Royal Jacquard Brocade.
                **Embroidery:** *Sarki Diamond Heavy Stitch* in bright gold silk thread or ivory tone-on-tone.
                **Fula (Cap) Match:** A hand-woven beige and golden Fula, matching the embroidery tone.
                **Accessories:** Soft leather matching slippers (Sandalen) and a premium wrist watch to signify premium poise.
                """.trimIndent()
            }
            lower.contains("eid") || lower.contains("sallah") || lower.contains("holiday") -> {
                """
                ✨ **Wachiko Sallah / Eid Festival Outfit Guide** ✨
                
                Eid calls for celebration, family gatherings, and vibrant respect of culture. We suggest the **Prestige Kaftan** or a lightweight **Sultan Ceremonial Jalabiya**.
                
                **Fabric:** Pure Polish Cashmere Wool-blend or highly comfortable Egyptian Cotton.
                **Color Pick:** Deep Emerald Green, Turquoise, or Royal Midnight Blue.
                **Embroidery:** *Hausa Knot Collar Embroidery* in gold or matching thread.
                **Fula Match:** High-profile matching green woven Fula (cap) with white accents.
                """.trimIndent()
            }
            lower.contains("casual") || lower.contains("relax") || lower.contains("friday") || lower.contains("prayer") -> {
                """
                🕌 **Friday Jumu'ah & Casual Friday Prestige Guide** 🕌
                
                For Friday congregation and casual elegance, comfort should harmonize with respectful styling. We highly suggest **The Sokoto Senator Suit** or our **Ceremonial Jalabiya**.
                
                **Fabric:** Lightweight Polish Atiku or Egyptian Linen.
                **Color Style:** Cool Slate Grey, Navy Blue, or Soft Sand-Dune Beige.
                **Embroidery:** *Sleek Modern Border* on the placket and cuffs.
                **Fula Match:** Simple hand-woven blue or charcoal grey Fula for elegant posture.
                """.trimIndent()
            }
            else -> {
                """
                🌟 **Wachiko Bespoke Fashion Stylist Selection** 🌟
                
                Thank you for consulting Wachiko Clothing. Our royal recommendation is a tailored **Kaftan Prestige** in our highly sought-after **Midnight Blue Shadda** or **Cool Sand-Dune Beige**.
                
                **Highlights:**
                - Fit: Custom tailored slim-shoulder style, perfect for matching your measurements profile.
                - Embroidery: Contrast Hausa knot stitching along the neckline.
                - Fula Cap: Handcrafted matching crown cap with ivory accents.
                - occasion suitability: Highly versatile, perfect for business meetings, events, and everyday excellence.
                """.trimIndent()
            }
        }
    }
}
