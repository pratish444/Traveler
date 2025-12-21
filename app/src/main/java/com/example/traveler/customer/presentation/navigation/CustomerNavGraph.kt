package com.example.traveler.customer.presentation.navigation
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.traveler.customer.domain.model.Destination
import com.example.traveler.customer.presentation.auth.CheckEmailScreen
import com.example.traveler.customer.presentation.auth.SignInScreen
import com.example.traveler.customer.presentation.details.DetailsScreen
import com.example.traveler.customer.presentation.home.HomeScreen
import com.example.traveler.customer.presentation.onboarding.OnboardingScreen
import com.example.traveler.customer.presentation.splash.SplashScreen

sealed class CustomerScreen(val route: String) {
    object Splash : CustomerScreen("splash")
    object Onboarding : CustomerScreen("onboarding")
    object SignIn : CustomerScreen("sign_in")
    object CheckEmail : CustomerScreen("check_email/{email}") {
        fun createRoute(email: String) = "check_email/$email"
    }
    object Home : CustomerScreen("home")
    object Details : CustomerScreen("details")
}

@Composable
fun CustomerNavGraph(
    navController: NavHostController,
    startDestination: String = CustomerScreen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(CustomerScreen.Splash.route) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(CustomerScreen.Onboarding.route) {
                        popUpTo(CustomerScreen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(CustomerScreen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToSignIn = {
                    navController.navigate(CustomerScreen.SignIn.route)
                }
            )
        }

        composable(CustomerScreen.SignIn.route) {
            SignInScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToVerification = { email ->
                    navController.navigate(CustomerScreen.CheckEmail.createRoute(email))
                }
            )
        }

        composable(
            route = CustomerScreen.CheckEmail.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            CheckEmailScreen(
                email = email
            )
        }

        composable(CustomerScreen.Home.route) {
            HomeScreen(
                onNavigateToDetails = { destination ->
                    navController.currentBackStackEntry?.savedStateHandle?.set("destination", destination)
                    navController.navigate(CustomerScreen.Details.route)
                }
            )
        }

        composable(CustomerScreen.Details.route) {
            val destination = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<Destination>("destination")

            if (destination != null) {
                DetailsScreen(
                    destination = destination,
                    onNavigateBack = { navController.popBackStack() },
                    onBookingComplete = { accepted ->
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}