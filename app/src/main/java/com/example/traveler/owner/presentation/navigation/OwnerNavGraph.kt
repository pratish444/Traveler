package com.example.traveler.owner.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.traveler.owner.domain.model.Location
import com.example.traveler.owner.presentation.chats.ChatsScreen
import com.example.traveler.owner.presentation.search.SearchScreen

sealed class OwnerScreen(val route: String) {
    object Search : OwnerScreen("search")
    object Chats : OwnerScreen("chats")
}

@Composable
fun OwnerNavGraph(
    navController: NavHostController,
    startDestination: String = OwnerScreen.Search.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(OwnerScreen.Search.route) {
            SearchScreen(
                onNavigateToChats = { location ->
                    navController.currentBackStackEntry?.savedStateHandle?.set("location", location)
                    navController.navigate(OwnerScreen.Chats.route)
                }
            )
        }

        composable(OwnerScreen.Chats.route) {
            val location = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<Location>("location")

            if (location != null) {
                ChatsScreen(
                    location = location,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}