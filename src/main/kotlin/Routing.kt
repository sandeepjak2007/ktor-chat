package com.sandeep

import com.sandeep.com.sandeep.room.RoomController
import com.sandeep.com.sandeep.routes.chatRoute
import com.sandeep.com.sandeep.routes.getAllMessages
import io.ktor.server.application.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

fun Application.configureRouting() {
    val roomController by inject<RoomController>()
    install(RoutingRoot) {
        chatRoute(roomController)
        getAllMessages(roomController)
    }
}
