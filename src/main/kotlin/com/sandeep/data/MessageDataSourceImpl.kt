package com.sandeep.com.sandeep.data

import com.mongodb.client.model.Sorts
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import com.sandeep.com.sandeep.data.model.Message
import com.sandeep.data.MessageDatasource
import kotlinx.coroutines.flow.toList

class MessageDataSourceImpl(
    db: MongoDatabase
) : MessageDatasource {

    private val messages = db.getCollection<Message>("messages")
    override suspend fun getAllMessages(): List<Message> {
        return messages.find()
            .sort(Sorts.descending(Message::timestamp.toString()))
            .toList()
    }

    override suspend fun insertMessage(message: Message) {
        messages.insertOne(message)
    }
}