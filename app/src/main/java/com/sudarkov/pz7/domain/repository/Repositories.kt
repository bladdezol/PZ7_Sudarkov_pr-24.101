package com.sudarkov.pz7.domain.repository

import com.sudarkov.pz7.domain.model.Game
import com.sudarkov.pz7.domain.model.User

/** Назначение: контракт операций регистрации и авторизации. Дата создания: 14-12-2026. Номер участника: не указан. */
interface AuthRepository {
    fun register(email: String, password: String): User
    fun login(email: String, password: String): User
}

/** Назначение: контракт хранения опубликованных игр. Дата создания: 14-12-2026. Номер участника: не указан. */
interface GameRepository {
    fun publish(game: Game): Game
    fun all(): List<Game>
}
