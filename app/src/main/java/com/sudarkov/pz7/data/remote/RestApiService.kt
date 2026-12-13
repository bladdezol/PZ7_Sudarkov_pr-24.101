package com.sudarkov.pz7.data.remote

import com.sudarkov.pz7.domain.model.Game
import com.sudarkov.pz7.domain.model.User
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Назначение: абстракция REST API SaaS-бэкенда; UI и domain не зависят от HTTP-библиотеки.
 * Дата создания: 14-12-2026. Номер участника: не указан.
 */
interface RestApiService {
    fun register(email: String, password: String): User
    fun login(email: String, password: String): User
    fun publishGame(game: Game): Game
    fun getGames(): List<Game>
}

/** Назначение: локальная реализация API для автономной демонстрации без ключей и сервера. Дата создания: 14-12-2026. Номер участника: не указан. */
class DemoRestApiService : RestApiService {
    private val users = mutableMapOf<String, String>()
    private val games = mutableListOf<Game>()
    override fun register(email: String, password: String): User {
        if (users.containsKey(email)) throw IllegalStateException("Пользователь уже зарегистрирован")
        users[email] = password
        return User(email)
    }
    override fun login(email: String, password: String): User {
        val saved = users[email]
        if (saved != null && saved != password) throw IllegalArgumentException("Неверный пароль")
        if (saved == null) users[email] = password
        return User(email)
    }
    override fun publishGame(game: Game): Game { games.add(game); return game }
    override fun getGames(): List<Game> = games.toList()
}

/**
 * Назначение: HTTP-адаптер для подключения реального SaaS REST API.
 * Перед использованием задайте настоящий baseUrl и согласуйте JSON-контракт с сервером.
 * Дата создания: 14-12-2026. Номер участника: не указан.
 */
class HttpRestApiService(private val baseUrl: String) : RestApiService {
    private fun post(path: String, body: JSONObject): JSONObject {
        val connection = (URL("${baseUrl.trimEnd('/')}/$path").openConnection() as HttpURLConnection)
        connection.requestMethod = "POST"
        connection.connectTimeout = 7000
        connection.readTimeout = 7000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        connection.disconnect()
        if (code !in 200..299) throw IOException("Ошибка сервера HTTP $code: $response")
        return if (response.isBlank()) JSONObject() else JSONObject(response)
    }
    override fun register(email: String, password: String): User = User(post("auth/register", JSONObject().put("email", email).put("password", password)).optString("email", email))
    override fun login(email: String, password: String): User = User(post("auth/login", JSONObject().put("email", email).put("password", password)).optString("email", email))
    override fun publishGame(game: Game): Game {
        post("games", JSONObject().put("title", game.title).put("date", game.date).put("time", game.time))
        return game
    }
    override fun getGames(): List<Game> = emptyList()
}
