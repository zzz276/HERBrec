package com.herbalrecipe.herbrec.clients

import com.herbalrecipe.herbrec.models.AppDatabase
import com.herbalrecipe.herbrec.models.Comment
import com.herbalrecipe.herbrec.models.Favorite
import com.herbalrecipe.herbrec.models.Recipe
import com.herbalrecipe.herbrec.models.User
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from

object SupabaseInit {
    val supabase = createSupabaseClient(
        supabaseUrl = "https://pjilceskkcflhjuzciig.supabase.co",
        supabaseKey = "sb_publishable__PG6UDERMWiUPgZYLZZLPQ_v7JSkCfg"
    ) {
        install(Auth)
        install(Postgrest)
    }
}

suspend fun fetchAllRecipes(): List<Recipe> {
    return SupabaseInit.supabase.from("recipes").select().decodeList<Recipe>()
}

suspend fun fetchAllUsers(): List<User> {
    return SupabaseInit.supabase.from("users").select().decodeList<User>()
}

suspend fun fetchAllComments(): List<Comment> {
    return SupabaseInit.supabase.from("comments").select().decodeList<Comment>()
}

suspend fun fetchAllFavorites(): List<Favorite> {
    return SupabaseInit.supabase.from("favorites").select().decodeList<Favorite>()
}

suspend fun fetchCommentsForRecipe(recipeId: String): List<Comment> {
    return SupabaseInit.supabase.from("comments").select {
        filter {
            eq("recipe_id", recipeId)
        }
    }.decodeList<Comment>()
}

suspend fun fetchFavoritesForUser(userId: String): List<Favorite> {
    return SupabaseInit.supabase.from("favorites").select {
        filter {
            eq("user_id", userId)
        }
    }.decodeList<Favorite>()
}

suspend fun syncToRoom(db: AppDatabase) {
    val users = fetchAllUsers()
    val recipes = fetchAllRecipes()
    val comments = fetchAllComments()
    val favorites = fetchAllFavorites()

    if (users.isNotEmpty()) { db.userDao().insertUsers(users) }
    if (recipes.isNotEmpty()) { db.recipeDao().insertRecipes(recipes) }
    if (comments.isNotEmpty()) { db.commentDao().insertComments(comments) }
    if (favorites.isNotEmpty()) { db.favoriteDao().insertFavorites(favorites) }
}

suspend fun insertRemoteRecipe(recipe: Recipe) {
    SupabaseInit.supabase.from("recipes").insert(recipe)
}

suspend fun insertRemoteComment(comment: Comment) {
    SupabaseInit.supabase.from("comments").insert(comment)
}

suspend fun insertRemoteFavorite(favorite: Favorite) {
    SupabaseInit.supabase.from("favorites").insert(favorite)
}

suspend fun deleteRemoteFavorite(favoriteId: String) {
    SupabaseInit.supabase.from("favorites").delete {
        filter {
            eq("favorite_id", favoriteId)
        }
    }
}

suspend fun updateUserProfile(user: User) {
    SupabaseInit.supabase.from("users").upsert(user)
}

suspend fun getActiveUserId(db: AppDatabase? = null): String {
    val authEmail = try {
        SupabaseInit.supabase.auth.currentUserOrNull()?.email ?: ""
    } catch (_: Exception) {
        ""
    }

    if (authEmail.isNotBlank()) {
        // Try local Room DB first
        val localUser = try {
            db?.userDao()?.getUserByEmail(authEmail)
        } catch (_: Exception) {
            null
        }

        if (localUser != null && localUser.userId.isNotBlank()) {
            return localUser.userId
        }

        // Try remote Supabase 'users' table by email
        val remoteUser = fetchRemoteUserByEmail(authEmail)
        if (remoteUser != null && remoteUser.userId.isNotBlank()) {
            try {
                db?.userDao()?.insertUser(remoteUser)
            } catch (_: Exception) {}
            return remoteUser.userId
        }
    }

    val authUserId = try {
        SupabaseInit.supabase.auth.currentUserOrNull()?.id ?: ""
    } catch (_: Exception) {
        ""
    }

    if (authUserId.isNotBlank()) {
        val localUserById = try {
            db?.userDao()?.getUserById(authUserId)
        } catch (_: Exception) {
            null
        }
        if (localUserById != null && localUserById.userId.isNotBlank()) {
            return localUserById.userId
        }
    }

    return "USE-1"
}

suspend fun generateNextUserId(db: AppDatabase? = null): String {
    val remoteUsers = try {
        fetchAllUsers()
    } catch (_: Exception) {
        emptyList()
    }

    val localUsers = try {
        db?.userDao()?.getAllUsers() ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    val allUsers = remoteUsers + localUsers
    val maxN = allUsers.mapNotNull { user ->
        if (user.userId.startsWith("USE-")) {
            user.userId.substringAfter("USE-").toIntOrNull()
        } else {
            null
        }
    }.maxOrNull() ?: 0

    return "USE-${maxN + 1}"
}

suspend fun generateNextRecipeId(db: AppDatabase? = null): String {
    val remoteRecipes = try {
        fetchAllRecipes()
    } catch (_: Exception) {
        emptyList()
    }

    val localRecipes = try {
        db?.recipeDao()?.getAllRecipes() ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    val allRecipes = remoteRecipes + localRecipes
    val maxN = allRecipes.mapNotNull { recipe ->
        if (recipe.recipeId.startsWith("REC-")) {
            recipe.recipeId.substringAfter("REC-").toIntOrNull()
        } else {
            null
        }
    }.maxOrNull() ?: 0

    return "REC-${maxN + 1}"
}

suspend fun generateNextCommentId(db: AppDatabase? = null): String {
    val remoteComments = try {
        fetchAllComments()
    } catch (_: Exception) {
        emptyList()
    }

    val localComments = try {
        db?.commentDao()?.getAllComments() ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    val allComments = remoteComments + localComments
    val maxN = allComments.mapNotNull { comment ->
        if (comment.commentId.startsWith("COM-")) {
            comment.commentId.substringAfter("COM-").toIntOrNull()
        } else {
            null
        }
    }.maxOrNull() ?: 0

    return "COM-${maxN + 1}"
}

suspend fun generateNextFavoriteId(db: AppDatabase? = null): String {
    val remoteFavorites = try {
        fetchAllFavorites()
    } catch (_: Exception) {
        emptyList()
    }

    val localFavorites = try {
        db?.favoriteDao()?.getAllFavorites() ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    val allFavorites = remoteFavorites + localFavorites
    val maxN = allFavorites.mapNotNull { favorite ->
        if (favorite.favoriteId.startsWith("FAV-")) {
            favorite.favoriteId.substringAfter("FAV-").toIntOrNull()
        } else {
            null
        }
    }.maxOrNull() ?: 0

    return "FAV-${maxN + 1}"
}

suspend fun fetchRemoteUserById(userId: String): User? {
    return try {
        SupabaseInit.supabase.from("users").select {
            filter {
                eq("user_id", userId)
            }
        }.decodeSingleOrNull<User>()
    } catch (_: Exception) {
        null
    }
}

suspend fun fetchRemoteUserByEmail(email: String): User? {
    return try {
        SupabaseInit.supabase.from("users").select {
            filter {
                eq("user_email", email)
            }
        }.decodeSingleOrNull<User>()
    } catch (_: Exception) {
        null
    }
}

suspend fun signIn(email: String, password: String) {
    SupabaseInit.supabase.auth.signInWith(Email) {
        this.email = email
        this.password = password
    }
}

suspend fun signUp(email: String, password: String) {
    SupabaseInit.supabase.auth.signUpWith(Email) {
        this.email = email
        this.password = password
    }
}
