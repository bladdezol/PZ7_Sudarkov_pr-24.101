package com.sudarkov.pz7.data.repository

import com.sudarkov.pz7.data.remote.RestApiService
import com.sudarkov.pz7.domain.model.Game
import com.sudarkov.pz7.domain.model.User
import com.sudarkov.pz7.domain.repository.AuthRepository
import com.sudarkov.pz7.domain.repository.GameRepository

/** Назначение: реализация доменного контракта аутентификации через REST API. Дата создания: 14-12-2026. Номер участника: не указан. */
class AuthRepositoryImpl(private val api: RestApiService) : AuthRepository {
    override fun register(email: String, password: String): User = api.register(email, password)
    override fun login(email: String, password: String): User = api.login(email, password)
}

/** Назначение: реализация доменного контракта игр через REST API. Дата создания: 14-12-2026. Номер участника: не указан. */
class GameRepositoryImpl(private val api: RestApiService) : GameRepository {
    override fun publish(game: Game): Game = api.publishGame(game)
    override fun all(): List<Game> = api.getGames()
}
