package com.sandeep.com.sandeep.session

import kotlinx.serialization.Serializable

@Serializable
data class ChatSession(
    val userName: String,
    val sessionId: String
)
