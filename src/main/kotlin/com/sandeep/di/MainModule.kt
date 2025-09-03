package com.sandeep.com.sandeep.di

import com.mongodb.kotlin.client.coroutine.MongoClient
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import com.sandeep.com.sandeep.data.MessageDataSourceImpl
import com.sandeep.com.sandeep.room.RoomController
import com.sandeep.data.MessageDatasource
import io.ktor.server.application.*
import org.koin.dsl.module

fun Application.mainModules() = module {
    single<MongoClient> {
        MongoClient.create(
            environment.config.propertyOrNull("ktor.mongo.uri")?.getString()
                ?: throw RuntimeException("Failed to access MongoDB URI.")
        )
    }
    single<MongoDatabase> {
        get<MongoClient>().getDatabase(
            environment.config.property("ktor.mongo.database").getString()
        )
    }
    single<MessageDatasource> {
        MessageDataSourceImpl(get())
    }
    single<RoomController> {
        RoomController(get())
    }
}