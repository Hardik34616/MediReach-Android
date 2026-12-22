package com.example.medireach

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil3.compose.AsyncImage
import com.example.medireach.ui.theme.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import androidx.lifecycle.viewmodel.initializer
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val pharmacy by viewModels<PharmacyViewModel> {
        androidx.lifecycle.viewmodel.viewModelFactory {
            initializer { PharmacyViewModel(LocalAccounts(applicationContext)) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediReachTheme {
                val controller = rememberNavController()
                val entry by controller.currentBackStackEntryAsState()
                val view = LocalView.current
                val light = entry?.destination?.route != "details/{id}"
                SideEffect {
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = light
                        isAppearanceLightNavigationBars = true
                    }
                }
                val state by pharmacy.state.collectAsStateWithLifecycle()
                val start = rememberSaveable { if (state.account.isBlank()) "welcome" else "store" }
                val go: Go = { route -> controller.navigate(route) { launchSingleTop = true } }
                val back: () -> Unit = { controller.popBackStack() }
                val signedIn: () -> Unit = {
                    controller.navigate("store") { popUpTo("welcome") { inclusive = true } }
                }
                LaunchedEffect(state.account, state.review) {
                    if (state.review > 0) {
                        delay((state.review + REVIEW_MS - System.currentTimeMillis()).coerceIn(0L, REVIEW_MS))
                        pharmacy.finishReview(System.currentTimeMillis())
                    }
                }
                CompositionLocalProvider(LocalTicks provides state.haptics) {
                SharedTransitionLayout(Modifier.fillMaxSize().background(Mint)) {
                    NavHost(controller, startDestination = start) {
                        composable("welcome") {
                            Welcome({ pharmacy.signIn("google"); signedIn() }, go)
                        }
                        composable("login") { AccountFlow(false, pharmacy, back, signedIn) }
                        composable("register") { AccountFlow(true, pharmacy, back, signedIn) }
                        composable("edit") {
                            ProfileEditor(state.name, state.portrait, back) { name, photo ->
                                pharmacy.profile(name, photo)
                                back()
                            }
                        }
                        composable("categories") {
                            Categories(back) { category ->
                                pharmacy.search(Search(category = category))
                                back()
                            }
                        }
                        composable("addresses") { Addresses(state, pharmacy, back) }
                        composable("settings") { Settings(state, pharmacy, back) }
                        composable("rx") { PrescriptionScreen(state, pharmacy, back) }
                        composable("store") {
                            val screen = this
                            val showOrders by it.savedStateHandle.getStateFlow("showOrders", false).collectAsStateWithLifecycle()
                            val handle = it.savedStateHandle
                            Store(state, pharmacy, go, showOrders, { handle["showOrders"] = false },
                                cart = { controller.navigate("cart") { launchSingleTop = true } }, open = {
                                controller.navigate("details/${it.id}") { launchSingleTop = true }
                            }, signOut = {
                                pharmacy.signOut()
                                controller.navigate("welcome") { popUpTo("store") { inclusive = true } }
                            }) { item, modifier -> ProductPhoto(item, screen, modifier) }
                        }
                        composable("details/{id}") { backStack ->
                            val screen = this
                            val item = catalogue.first { it.id == backStack.arguments?.getString("id") }
                            Details(item, state.cart[item], back = { controller.popBackStack() },
                                cart = { controller.navigate("cart") { launchSingleTop = true } },
                                add = { count ->
                                    pharmacy.setCount(item, count)
                                    controller.navigate("cart") { popUpTo("store") }
                                }) { product, modifier -> ProductPhoto(product, screen, modifier) }
                        }
                        composable("cart") {
                            Cart(state, pharmacy, back, go)
                        }
                        composable("checkout") {
                            Checkout(state, pharmacy, go, back) { order ->
                                controller.navigate("confirmed/${order.number}") { popUpTo("store") }
                            }
                        }
                        listOf("confirmed", "track").forEach { route ->
                            composable("$route/{number}") { destination ->
                                val number = destination.arguments?.getString("number")?.toIntOrNull()
                                val order = state.orders.find { it.number == number } ?: return@composable
                                OrderScreen(order, route == "confirmed", back,
                                    track = { go("track/$number") }, history = {
                                        controller.getBackStackEntry("store").savedStateHandle["showOrders"] = true
                                        controller.popBackStack("store", inclusive = false)
                                    })
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

typealias Photo = @Composable (Medicine, Modifier) -> Unit

@Composable
private fun SharedTransitionScope.ProductPhoto(item: Medicine, screen: AnimatedVisibilityScope, modifier: Modifier) {
    AsyncImage(item.image, null, modifier.sharedElement(rememberSharedContentState("product-${item.id}"),
        animatedVisibilityScope = screen), contentScale = ContentScale.Crop)
}
