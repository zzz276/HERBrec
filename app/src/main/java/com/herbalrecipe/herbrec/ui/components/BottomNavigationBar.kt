package com.herbalrecipe.herbrec.ui.components

import android.app.Activity
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.herbalrecipe.herbrec.R
import com.herbalrecipe.herbrec.clients.SupabaseInit
import com.herbalrecipe.herbrec.credentials.LoginActivity
import com.herbalrecipe.herbrec.menus.main.FavoriteActivity
import com.herbalrecipe.herbrec.menus.main.HomeActivity
import com.herbalrecipe.herbrec.menus.main.SearchActivity
import com.herbalrecipe.herbrec.menus.main.UserActivity
import io.github.jan.supabase.auth.auth

enum class NavScreen(
    val title: String,
    @DrawableRes val iconRes: Int,
    val activityClass: Class<*>
) {
    HOME("Home", R.drawable.home_24, HomeActivity::class.java),
    SEARCH("Search", R.drawable.search_24, SearchActivity::class.java),
    FAVORITE("Favorite", R.drawable.heart_24, FavoriteActivity::class.java),
    USER("User", R.drawable.user_24, UserActivity::class.java)
}

@Composable
fun BottomNavigationBar(
    currentScreen: NavScreen,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    NavigationBar(
        modifier = modifier
    ) {
        NavScreen.entries.forEach { screen ->
            val isSelected = currentScreen == screen
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        val targetClass = if (screen == NavScreen.FAVORITE || screen == NavScreen.USER) {
                            val session = try {
                                SupabaseInit.supabase.auth.currentSessionOrNull()
                            } catch (_: Exception) {
                                null
                            }
                            if (session == null) LoginActivity::class.java else screen.activityClass
                        } else {
                            screen.activityClass
                        }

                        val intent = Intent(context, targetClass).apply {
                            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        }
                        context.startActivity(intent)
                        if (context is Activity) {
                            context.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, 0, 0)
                        }
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(id = screen.iconRes),
                        contentDescription = screen.title
                    )
                },
                label = {
                    Text(text = screen.title)
                }
            )
        }
    }
}
