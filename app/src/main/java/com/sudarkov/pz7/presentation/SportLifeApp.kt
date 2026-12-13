package com.sudarkov.pz7.presentation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudarkov.pz7.domain.model.Game
import com.sudarkov.pz7.ui.theme.SportLifeTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Назначение: маршрутизация между экранами и показ сетевых ошибок не дольше пяти секунд. Дата создания: 14-12-2026. Номер участника: не указан. */
@Composable
fun SportLifeApp(controller: AppController) {
    LaunchedEffect(controller.error) {
        if (controller.error != null) { delay(5000); controller.clearError() }
    }
    LaunchedEffect(controller.screen) {
        if (controller.screen == AppScreen.SPLASH) { delay(900); controller.showSplashFinished() }
    }
    Box(Modifier.fillMaxSize()) {
        when (controller.screen) {
            AppScreen.SPLASH -> SplashScreen()
            AppScreen.ONBOARDING -> OnboardingScreen(controller)
            AppScreen.REGISTER -> AuthScreen(controller, isRegister = true)
            AppScreen.LOGIN -> AuthScreen(controller, isRegister = false)
            AppScreen.HOME -> HomeScreen(controller)
            AppScreen.SCHEDULE -> ScheduleScreen(controller)
            AppScreen.SUCCESS -> SuccessScreen(controller)
            AppScreen.PRIVACY -> PrivacyScreen(controller)
            AppScreen.AGREEMENT -> InfoScreen("Пользовательское соглашение", "Используя демонстрационное приложение SportLife, пользователь соглашается применять его только для планирования спортивных встреч. Демонстрационная версия не предоставляет медицинских рекомендаций и не гарантирует доступность реального сервера.", controller)
        }
        AnimatedVisibility(controller.error != null, Modifier.align(Alignment.BottomCenter)) {
            Surface(color = Color(0xFFB3261E), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(14.dp).clickable { controller.clearError() }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(controller.error.orEmpty(), Modifier.weight(1f), color = Color.White)
                    Text("✕", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable private fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(Color(0xFF101B2A)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SPORT LIFE", color = Color(0xFFF36B3F), fontSize = 34.sp, fontWeight = FontWeight.Black)
            Text("MOVE • TRAIN • REPEAT", color = Color.White, letterSpacing = 2.sp)
        }
    }
}

@Composable private fun OnboardingScreen(controller: AppController) {
    val titles = listOf("Тренируйся в своём ритме", "Находи единомышленников", "Планируй спортивные встречи")
    val descriptions = listOf("Создавай удобный график и следи за активностью.", "Объединяйся с друзьями и участниками сообщества.", "Выбирай дату, время и публикуй новую игру.")
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Text("SPORT LIFE", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${controller.onboardingPage + 1} / 3", color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(28.dp))
            Text(titles[controller.onboardingPage], style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(12.dp))
            Text(descriptions[controller.onboardingPage], style = MaterialTheme.typography.bodyLarge)
        }
        Column {
            Button(onClick = { controller.nextOnboarding() }, Modifier.fillMaxWidth()) { Text(if (controller.onboardingPage == 2) "Начать" else "Далее") }
            TextButton(onClick = { controller.skipOnboarding() }, Modifier.fillMaxWidth()) { Text("Пропустить приветствие") }
        }
    }
}

@Composable private fun AuthScreen(controller: AppController, isRegister: Boolean) {
    var showPassword by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text(if (isRegister) "Create Account" else "Добро пожаловать", style = MaterialTheme.typography.headlineLarge)
        Text(if (isRegister) "Регистрация в SportLife" else "Войдите в аккаунт", style = MaterialTheme.typography.bodyLarge)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
            Spacer(Modifier.height(22.dp))
            OutlinedTextField(value = controller.email, onValueChange = { controller.email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = controller.password, onValueChange = { controller.password = it }, label = { Text("Пароль") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = { TextButton(onClick = { showPassword = !showPassword }) { Text(if (showPassword) "Скрыть" else "Показать") } })
            Spacer(Modifier.height(18.dp))
            Button(onClick = { if (isRegister) controller.register() else controller.login() }, Modifier.fillMaxWidth()) { Text(if (isRegister) "Зарегистрироваться" else "Войти") }
            TextButton(onClick = { controller.navigate(if (isRegister) AppScreen.LOGIN else AppScreen.REGISTER) }, Modifier.fillMaxWidth()) { Text(if (isRegister) "Уже есть аккаунт? Войти" else "Создать аккаунт") }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = { controller.navigate(AppScreen.PRIVACY) }) { Text("Политика") }
                TextButton(onClick = { controller.navigate(AppScreen.AGREEMENT) }) { Text("Соглашение") }
            }
        }
    }
}

@Composable private fun HomeScreen(controller: AppController) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { controller.drawerOpen = true }) { Text("☰", fontSize = 26.sp) }
                Column(Modifier.weight(1f)) {
                    Text("SPORT LIFE", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Главная", style = MaterialTheme.typography.bodySmall)
                }
                Text("●", color = MaterialTheme.colorScheme.secondary)
            }
            Spacer(Modifier.height(24.dp))
            Text("Привет, ${controller.user?.email?.substringBefore('@') ?: "спортсмен"}!", style = MaterialTheme.typography.headlineLarge)
            Text("Готов к новой игре?", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(22.dp))
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF14263A))) {
                Column(Modifier.padding(22.dp)) {
                    Text("SCHEDULE GAME", color = Color(0xFFFFA17F), fontWeight = FontWeight.Bold)
                    Text("Создай встречу и пригласи друзей", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { controller.navigate(AppScreen.SCHEDULE) }) { Text("Запланировать игру") }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Быстрый доступ", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { controller.navigate(AppScreen.PRIVACY) }) { Text("Политика конфиденциальности (PDF в assets)") }
            TextButton(onClick = { controller.navigate(AppScreen.AGREEMENT) }) { Text("Пользовательское соглашение") }
            controller.lastGame?.let { GameSummary(it) }
            Spacer(Modifier.weight(1f))
            Button(onClick = { controller.navigate(AppScreen.SCHEDULE) }, Modifier.fillMaxWidth()) { Text("＋  Schedule Game") }
        }
        AnimatedVisibility(controller.drawerOpen) {
            Row(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f))) {
                Column(Modifier.fillMaxHeight().width(290.dp).background(MaterialTheme.colorScheme.surface).padding(20.dp)
                    .pointerInput(Unit) { detectHorizontalDragGestures(onHorizontalDrag = { _, drag -> if (drag < -8f) controller.drawerOpen = false }) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Меню", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                        TextButton(onClick = { controller.drawerOpen = false }) { Text("✕") }
                    }
                    listOf("Главная" to AppScreen.HOME, "Schedule Game" to AppScreen.SCHEDULE, "Политика" to AppScreen.PRIVACY, "Соглашение" to AppScreen.AGREEMENT).forEach { (label, target) ->
                        TextButton(onClick = { controller.drawerOpen = false; controller.navigate(target) }, Modifier.fillMaxWidth()) { Text(label) }
                    }
                }
                Spacer(Modifier.fillMaxSize().clickable { controller.drawerOpen = false })
            }
        }
    }
}

@Composable private fun GameSummary(game: Game) {
    Card(Modifier.fillMaxWidth().animateContentSize(), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("Последняя опубликованная игра", style = MaterialTheme.typography.titleMedium)
            Text(game.title)
            Text("${game.date} • ${game.time}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable private fun ScheduleScreen(controller: AppController) {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Schedule Game", style = MaterialTheme.typography.headlineLarge)
        Text("Создай спортивную встречу", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(value = controller.gameTitle, onValueChange = { controller.gameTitle = it }, label = { Text("Название игры") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = {
            DatePickerDialog(context, { _, year, month, day -> controller.gameDate = String.format(Locale.getDefault(), "%02d.%02d.%04d", day, month + 1, year) }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }, Modifier.fillMaxWidth()) { Text(if (controller.gameDate.isBlank()) "Выбрать дату" else "Дата: ${controller.gameDate}") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = {
            TimePickerDialog(context, { _, hour, minute -> controller.gameTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute) }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }, Modifier.fillMaxWidth()) { Text(if (controller.gameTime.isBlank()) "Выбрать время" else "Время: ${controller.gameTime}") }
        Spacer(Modifier.height(18.dp))
        Button(onClick = { controller.publish() }, Modifier.fillMaxWidth()) { Text("Publish") }
        TextButton(onClick = { controller.navigate(AppScreen.HOME) }, Modifier.fillMaxWidth()) { Text("Назад") }
    }
}

@Composable private fun SuccessScreen(controller: AppController) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✓", fontSize = 64.sp, color = MaterialTheme.colorScheme.secondary)
        Text("Success!", style = MaterialTheme.typography.headlineLarge)
        Text("Игра опубликована", style = MaterialTheme.typography.bodyLarge)
        controller.lastGame?.let { Text("${it.title}\n${it.date} • ${it.time}") }
        Spacer(Modifier.height(20.dp))
        Button(onClick = { controller.navigate(AppScreen.HOME) }) { Text("На главную") }
    }
}

@Composable private fun PrivacyScreen(controller: AppController) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Политика конфиденциальности", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        Text("Ознакомьтесь с PDF-документом. Демонстрационная версия использует локальный адаптер и не требует реального пароля.", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(18.dp))
        Button(onClick = {
            runCatching {
                val file = File(context.cacheDir, "privacy_policy.pdf")
                context.assets.open("privacy_policy.pdf").use { input -> file.outputStream().use { output -> input.copyTo(output) } }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                context.startActivity(Intent.createChooser(intent, "Открыть политику"))
            }.onFailure { controller.showError("Не удалось открыть PDF: ${it.message}") }
        }, Modifier.fillMaxWidth()) { Text("Открыть PDF") }
        Spacer(Modifier.weight(1f))
        Button(onClick = { controller.navigate(AppScreen.HOME) }, Modifier.fillMaxWidth()) { Text("Назад") }
    }
}

@Composable private fun InfoScreen(title: String, body: String, controller: AppController) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.weight(1f))
        Button(onClick = { controller.navigate(AppScreen.HOME) }, Modifier.fillMaxWidth()) { Text("Назад") }
    }
}
