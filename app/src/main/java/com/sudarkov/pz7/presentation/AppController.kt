package com.sudarkov.pz7.presentation

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sudarkov.pz7.domain.model.Game
import com.sudarkov.pz7.domain.model.User
import com.sudarkov.pz7.domain.usecase.LoginUserUseCase
import com.sudarkov.pz7.domain.usecase.PublishGameUseCase
import com.sudarkov.pz7.domain.usecase.RegisterUserUseCase

enum class AppScreen { SPLASH, ONBOARDING, REGISTER, LOGIN, HOME, SCHEDULE, SUCCESS, PRIVACY, AGREEMENT }

/**
 * Назначение: контроллер состояния экранов и пользовательских сценариев приложения.
 * Дата создания: 14-12-2026. Номер участника: не указан.
 */
class AppController(
    context: Context,
    private val registerUser: RegisterUserUseCase,
    private val loginUser: LoginUserUseCase,
    private val publishGame: PublishGameUseCase
) {
    private val prefs = context.getSharedPreferences("sport_life_state", Context.MODE_PRIVATE)
    private fun initialScreen(): AppScreen {
        if (!prefs.getBoolean("onboarding_done", false)) return AppScreen.SPLASH
        return runCatching { AppScreen.valueOf(prefs.getString("last_screen", AppScreen.HOME.name) ?: AppScreen.HOME.name) }.getOrDefault(AppScreen.HOME)
    }
    var screen by mutableStateOf(initialScreen()); private set
    var onboardingPage by mutableStateOf(0); private set
    var drawerOpen by mutableStateOf(false)
    var email by mutableStateOf(prefs.getString("email", "") ?: "")
    var password by mutableStateOf("")
    var gameTitle by mutableStateOf("Вечерняя тренировка")
    var gameDate by mutableStateOf("")
    var gameTime by mutableStateOf("")
    var error by mutableStateOf<String?>(null); private set
    var user by mutableStateOf<User?>(null); private set
    var lastGame by mutableStateOf<Game?>(null); private set

    /** Сохраняет последний экран, чтобы восстановить его при следующем запуске. */
    fun navigate(target: AppScreen) {
        screen = target
        prefs.edit().putString("last_screen", target.name).putString("email", email).apply()
    }
    fun showSplashFinished() { navigate(if (prefs.getBoolean("onboarding_done", false)) initialScreenAfterSplash() else AppScreen.ONBOARDING) }
    private fun initialScreenAfterSplash(): AppScreen = runCatching { AppScreen.valueOf(prefs.getString("last_screen", AppScreen.HOME.name) ?: AppScreen.HOME.name) }.getOrDefault(AppScreen.HOME)
    fun nextOnboarding() { if (onboardingPage < 2) onboardingPage++ else finishOnboarding() }
    fun skipOnboarding() = finishOnboarding()
    private fun finishOnboarding() { prefs.edit().putBoolean("onboarding_done", true).apply(); navigate(AppScreen.REGISTER) }
    fun register() {
        if (!EMAIL_PATTERN.matches(email)) { showError("Введите email в формате name@domain.ru (только строчные буквы и цифры)"); return }
        if (password.length < 6) { showError("Пароль должен содержать не менее 6 символов"); return }
        runCatching { registerUser(email, password) }.onSuccess { user = it; prefs.edit().putBoolean("onboarding_done", true).apply(); navigate(AppScreen.HOME) }.onFailure { showError(it.message ?: "Ошибка регистрации") }
    }
    fun login() {
        if (!EMAIL_PATTERN.matches(email)) { showError("Проверьте адрес электронной почты"); return }
        runCatching { loginUser(email, password) }.onSuccess { user = it; navigate(AppScreen.HOME) }.onFailure { showError(it.message ?: "Ошибка входа") }
    }
    fun publish() {
        if (gameTitle.isBlank()) { showError("Введите название игры"); return }
        if (gameDate.isBlank() || gameTime.isBlank()) { showError("Выберите дату и время"); return }
        runCatching { publishGame(Game(gameTitle.trim(), gameDate, gameTime)) }
            .onSuccess { lastGame = it; navigate(AppScreen.SUCCESS) }
            .onFailure { showError(it.message ?: "Не удалось сохранить игру") }
    }
    fun showError(message: String) { error = message }
    fun clearError() { error = null }
    companion object { private val EMAIL_PATTERN = Regex("^[a-z0-9]+@[a-z0-9]+\\.[a-z]{2,}$") }
}
