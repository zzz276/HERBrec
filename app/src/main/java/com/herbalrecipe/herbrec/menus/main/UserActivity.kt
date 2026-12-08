package com.herbalrecipe.herbrec.menus.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.herbalrecipe.herbrec.clients.SupabaseInit
import com.herbalrecipe.herbrec.clients.getActiveUserId
import com.herbalrecipe.herbrec.clients.updateUserProfile
import com.herbalrecipe.herbrec.credentials.LoginActivity
import com.herbalrecipe.herbrec.models.AppDatabase
import com.herbalrecipe.herbrec.models.User
import com.herbalrecipe.herbrec.ui.components.AppBar
import com.herbalrecipe.herbrec.ui.components.BottomNavigationBar
import com.herbalrecipe.herbrec.ui.components.CredentialTextField
import com.herbalrecipe.herbrec.ui.components.NavScreen
import com.herbalrecipe.herbrec.ui.theme.DarkMaroon
import com.herbalrecipe.herbrec.ui.theme.HERBrecTheme
import com.herbalrecipe.herbrec.ui.theme.White
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!checkAuthAndRedirect()) return

        enableEdgeToEdge()
        setContent {
            HERBrecTheme {
                UserScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkAuthAndRedirect()
    }

    private fun checkAuthAndRedirect(): Boolean {
        val session = try {
            SupabaseInit.supabase.auth.currentSessionOrNull()
        } catch (_: Exception) {
            null
        }

        if (session == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return false
        }
        return true
    }
}

@Composable
fun UserScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var userEmail by remember { mutableStateOf("") }
    var userName by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val activeUser = try {
            SupabaseInit.supabase.auth.currentUserOrNull()
        } catch (_: Exception) {
            null
        }

        if (activeUser != null) {
            userEmail = activeUser.email ?: ""
            val db = AppDatabase.getInstance(context.applicationContext)
            val dbUser = if (userEmail.isNotBlank()) db.userDao().getUserByEmail(userEmail) else db.userDao().getUserById(activeUser.id)
            if (dbUser != null && dbUser.userName.isNotBlank()) {
                userName = dbUser.userName
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavigationBar(currentScreen = NavScreen.USER)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(White),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppBar("HERBrec")
            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(White)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Profil Pengguna",
                    style = TextStyle(
                        color = DarkMaroon,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Email Display (Read-Only)
                CredentialTextField(
                    value = userEmail,
                    onValueChange = {},
                    placeholderText = "Email"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Username Editable Input
                CredentialTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    placeholderText = "Nama Pengguna"
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Simpan Profile Button
                Button(
                    enabled = !isSaving,
                    onClick = {
                        if (userName.isBlank()) {
                            Toast.makeText(
                                context,
                                "Nama pengguna tidak boleh kosong",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }
                        isSaving = true
                        scope.launch(Dispatchers.IO) {
                            try {
                                val activeUser = SupabaseInit.supabase.auth.currentUserOrNull()
                                if (activeUser != null) {
                                    val db = AppDatabase.getInstance(context.applicationContext)
                                    val activeUserId = getActiveUserId(db)
                                    val updatedUser = User(
                                        userId = activeUserId,
                                        userEmail = activeUser.email ?: userEmail,
                                        userName = userName.trim()
                                    )

                                    // Update Room DB
                                    db.userDao().insertUser(updatedUser)

                                    // Update Supabase remote
                                    try {
                                        updateUserProfile(updatedUser)
                                    } catch (remoteErr: Exception) {
                                        remoteErr.printStackTrace()
                                    }

                                    withContext(Dispatchers.Main) {
                                        Toast.makeText(
                                            context,
                                            "Profil berhasil diperbarui!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(
                                        context,
                                        "Gagal memperbarui profil",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } finally {
                                withContext(Dispatchers.Main) {
                                    isSaving = false
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF59AC77),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (isSaving) "Menyimpan..." else "Simpan Profil",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            fontFamily = FontFamily.Serif
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Log Out Button
                Button(
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            try {
                                SupabaseInit.supabase.auth.signOut()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    context,
                                    "Berhasil keluar dari akun",
                                    Toast.LENGTH_SHORT
                                ).show()
                                val intent = Intent(context, HomeActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                }
                                context.startActivity(intent)
                                (context as? Activity)?.finish()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFB5F5F),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Log Out",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            fontFamily = FontFamily.Serif
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UserPreview() {
    HERBrecTheme {
        UserScreen()
    }
}
