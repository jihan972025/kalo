package com.kalo.api

import retrofit2.Response
import retrofit2.http.*

interface GLMApiService {
    @POST("api/paas/v4/chat/completions")
    suspend fun analyzeImage(
        @Header("Authorization") authorization: String,
        @Body request: GLMRequest
    ): Response<GLMResponse>
}

data class GLMRequest(
    val model: String,
    val messages: List<GLMMessage>,
    val max_tokens: Int = 1024,
    val temperature: Double = 0.7
)

data class GLMMessage(
    val role: String,
    val content: List<ContentPart>
)

data class ContentPart(
    val type: String,
    val text: String? = null,
    val image_url: ImageUrl? = null
)

data class ImageUrl(
    val url: String
)

data class GLMResponse(
    val choices: List<Choice>,
    val created: Long,
    val id: String,
    val model: String,
    val usage: Usage
)

data class Choice(
    val finish_reason: String,
    val index: Int,
    val message: Message
)

data class Message(
    val content: String,
    val role: String
)

data class Usage(
    val completion_tokens: Int,
    val prompt_tokens: Int,
    val total_tokens: Int
)
