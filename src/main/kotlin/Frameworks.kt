package com.sandeep

import com.sandeep.com.sandeep.di.mainModules
import io.ktor.server.application.*
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureFrameworks() {
    install(Koin) {
        slf4jLogger()
        modules(
            mainModules()
        )
    }
}
