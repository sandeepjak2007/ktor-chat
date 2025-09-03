package com.sandeep.data

import com.sandeep.com.sandeep.data.model.Message

interface MessageDatasource {

    suspend fun getAllMessages(): List<Message>

    suspend fun insertMessage(message: Message)
}