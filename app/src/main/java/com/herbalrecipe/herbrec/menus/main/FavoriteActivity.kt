package com.herbalrecipe.herbrec.menus.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.herbalrecipe.herbrec.menus.CommentActivity
import com.herbalrecipe.herbrec.menus.ViewRecipeActivity
import com.herbalrecipe.herbrec.clients.SupabaseInit
import com.herbalrecipe.herbrec.clients.getActiveUserId
import com.herbalrecipe.herbrec.credentials.LoginActivity
import com.herbalrecipe.herbrec.models.AppDatabase
import com.herbalrecipe.herbrec.models.Recipe
import com.herbalrecipe.herbrec.ui.components.AppBar
import com.herbalrecipe.herbrec.ui.components.BottomNavigationBar
import com.herbalrecipe.herbrec.ui.components.NavScreen
import com.herbalrecipe.herbrec.ui.components.RecipeCard
import com.herbalrecipe.herbrec.helpers.formatDateString
import com.herbalrecipe.herbrec.ui.theme.DarkMaroon
import com.herbalrecipe.herbrec.ui.theme.HERBrecTheme
import com.herbalrecipe.herbrec.ui.theme.White
import io.github.jan.supabase.auth.auth

class FavoriteActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!checkAuthAndRedirect()) return

        enableEdgeToEdge()
        setContent { HERBrecTheme { FavoriteScreen() } }
    }

    override fun onResume() {
        super.onResume()
        checkAuthAndRedirect()
    }

    fun checkAuthAndRedirect(): Boolean {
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
fun FavoriteScreen() {
    val context = LocalContext.current
    val favoriteRecipes = remember { mutableStateListOf<Recipe>() }
    val userNamesMap = remember { mutableStateMapOf<String, String>() }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val db = AppDatabase.getInstance(context.applicationContext)
        try {
            val activeUserId = getActiveUserId(db)
            if (activeUserId.isNotBlank()) {
                val favRecords = db.favoriteDao().getFavoritesForUser(activeUserId)
                val favRecipeIds = favRecords.map { it.recipeId }.toSet()
                val allRecipes = db.recipeDao().getAllRecipes()
                val filtered = allRecipes.filter { it.recipeId in favRecipeIds }

                favoriteRecipes.clear()
                favoriteRecipes.addAll(filtered)

                filtered.forEach { recipe ->
                    if (recipe.userId.isNotBlank() && !userNamesMap.containsKey(recipe.userId)) {
                        val user = db.userDao().getUserById(recipe.userId)
                        if (user != null && user.userName.isNotBlank()) {
                            userNamesMap[recipe.userId] = user.userName
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomNavigationBar(currentScreen = NavScreen.FAVORITE) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(White)
        ) {
            AppBar("HERBrec")
            Spacer(modifier = Modifier.height(16.dp))

            if (!isLoading && favoriteRecipes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada resep favorit",
                        style = TextStyle(
                            color = DarkMaroon,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(favoriteRecipes) { recipe ->
                        val authorName = userNamesMap[recipe.userId] ?: recipe.userId
                        RecipeCard(
                            recipeTitle = recipe.recipeTitle,
                            userName = authorName,
                            isFavorite = true,
                            onDetailClick = {
                                val intent = Intent(context, ViewRecipeActivity::class.java).apply {
                                    putExtra("EXTRA_RECIPE_ID", recipe.recipeId)
                                    putExtra("EXTRA_RECIPE_TITLE", recipe.recipeTitle)
                                    putExtra("EXTRA_USER_ID", recipe.userId)
                                    putExtra("EXTRA_USERNAME", authorName)
                                    putExtra("EXTRA_CREATED_AT", formatDateString(recipe.createdAt))
                                    putExtra("EXTRA_RECIPE_INGREDIENTS", recipe.recipeIngredients)
                                    putExtra("EXTRA_RECIPE_STEPS", recipe.recipeSteps)
                                    putExtra("EXTRA_RECIPE_SERVES", recipe.recipeServes)
                                }
                                context.startActivity(intent)
                            },
                            onCommentClick = {
                                val intent = Intent(context, CommentActivity::class.java).apply {
                                    putExtra("EXTRA_RECIPE_ID", recipe.recipeId)
                                }
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritePreview() { HERBrecTheme { FavoriteScreen() } }
