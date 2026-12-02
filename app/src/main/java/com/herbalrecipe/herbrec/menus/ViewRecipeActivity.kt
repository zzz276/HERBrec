package com.herbalrecipe.herbrec.menus

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.herbalrecipe.herbrec.R
import com.herbalrecipe.herbrec.clients.fetchCommentsForRecipe
import com.herbalrecipe.herbrec.helpers.formatDateString
import com.herbalrecipe.herbrec.models.AppDatabase
import com.herbalrecipe.herbrec.ui.components.AppBar
import com.herbalrecipe.herbrec.ui.theme.Black
import com.herbalrecipe.herbrec.ui.theme.BlackCharcoal
import com.herbalrecipe.herbrec.ui.theme.HERBrecTheme
import com.herbalrecipe.herbrec.ui.theme.White

class ViewRecipeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val recipeId = intent.getStringExtra("EXTRA_RECIPE_ID") ?: ""
        val recipeTitle = intent.getStringExtra("EXTRA_RECIPE_TITLE") ?: "Resep untuk Diabetes Mellitus tanpa Komplikasi"
        val userId = intent.getStringExtra("EXTRA_USER_ID") ?: ""
        val username: String = intent.getStringExtra("EXTRA_USERNAME") ?: if (userId.isNotEmpty()) userId else "Username 3"
        val rawDate = intent.getStringExtra("EXTRA_CREATED_AT")
        val createdDate = formatDateString(rawDate)
        val recipeIngredients = intent.getStringExtra("EXTRA_RECIPE_INGREDIENTS") ?: "10 gram herba sambiloto kering, 21 lembar atau sejumput daun mimba, dan 1 jengkal batang brotowali yang dipotong-potong."
        val recipeSteps = intent.getStringExtra("EXTRA_RECIPE_STEPS") ?: "Semua bahan direbus dengan air sebanyak 5 gelas hingga menjadi 3 gelas dengan menggunakan api kecil."
        val recipeServes = intent.getStringExtra("EXTRA_RECIPE_SERVES") ?: "Diminum 3 kali 1 gelas setiap hari, 1 jam sebelum makan."

        setContent {
            HERBrecTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ViewRecipeScreen(
                        recipeId = recipeId,
                        recipeTitle = recipeTitle,
                        userId = userId,
                        username = username,
                        createdDate = createdDate,
                        recipeIngredients = recipeIngredients,
                        recipeSteps = recipeSteps,
                        recipeServes = recipeServes,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
fun ViewRecipeScreen(
    modifier: Modifier = Modifier,
    recipeId: String = "",
    recipeTitle: String = "Resep 1",
    userId: String = "",
    username: String = "Username 3",
    createdDate: String = "7 Juli 2026, 1:37",
    recipeIngredients: String = "10 gram herba sambiloto kering, 21 lembar atau sejumput daun mimba, dan 1 jengkal batang brotowali yang dipotong-potong.",
    recipeSteps: String = "Semua bahan direbus dengan air sebanyak 5 gelas hingga menjadi 3 gelas dengan menggunakan api kecil.",
    recipeServes: String = "Diminum 3 kali 1 gelas setiap hari, 1 jam sebelum makan.",
) {
    val context = LocalContext.current
    var isLiked by remember { mutableStateOf(false) }
    var displayAuthorName by remember { mutableStateOf(username) }
    val scrollState = rememberScrollState()

    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            try {
                val db = AppDatabase.getInstance(context.applicationContext)
                val user = db.userDao().getUserById(userId)
                if (user != null && user.userName.isNotBlank()) {
                    displayAuthorName = user.userName
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(recipeId) {
        if (recipeId.isNotBlank()) {
            try {
                val comments = fetchCommentsForRecipe(recipeId)
                if (comments.isNotEmpty()) {
                    val db = AppDatabase.getInstance(context.applicationContext)
                    db.commentDao().insertComments(comments)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Header Top Bar
            AppBar(context, "Detail Resep")
            Spacer(modifier = Modifier.height(16.dp))

            // Sub-header Text: Dibuat oleh Username 3 pada tanggal 7 Juli 2026, 1:37
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = recipeTitle,
                    style = TextStyle(
                        color = BlackCharcoal,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = buildAnnotatedString {
                        append("Dibuat oleh ")
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(displayAuthorName)
                        }
                        append(" pada tanggal ")
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(createdDate)
                        }
                    },

                    style = TextStyle(
                        color = Color(0xFF1A1C19),
                        fontSize = 14.sp
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Profile Avatar & Username
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFFD9D9D9), shape = CircleShape)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = displayAuthorName,
                        style = TextStyle(
                            color = Black,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3 Black Image Content Blocks
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = recipeIngredients,
                    style = TextStyle(
                        color = Black,
                        fontSize = 24.sp
                    )
                )

                Text(
                    text = recipeSteps,
                    style = TextStyle(
                        color = Black,
                        fontSize = 24.sp
                    )
                )

                Text(
                    text = recipeServes,
                    style = TextStyle(
                        color = Black,
                        fontSize = 24.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Floating Action Buttons (Heart and Comment)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Heart / Like Button
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF65B884), Color(0xFF417855))
                        )
                    )
                    .border(
                        border = BorderStroke(1.5.dp, Black),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { isLiked = !isLiked },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.heart_24),
                    contentDescription = "Like",
                    tint = if (isLiked) Color.Red else Color(0xFFFF5B5B),
                    modifier = Modifier.size(32.dp)
                )
            }

            // Comment Button
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF65B884), Color(0xFF417855))
                        )
                    )
                    .border(
                        border = BorderStroke(1.5.dp, Black),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable {
                        val intent = Intent(context, CommentActivity::class.java).apply {
                            putExtra("EXTRA_RECIPE_ID", recipeId)
                        }

                        context.startActivity(intent)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.comment_alt_24),
                    contentDescription = "Comment",
                    modifier = Modifier.size(32.dp),
                    tint = BlackCharcoal
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ViewRecipeScreenPreview() {
    HERBrecTheme {
        ViewRecipeScreen()
    }
}
