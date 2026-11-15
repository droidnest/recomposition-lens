package io.droidnest.recompositionlens.sample

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

enum class Demo(val route: String, val title: String, val description: String) {
    Animation("animation", "Animation", "An animated value read in composition vs. in a draw lambda."),
    Typing("typing", "Typing", "Text state read at screen level vs. as low as possible."),
    List("list", "Lazy list", "Per-key row tracking, with stable vs. unstable item classes."),
}

@Composable
fun SampleNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController, startDestination = "home") {
        composable("home") {
            DemoScaffold(title = "Recomposition Lens", onBack = null) { padding ->
                HomeScreen(padding, onOpen = { navController.navigate(it.route) })
            }
        }
        composable(Demo.Animation.route) {
            DemoScaffold(Demo.Animation.title, onBack = navController::popBackStack) { AnimationScreen(it) }
        }
        composable(Demo.Typing.route) {
            DemoScaffold(Demo.Typing.title, onBack = navController::popBackStack) { TypingScreen(it) }
        }
        composable(Demo.List.route) {
            DemoScaffold(Demo.List.title, onBack = navController::popBackStack) { ListScreen(it) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoScaffold(
    title: String,
    onBack: (() -> Unit)?,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (onBack != null) TextButton(onClick = { onBack() }) { Text("Back") }
                },
            )
        },
        content = content,
    )
}
