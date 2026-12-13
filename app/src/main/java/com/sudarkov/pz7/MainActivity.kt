package com.sudarkov.pz7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sudarkov.pz7.data.remote.DemoRestApiService
import com.sudarkov.pz7.data.repository.AuthRepositoryImpl
import com.sudarkov.pz7.data.repository.GameRepositoryImpl
import com.sudarkov.pz7.domain.usecase.LoginUserUseCase
import com.sudarkov.pz7.domain.usecase.PublishGameUseCase
import com.sudarkov.pz7.domain.usecase.RegisterUserUseCase
import com.sudarkov.pz7.presentation.AppController
import com.sudarkov.pz7.presentation.SportLifeApp
import com.sudarkov.pz7.ui.theme.SportLifeTheme

/** Назначение: точка входа Android-приложения и сборка зависимостей слоёв. Дата создания: 14-12-2026. Номер участника: не указан. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val api = DemoRestApiService()
        val authRepository = AuthRepositoryImpl(api)
        val gameRepository = GameRepositoryImpl(api)
        val controller = AppController(this, RegisterUserUseCase(authRepository), LoginUserUseCase(authRepository), PublishGameUseCase(gameRepository))
        setContent { SportLifeTheme { SportLifeApp(controller) } }
    }
}
