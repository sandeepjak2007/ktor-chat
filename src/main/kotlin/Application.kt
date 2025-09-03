package com.sandeep

import com.sandeep.com.sandeep.configureSockets
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureFrameworks()
    configureSerialization()
    configureMonitoring()
    configureSecurity()
    configureSockets()
    configureRouting()
}
