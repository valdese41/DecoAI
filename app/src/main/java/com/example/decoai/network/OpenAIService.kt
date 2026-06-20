package com.example.decoai.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object OpenAIService {

    // CLIENTE HTTP
    private val client = OkHttpClient.Builder()

        .connectTimeout(
            60,
            TimeUnit.SECONDS
        )

        .readTimeout(
            120,
            TimeUnit.SECONDS
        )

        .writeTimeout(
            120,
            TimeUnit.SECONDS
        )

        .retryOnConnectionFailure(true)

        .build()

    // GENERAR DISEÑO
    suspend fun generateRoomDesign(
        imageFile: File,
        style: String,
        roomType: String
    ): Bitmap? = withContext(Dispatchers.IO) {

        try {

            val prompt = """
    Redesign this $roomType using the interior design style: $style.

    Keep walls, windows, doors and room structure unchanged.

    Replace furniture, colors, lighting and decoration.

    Ultra realistic interior design render.
    High quality architectural visualization.
""".trimIndent()

            // IMAGEN
            val imageBody =
                imageFile.asRequestBody(
                    "image/jpeg".toMediaType()
                )

            // MULTIPART BODY
            val requestBody =
                MultipartBody.Builder()

                    .setType(MultipartBody.FORM)

                    .addFormDataPart(
                        "model",
                        "gpt-image-1"
                    )

                    .addFormDataPart(
                        "prompt",
                        prompt
                    )

                    .addFormDataPart(
                        "size",
                        "1024x1024"
                    )

                    .addFormDataPart(
                        "image",
                        imageFile.name,
                        imageBody
                    )

                    .build()

            // REQUEST
            val request =
                Request.Builder()

                    .url(
                        "https://api.openai.com/v1/images/edits"
                    )

                    .addHeader(
                        "Authorization",
                        "Bearer ${OpenAIConfig.API_KEY}"
                    )

                    .post(requestBody)

                    .build()

            // RESPONSE
            val response =
                client.newCall(request)
                    .execute()

            val responseBody =
                response.body?.string()

            // LOGS
            Log.d(
                "OPENAI",
                "CODE: ${response.code}"
            )

            Log.d(
                "OPENAI",
                "RESPONSE: $responseBody"
            )

            // VALIDACIÓN
            if (!response.isSuccessful ||
                responseBody == null
            ) {

                return@withContext null
            }

            // JSON
            val json =
                JSONObject(responseBody)

            val data =
                json.getJSONArray("data")

            if (data.length() == 0) {

                return@withContext null
            }

            // BASE64
            val base64Image =
                data.getJSONObject(0)
                    .getString("b64_json")

            // DECODIFICAR
            val imageBytes =
                Base64.decode(
                    base64Image,
                    Base64.DEFAULT
                )

            // BITMAP FINAL
            BitmapFactory.decodeByteArray(
                imageBytes,
                0,
                imageBytes.size
            )

        } catch (e: Exception) {

            e.printStackTrace()

            Log.e(
                "OPENAI_ERROR",
                e.toString()
            )

            null
        }
    }
}

//fun