package com.example.gokulahealth.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gokulahealth.ui.screens.*
import com.example.gokulahealth.viewmodel.AiChatViewModel
import com.example.gokulahealth.viewmodel.MilkViewModel
import com.example.gokulahealth.viewmodel.VaccinationViewModel

object Routes {
    const val CATTLE_LIST = "cattle_list"
    const val ADD_CATTLE = "add_cattle"
    const val CATTLE_DETAIL = "cattle_detail/{cattleId}"
    const val MILK_DIARY = "milk_diary/{cattleId}/{cattleName}"
    const val VACCINATIONS = "vaccinations/{cattleId}/{cattleName}"
    const val YIELD_GRAPH = "yield_graph/{cattleId}/{cattleName}"
    const val AI_CHAT = "ai_chat/{cattleId}/{cattleName}"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.CATTLE_LIST
    ) {
        composable(Routes.CATTLE_LIST) {
            CattleListScreen(
                onAddCattle = { navController.navigate(Routes.ADD_CATTLE) },
                onCattleClick = { cattleId ->
                    navController.navigate("cattle_detail/$cattleId")
                }
            )
        }

        composable(Routes.ADD_CATTLE) {
            AddCattleScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CATTLE_DETAIL,
            arguments = listOf(
                navArgument("cattleId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val cattleId = backStackEntry.arguments?.getInt("cattleId") ?: 0
            CattleDetailScreen(
                cattleId = cattleId,
                onNavigateBack = { navController.popBackStack() },
                onMilkDiary = { id, name ->
                    navController.navigate("milk_diary/$id/$name")
                },
                onVaccinations = { id, name ->
                    navController.navigate("vaccinations/$id/$name")
                },
                onYieldGraph = { id, name ->
                    navController.navigate("yield_graph/$id/$name")
                },
                onAiChat = { id, name ->
                    navController.navigate("ai_chat/$id/$name")
                }
            )
        }

        composable(
            route = Routes.MILK_DIARY,
            arguments = listOf(
                navArgument("cattleId") { type = NavType.IntType },
                navArgument("cattleName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cattleId = backStackEntry.arguments?.getInt("cattleId") ?: 0
            val cattleName = backStackEntry.arguments?.getString("cattleName") ?: ""
            val application = LocalContext.current.applicationContext as Application
            val viewModel: MilkViewModel = remember(cattleId) {
                MilkViewModel.Factory(cattleId).create(application)
            }
            MilkDiaryScreen(
                cattleId = cattleId,
                cattleName = cattleName,
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable(
            route = Routes.VACCINATIONS,
            arguments = listOf(
                navArgument("cattleId") { type = NavType.IntType },
                navArgument("cattleName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cattleId = backStackEntry.arguments?.getInt("cattleId") ?: 0
            val cattleName = backStackEntry.arguments?.getString("cattleName") ?: ""
            val application = LocalContext.current.applicationContext as Application
            val viewModel: VaccinationViewModel = remember(cattleId) {
                VaccinationViewModel.Factory(cattleId, cattleName).create(application)
            }
            VaccinationScreen(
                cattleName = cattleName,
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable(
            route = Routes.YIELD_GRAPH,
            arguments = listOf(
                navArgument("cattleId") { type = NavType.IntType },
                navArgument("cattleName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cattleId = backStackEntry.arguments?.getInt("cattleId") ?: 0
            val cattleName = backStackEntry.arguments?.getString("cattleName") ?: ""
            YieldGraphScreen(
                cattleId = cattleId,
                cattleName = cattleName,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.AI_CHAT,
            arguments = listOf(
                navArgument("cattleId") { type = NavType.IntType },
                navArgument("cattleName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cattleId = backStackEntry.arguments?.getInt("cattleId") ?: 0
            val cattleName = backStackEntry.arguments?.getString("cattleName") ?: ""
            val application = LocalContext.current.applicationContext as Application
            val viewModel: AiChatViewModel = remember(cattleId) {
                AiChatViewModel.Factory(cattleId, cattleName).create(application)
            }
            AiChatScreen(
                cattleName = cattleName,
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}