package com.sandeep.com.sandeep.room

import com.sandeep.com.sandeep.data.model.Message
import com.sandeep.data.MessageDatasource
import io.ktor.websocket.*
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

class RoomController(
    private val messageDatasource: MessageDatasource
) {

    private val members = ConcurrentHashMap<String, Member>()

    fun onJoin(
        userName: String,
        sessionId: String,
        socket: WebSocketSession
    ) {
        if (members.containsKey(userName)) {
            throw MemberAlreadyExistsException()
        }
        members[userName] = Member(
            userName = userName,
            sessionId = sessionId,
            socket = socket
        )
    }

    suspend fun sendMessage(senderUserName: String, message: String) {
        members.values.forEach { member ->
            val messageEntity = Message(
                text = message,
                userName = senderUserName,
                timestamp = System.currentTimeMillis()
            )
            messageDatasource.insertMessage(messageEntity)
            val parsedText = Json.encodeToString(messageEntity)
            member.socket.send(Frame.Text(parsedText))
        }
    }

    suspend fun getAllMessages() = messageDatasource.getAllMessages()

    suspend fun tryDisconnect(userName: String) {
        members[userName]?.socket?.close()
        if (members.containsKey(userName)) members.remove(userName)
    }
}