package com.poliwallet.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.poliwallet.presentation.feature.analytics.AnalyticsScreen
import com.poliwallet.presentation.feature.budgets.BudgetsScreen
import com.poliwallet.presentation.feature.home.HomeScreen
import com.poliwallet.presentation.feature.movements.MovementsScreen
import com.poliwallet.presentation.feature.movements.NewMovementScreen
import com.poliwallet.presentation.feature.profile.MoreScreen
import com.poliwallet.presentation.feature.profile.NotificationSettingsScreen
import com.poliwallet.presentation.feature.university.UniversityDirectoryScreen

@Composable
fun PoliWalletNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            HomeScreen()
        }
        composable<MovementsRoute> {
            MovementsScreen(
                onNewMovementClick = { navController.navigate(NewMovementRoute) },
            )
        }
        composable<NewMovementRoute> {
            NewMovementScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable<BudgetsRoute> {
            BudgetsScreen()
        }
        composable<AnalyticsRoute> {
            AnalyticsScreen()
        }
        composable<MoreRoute> {
            MoreScreen(
                onOpenUniversityDirectory = { navController.navigate(UniversityRoute) },
                onOpenNotificationSettings = { navController.navigate(NotificationSettingsRoute) },
            )
        }
        composable<UniversityRoute> {
            UniversityDirectoryScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable<NotificationSettingsRoute> {
            NotificationSettingsScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}