# 💬 Ktor Chat Application

A real-time **chat backend** built using:

- [Ktor 3.x](https://ktor.io/) – server framework  
- [MongoDB Coroutine Driver](https://www.mongodb.com/docs/drivers/kotlin/) – database  
- [Koin](https://insert-koin.io/) – dependency injection  
- [WebSockets](https://ktor.io/docs/websocket.html) – real-time communication  
- [Sessions](https://ktor.io/docs/sessions.html) – session management  
- [Logback](https://logback.qos.ch/) – logging  

---

## ⚙️ Prerequisites

- **JDK 17+**  
- **Gradle** (wrapper included)  
- **MongoDB** running locally or remotely  

---

## 🛠️ Configuration

Add MongoDB settings in `application.conf`:

```hocon
ktor {
  deployment {
    port = 8080
  }
  mongo {
    uri = "mongodb://localhost:27017"
    database = "chatdb"
  }
}
````

---

## ▶️ Running the Server

```bash
./gradlew run
```

Server will start at:

```
http://localhost:8080
```

---

## 📦 Dependency Injection (Koin Modules)

```kotlin
fun Application.mainModules() = module {
    single<MongoClient> {
        MongoClient.create(
            environment.config.propertyOrNull("ktor.mongo.uri")?.getString()
                ?: error("MongoDB URI missing")
        )
    }
    single<MongoDatabase> {
        get<MongoClient>().getDatabase(
            environment.config.property("ktor.mongo.database").getString()
        )
    }
    single<MessageDatasource> { MessageDataSourceImpl(get()) }
    single<RoomController> { RoomController(get()) }
}
```

---

## 💾 MongoDB Operations

```kotlin
class MessageDataSourceImpl(db: MongoDatabase) : MessageDatasource {
    private val messages = db.getCollection<Message>("messages")

    override suspend fun getAllMessages(): List<Message> =
        messages.find()
            .sort(Sorts.descending("timestamp"))
            .toList()

    override suspend fun insertMessage(message: Message) {
        messages.insertOne(message)
    }
}
```

---

## 📡 Routes

### 🔹 WebSocket Chat

```kotlin
fun Route.chatRoute(roomController: RoomController) {
    webSocket("/chat-socket") {
        val session = call.sessions.get<ChatSession>()
        if (session == null) {
            close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "No Sessions"))
            return@webSocket
        }
        try {
            roomController.onJoin(session.userName, session.sessionId, this)
            incoming.consumeEach { frame ->
                if (frame is Frame.Text) {
                    roomController.sendMessage(session.userName, frame.readText())
                }
            }
        } catch (e: MemberAlreadyExistsException) {
            call.respond(HttpStatusCode.Conflict)
        } finally {
            roomController.tryDisconnect(session.userName)
        }
    }
}
```

### 🔹 REST API

```kotlin
fun Route.getAllMessages(roomController: RoomController) {
    get("/messages") {
        call.respond(HttpStatusCode.OK, roomController.getAllMessages())
    }
}
```

---

## 🔐 Security (Sessions)

```kotlin
fun Application.configureSecurity() {
    install(Sessions) {
        cookie<ChatSession>("SESSION")
    }
    intercept(ApplicationCallPipeline.Plugins) {
        if (call.sessions.get<ChatSession>() == null) {
            val userName = call.parameters["userName"] ?: "Guest"
            call.sessions.set(ChatSession(userName, generateNonce()))
        }
    }
}
```

---

## 📌 API Endpoints

| Method | Endpoint       | Description                                   |
| ------ | -------------- | --------------------------------------------- |
| `WS`   | `/chat-socket` | WebSocket for sending/receiving chat messages |
| `GET`  | `/messages`    | Fetch all chat messages (latest first)        |

---
## Screenshot
![screen-shot.png](screen-shot.png)

## 🚀 Features

* Real-time communication using WebSockets
* Persistent storage in MongoDB
* REST API to fetch chat history
* Session-based user tracking
* Modular design with Koin DI
---

## Learned From Phillip
https://www.youtube.com/watch?v=Wa-e3IsNEeo
