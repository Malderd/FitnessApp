package com.example.fitnessapp.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import com.example.fitnessapp.R
import com.example.fitnessapp.ui.theme.AuthBackStyle
import com.example.fitnessapp.ui.theme.AuthButtonStyle
import com.example.fitnessapp.ui.theme.AuthSubtitleStyle
import com.example.fitnessapp.ui.theme.AuthTitleStyle
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.unit.dp
import com.example.fitnessapp.data.FitnessDatabase
import com.example.fitnessapp.ktor.syncUser
import com.example.fitnessapp.ui.theme.FitnessAppTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.CancellationException

@Composable
fun RegisterScreen(
    onBack: () -> Unit = {},
    onRegisterSuccess: () -> Unit = {}
) {
    var name by remember { mutableStateOf("") };
    var email by remember { mutableStateOf("") };
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current

    val database = remember {
        FitnessDatabase.getDatabase(context)
    }

    val scope = rememberCoroutineScope()

    var error by remember {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 6.dp
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    TextButton(onClick = onBack) {
                        Text(
                            text = stringResource(R.string.back),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = AuthBackStyle
                        )
                    }
                }

                Image(
                    painter = painterResource(R.drawable.dumbbell_logo),
                    contentDescription = stringResource(R.string.logo_description),
                    modifier = Modifier.height(80.dp),
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = stringResource(R.string.register_title),
                    style = AuthTitleStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = stringResource(R.string.register_subtitle),
                    style = AuthSubtitleStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = {
                        Text(stringResource(R.string.register_name))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = {
                        Text(stringResource(R.string.email))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(stringResource(R.string.password))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    visualTransformation = PasswordVisualTransformation()
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (error.isNotEmpty()) {

                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {

                        error = ""

                        if (name.isBlank() || email.isBlank() || password.isBlank()) {

                            error = "Заполните все поля"

                        } else if (name.trim().length > 100) {

                            error = "Слишком длинное имя"

                        } else if (!android.util.Patterns.EMAIL_ADDRESS
                                .matcher(email.trim()).matches()) {

                            error = "Некорректный email"

                        } else if (password.length < 6) {

                            error = "Пароль должен содержать минимум 6 символов"

                        } else {

                            isLoading = true

                            scope.launch {

                                val auth = FirebaseAuth.getInstance()
                                var createdUser: FirebaseUser? = null
                                var serverRequestStarted = false

                                try {

                                    val result = auth.createUserWithEmailAndPassword(
                                        email.trim(),
                                        password
                                    ).await()

                                    val firebaseUser = result.user
                                        ?: throw Exception("Пользователь не создан")

                                    createdUser = firebaseUser

                                    val profile = UserProfileChangeRequest.Builder()
                                        .setDisplayName(name.trim())
                                        .build()

                                    firebaseUser.updateProfile(profile).await()

                                    val token = firebaseUser.getIdToken(true)
                                        .await().token
                                        ?: throw Exception("Не удалось получить токен")

                                    serverRequestStarted = true

                                    syncUser(
                                        token,
                                        name.trim(),
                                        firebaseUser.uid,
                                        database
                                    )

                                    onRegisterSuccess()

                                } catch (e: CancellationException) {

                                    throw e

                                } catch (e: Exception) {

                                    error = e.message ?: "Ошибка регистрации"

                                    if (createdUser != null) {

                                        if (!serverRequestStarted) {

                                            try {

                                                createdUser.delete().await()

                                            } catch (deleteError: CancellationException) {

                                                throw deleteError

                                            } catch (deleteError: Exception) {

                                                error = "Не удалось удалить созданный аккаунт. " +
                                                        "Попробуйте войти."
                                            }

                                        } else {

                                            error = "Не удалось завершить синхронизацию. " +
                                                    "Попробуйте войти в аккаунт."
                                        }

                                        auth.signOut()
                                    }

                                } finally {

                                    isLoading = false
                                }
                            }
                        }
                    },

                    enabled = !isLoading,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )

                ) {
                    Text(
                        text = stringResource(R.string.register_button),
                        style = AuthButtonStyle
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    FitnessAppTheme {
        RegisterScreen()
    }
}