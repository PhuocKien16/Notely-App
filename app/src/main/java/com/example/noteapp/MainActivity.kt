package com.example.noteapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.noteapp.ui.auth.LoginScreen
import com.example.noteapp.ui.auth.RegisterScreen
import com.example.noteapp.ui.screens.AddEditScreen
import com.example.noteapp.ui.screens.DetailScreen
import com.example.noteapp.ui.screens.HomeScreen
import com.example.noteapp.ui.theme.LocalThemeUiController
import com.example.noteapp.ui.theme.NoteAppTheme
import com.example.noteapp.ui.theme.ThemeUiController
import com.example.noteapp.viewmodel.AuthViewModel
import com.example.noteapp.viewmodel.NoteViewModel
import com.example.noteapp.viewmodel.ThemeViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoteAppRoot()
        }
    }
}

@Composable
private fun NoteAppRoot() {
    val themeVm: ThemeViewModel = viewModel()
    val isDarkTheme by themeVm.isDarkTheme.collectAsStateWithLifecycle()
    NoteAppTheme(darkTheme = isDarkTheme) {
        CompositionLocalProvider(
            LocalThemeUiController provides ThemeUiController(
                isDarkTheme = isDarkTheme,
                toggleDarkTheme = themeVm::toggleDarkTheme,
            ),
        ) {
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val noteViewModel: NoteViewModel = viewModel()

    // Keep NoteViewModel role in sync with the authenticated user's role
    val currentRole = authViewModel.currentUserRole
    LaunchedEffect(currentRole) {
        noteViewModel.currentUserRole = currentRole
    }

    val startDestination =
        if (FirebaseAuth.getInstance().currentUser != null) "home" else "login"

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn(animationSpec = tween(280))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(220))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(280))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(220))
        },
    ) {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                },
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
            )
        }

        composable("home") {
            HomeScreen(
                noteViewModel = noteViewModel,
                authViewModel = authViewModel,
                onNavigateToAddNote = {
                    // Double-guard: FAB is hidden for users, but check here too
                    if (authViewModel.currentUserRole == "admin") {
                        navController.navigate("add_note")
                    }
                },
                onNavigateToDetailNote = { noteId ->
                    navController.navigate("detail_note/$noteId")
                },
                onLogout = {
                    authViewModel.logout()
                    noteViewModel.clearNotes()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable("add_note") {
            AddEditScreen(
                noteViewModel = noteViewModel,
                isEdit = false,
                onBackPress = { navController.popBackStack() },
            )
        }

        composable(
            route = "edit_note/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId").orEmpty()
            AddEditScreen(
                noteViewModel = noteViewModel,
                noteId = noteId,
                isEdit = true,
                onBackPress = { navController.popBackStack() },
            )
        }

        composable(
            route = "detail_note/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId").orEmpty()
            DetailScreen(
                noteId = noteId,
                noteViewModel = noteViewModel,
                onBackPress = { navController.popBackStack() },
                onEditNote = { id ->
                    navController.navigate("edit_note/$id")
                },
                onDeleted = { navController.popBackStack() },
            )
        }
    }
}
