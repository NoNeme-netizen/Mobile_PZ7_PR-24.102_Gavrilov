package com.example.pz7_pr_24102_gavrilov

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Основной цвет приложения.
val Pink = Color(0xFFFF4770)

/**
 * Главная Activity приложения.
 *
 * Назначение: запускает интерфейс приложения.
 * Дата создания: укажите дату.
 * Автор: укажите номер участника.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val settings = getSharedPreferences(
            "game_app_settings",
            MODE_PRIVATE
        )

        setContent {
            MaterialTheme {
                GameApp(
                    onboardingShown = settings.getBoolean(
                        "onboarding_was_shown",
                        false
                    ),
                    saveOnboardingShown = {
                        settings.edit()
                            .putBoolean("onboarding_was_shown", true)
                            .apply()
                    }
                )
            }
        }
    }
}

/**
 * Управляет переходами между экранами.
 *
 * @param onboardingShown Показывалось ли приветствие раньше.
 * @param saveOnboardingShown Сохраняет завершение приветствия.
 */
@Composable
fun GameApp(
    onboardingShown: Boolean,
    saveOnboardingShown: () -> Unit
) {
    var screen by remember { mutableStateOf("splash") }
    var page by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(1500)

        screen = if (onboardingShown) {
            "registration"
        } else {
            "onboarding"
        }
    }

    when (screen) {
        "splash" -> SplashScreen()

        "onboarding" -> OnboardingScreen(
            page = page,
            onNext = {
                if (page < 2) {
                    page++
                } else {
                    saveOnboardingShown()
                    screen = "registration"
                }
            },
            onSkip = {
                saveOnboardingShown()
                screen = "registration"
            }
        )

        "registration" -> RegistrationScreen(
            onRegister = { screen = "home" },
            onLogin = { screen = "login" }
        )

        "login" -> LoginScreen(
            onLogin = { screen = "home" },
            onRegister = { screen = "registration" }
        )

        "home" -> HomeScreen()
    }
}

/**
 * Показывает начальную заставку.
 */
@Composable
fun SplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Pink),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "GAMETIME",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "CONNECT WITH YOUR REALITY",
            color = Color.White,
            fontSize = 12.sp
        )
    }
}

/**
 * Показывает одну из трёх приветственных страниц.
 *
 * @param page Номер текущей страницы.
 * @param onNext Переход к следующей странице.
 * @param onSkip Пропуск приветствия.
 */
@Composable
fun OnboardingScreen(
    page: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val titles = listOf(
        "Get Paid! Playing Video Game",
        "Schedule Games With Friends",
        "Text, Audio and Video Chat"
    )

    val descriptions = listOf(
        "Earn points and real cash when you win a battle.",
        "Create an event and get ready for battle.",
        "Chat with fellow gamers before and after combat."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = titles[page],
            color = Pink,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = descriptions[page],
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        PinkButton(
            text = if (page == 2) "Let’s Combat!" else "Next",
            onClick = onNext
        )

        TextButton(onClick = onSkip) {
            Text("Skip", color = Pink)
        }

        Text(
            text = "${page + 1} / 3",
            color = Pink
        )
    }
}

/**
 * Проверяет формат адреса электронной почты.
 *
 * @param email Адрес для проверки.
 * @return true, если адрес подходит под формат name@domain.ru.
 */
fun isEmailValid(email: String): Boolean {
    val pattern = Regex("^[a-z0-9]+@[a-z0-9]+\\.ru$")
    return pattern.matches(email)
}

/**
 * Показывает форму регистрации.
 *
 * @param onRegister Переход после проверки полей.
 * @param onLogin Переход на экран входа.
 */
@Composable
fun RegistrationScreen(
    onRegister: () -> Unit,
    onLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        // Заголовок остаётся сверху при прокрутке формы.
        Text(
            text = "Create Account",
            color = Pink,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 20.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Hi, kindly fill in the form to proceed combat",
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    error = ""
                },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    error = ""
                },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Text(
                            text = if (passwordVisible) "Hide" else "Show",
                            color = Pink
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (error.isNotEmpty()) {
                Text(
                    text = error,
                    color = Color.Red,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            PinkButton(
                text = "Create Account",
                onClick = {
                    error = when {
                        name.isBlank() -> "Введите имя"
                        !isEmailValid(email) ->
                            "Введите email в формате name@mail.ru"
                        password.isBlank() -> "Введите пароль"
                        else -> ""
                    }

                    if (error.isEmpty()) {
                        onRegister()
                    }
                }
            )

            TextButton(
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Already have an account? Login",
                    color = Pink
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Показывает упрощённый экран входа.
 *
 * @param onLogin Переход на главный экран.
 * @param onRegister Переход на экран регистрации.
 */
@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome Back!",
            color = Pink,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        PinkButton(
            text = "Let’s Combat!",
            onClick = onLogin
        )

        TextButton(
            onClick = onRegister,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Account", color = Pink)
        }
    }
}

/**
 * Показывает главный экран и боковое меню.
 */
@Composable
fun HomeScreen() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(24.dp)
                ) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                drawerState.close()
                            }
                        }
                    ) {
                        Text("✕ Закрыть", color = Pink)
                    }

                    Text(
                        text = "Stone Stellar",
                        color = Pink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    val items = listOf(
                        "My Profile",
                        "Schedule",
                        "Statistics",
                        "Discover Combat",
                        "Chat",
                        "Logout"
                    )

                    items.forEach { item ->
                        Text(
                            text = item,
                            fontSize = 17.sp,
                            modifier = Modifier.padding(vertical = 14.dp)
                        )
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        scope.launch {
                            drawerState.open()
                        }
                    }
                ) {
                    Text(
                        text = "☰",
                        color = Pink,
                        fontSize = 26.sp
                    )
                }

                Text("Stone Stellar")
            }

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                HomeCard(
                    title = "Schedule",
                    description = "Schedule games and find players."
                )

                HomeCard(
                    title = "Statistics",
                    description = "View previous and upcoming games."
                )

                HomeCard(
                    title = "Discover Combats",
                    description = "Find new challenges and players."
                )

                HomeCard(
                    title = "Message Players",
                    description = "Chat with other players."
                )
            }
        }
    }
}

/**
 * Показывает карточку раздела главного экрана.
 *
 * @param title Название раздела.
 * @param description Краткое описание.
 */
@Composable
fun HomeCard(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(
                color = Pink,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(20.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = description,
            color = Color.White,
            fontSize = 14.sp
        )

        Text(
            text = "→",
            color = Color.White,
            fontSize = 24.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

/**
 * Общая розовая кнопка приложения.
 *
 * @param text Надпись на кнопке.
 * @param onClick Действие при нажатии.
 */
@Composable
fun PinkButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = Pink
        )
    ) {
        Text(
            text = text,
            color = Color.White,
            modifier = Modifier.padding(vertical = 6.dp)
        )
    }
}