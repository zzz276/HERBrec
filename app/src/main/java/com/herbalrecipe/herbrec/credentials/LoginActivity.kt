package com.herbalrecipe.herbrec.credentials

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.herbalrecipe.herbrec.R
import com.herbalrecipe.herbrec.clients.SupabaseInit
import com.herbalrecipe.herbrec.clients.fetchRemoteUserByEmail
import com.herbalrecipe.herbrec.clients.fetchRemoteUserById
import com.herbalrecipe.herbrec.clients.generateNextUserId
import com.herbalrecipe.herbrec.clients.signIn
import com.herbalrecipe.herbrec.clients.updateUserProfile
import com.herbalrecipe.herbrec.menus.main.HomeActivity
import com.herbalrecipe.herbrec.models.AppDatabase
import com.herbalrecipe.herbrec.models.User
import com.herbalrecipe.herbrec.ui.components.CredentialButton
import com.herbalrecipe.herbrec.ui.components.CredentialTextField
import com.herbalrecipe.herbrec.ui.theme.GreenSupport
import com.herbalrecipe.herbrec.ui.theme.GreenText
import com.herbalrecipe.herbrec.ui.theme.HERBrecTheme
import com.herbalrecipe.herbrec.ui.theme.White
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HERBrecTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LoginScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun LoginScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoggingIn by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GreenSupport, GreenText)
                )
            )
            .padding(28.dp)
    ) {
        // Close Button 'X' at Top Right
        IconButton(
            onClick = { (context as? Activity)?.finish() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(36.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.cross_24),
                contentDescription = "Close",
                tint = White,
                modifier = Modifier.size(28.dp)
            )
        }

        // Center Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Title
            Text(
                text = "HERBrec",
                style = TextStyle(
                    color = White,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(56.dp))

            // Email Input
            CredentialTextField(
                value = email,
                onValueChange = { email = it },
                placeholderText = "Email",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Password Input
            CredentialTextField(
                value = password,
                onValueChange = { password = it },
                placeholderText = "Kata Sandi",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Buttons
            CredentialButton(
                text = if (isLoggingIn) "Memproses..." else "Masuk",
                onClick = {
                    val cleanEmail = email.trim()
                    if (cleanEmail.isBlank()) {
                        Toast.makeText(context, "Email tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        return@CredentialButton
                    }
                    if (password.isBlank()) {
                        Toast.makeText(context, "Kata sandi tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        return@CredentialButton
                    }

                    isLoggingIn = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            signIn(cleanEmail, password)
                            val activeUserId = try {
                                SupabaseInit.supabase.auth.currentUserOrNull()?.id ?: ""
                            } catch (_: Exception) {
                                ""
                            }

                            // Fetch user details from remote 'users' table
                            var remoteUser = if (activeUserId.isNotBlank()) fetchRemoteUserById(activeUserId) else null
                            if (remoteUser == null) {
                                remoteUser = fetchRemoteUserByEmail(cleanEmail)
                            }

                            val db = AppDatabase.getInstance(context.applicationContext)
                            val userToCache = remoteUser ?: User(
                                userId = if (activeUserId.isNotBlank()) activeUserId else generateNextUserId(db),
                                createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()),
                                userName = cleanEmail.substringBefore("@"),
                                userEmail = cleanEmail,
                                userPassword = password
                            )

                            // Cache in local Room DB
                            db.userDao().insertUser(userToCache)

                            // Push fallback user profile to Supabase if it wasn't remotely present
                            if (remoteUser == null) {
                                try {
                                    updateUserProfile(userToCache)
                                } catch (remoteErr: Exception) {
                                    remoteErr.printStackTrace()
                                }
                            }

                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Login berhasil!", Toast.LENGTH_SHORT).show()
                                val intent = Intent(context, HomeActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                                (context as? Activity)?.finish()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            withContext(Dispatchers.Main) {
                                isLoggingIn = false
                                Toast.makeText(context, "Login gagal: ${e.localizedMessage ?: "Email atau kata sandi salah"}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            CredentialButton(
                text = "Daftar",
                onClick = {
                    val intent = Intent(context, RegisterActivity::class.java)
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    HERBrecTheme {
        LoginScreen()
    }
}