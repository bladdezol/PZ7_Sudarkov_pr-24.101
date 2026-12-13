package com.sudarkov.pz7.domain.usecase

import com.sudarkov.pz7.domain.model.Game
import com.sudarkov.pz7.domain.model.User
import com.sudarkov.pz7.domain.repository.AuthRepository
import com.sudarkov.pz7.domain.repository.GameRepository

/** Назначение: сценарий регистрации пользователя. Дата создания: 14-12-2026. Номер участника: не указан. */
class RegisterUserUseCase(private val repository: AuthRepository) {
    operator fun invoke(email: String, password: String): User = repository.register(email, password)
}

/** Назначение: сценарий входа пользователя. Дата создания: 14-12-2026. Номер участника: не указан. */
class LoginUserUseCase(private val repository: AuthRepository) {
    operator fun invoke(email: String, password: String): User = repository.login(email, password)
}

/** Назначение: сценарий публикации новой игры. Дата создания: 14-12-2026. Номер участника: не указан. */
class PublishGameUseCase(private val repository: GameRepository) {
    operator fun invoke(game: Game): Game = repository.publish(game)
}
