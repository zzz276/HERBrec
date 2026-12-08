package com.herbalrecipe.herbrec.menus

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.herbalrecipe.herbrec.clients.generateNextRecipeId
import com.herbalrecipe.herbrec.clients.insertRemoteRecipe
import com.herbalrecipe.herbrec.models.AppDatabase
import com.herbalrecipe.herbrec.models.Recipe
import com.herbalrecipe.herbrec.ui.components.CredentialTextField
import com.herbalrecipe.herbrec.ui.theme.HERBrecTheme
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class CreateRecipeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HERBrecTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CreateRecipeScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CreateRecipeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var recipeTitle by remember { mutableStateOf("") }
    var recipeIngredients by remember { mutableStateOf("") }
    var recipeSteps by remember { mutableStateOf("") }
    var recipeServes by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Judul Resep Field
            CredentialTextField(
                value = recipeTitle,
                onValueChange = { recipeTitle = it },
                placeholderText = "Judul Resep"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Bahan-bahan Field
            CredentialTextField(
                value = recipeIngredients,
                onValueChange = { recipeIngredients = it },
                placeholderText = "Bahan-bahan"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Langkah Pembuatan Field
            CredentialTextField(
                value = recipeSteps,
                onValueChange = { recipeSteps = it },
                placeholderText = "Langkah Pembuatan"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Porsi Field
            CredentialTextField(
                value = recipeServes,
                onValueChange = { recipeServes = it },
                placeholderText = "Porsi"
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Plus / Add Image Square Button
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF65B884), Color(0xFF417855))
                        )
                    )
                    .border(
                        border = BorderStroke(1.5.dp, Color.Black),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable {
                        imagePickerLauncher.launch("image/*")
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Simpan Button
            Button(
                enabled = !isSaving,
                onClick = {
                    if (recipeTitle.isBlank()) {
                        Toast.makeText(context, "Judul resep tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (recipeIngredients.isBlank()) {
                        Toast.makeText(context, "Bahan-bahan tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (recipeSteps.isBlank()) {
                        Toast.makeText(context, "Langkah pembuatan tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (recipeServes.isBlank()) {
                        Toast.makeText(context, "Porsi tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isSaving = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            val db = AppDatabase.getInstance(context.applicationContext)
                            val activeUserId = getActiveUserId(db)
                            val nextRecipeId = generateNextRecipeId(db)

                            val newRecipe = Recipe(
                                recipeId = nextRecipeId,
                                userId = activeUserId,
                                recipeTitle = recipeTitle.trim(),
                                recipeIngredients = recipeIngredients.trim(),
                                recipeSteps = recipeSteps.trim(),
                                recipeServes = recipeServes.trim()
                            )

                            // Save to Room DB
                            db.recipeDao().insertRecipe(newRecipe)

                            // Push to Supabase remote
                            try {
                                insertRemoteRecipe(newRecipe)
                            } catch (remoteErr: Exception) {
                                remoteErr.printStackTrace()
                            }

                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Resep berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                (context as? Activity)?.finish()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            withContext(Dispatchers.Main) {
                                isSaving = false
                                Toast.makeText(context, "Gagal menyimpan resep", Toast.LENGTH_SHORT).show()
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
                    text = if (isSaving) "Menyimpan..." else "Simpan",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tutup Button
            Button(
                onClick = {
                    (context as? Activity)?.finish()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFC5C5C),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Tutup",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateRecipeScreenPreview() {
    HERBrecTheme {
        CreateRecipeScreen()
    }
}
