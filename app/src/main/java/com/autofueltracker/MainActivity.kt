package com.autofueltracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.autofueltracker.ui.navigation.AppDestination
import com.autofueltracker.ui.screens.DashboardScreen
import com.autofueltracker.ui.screens.MaintenanceScreen
import com.autofueltracker.ui.screens.PricesAndProfileScreen
import com.autofueltracker.ui.screens.RefuelsScreen
import com.autofueltracker.ui.theme.AutoFuelTrackerTheme
import com.autofueltracker.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Granted or denied; handled gracefully in worker */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()

        val app = application as AutoFuelApplication

        setContent {
            AutoFuelTrackerTheme {
                val navController = rememberNavController()
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(app.repository)
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            AppDestination.entries.forEach { destination ->
                                NavigationBarItem(
                                    selected = currentRoute == destination.route,
                                    onClick = {
                                        navController.navigate(destination.route) {
                                            popUpTo(navController.graph.startDestinationId) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = destination.icon,
                                            contentDescription = destination.label
                                        )
                                    },
                                    label = { Text(destination.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = AppDestination.Dashboard.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(AppDestination.Dashboard.route) {
                            DashboardScreen(
                                uiState = uiState,
                                onRefreshPrices = viewModel::refreshFuelPrices,
                                onDismissBanner = viewModel::clearStatusMessage,
                                onTestOilReminder = {
                                    viewModel.triggerOilReminderTest(this@MainActivity)
                                }
                            )
                        }
                        composable(AppDestination.Refuels.route) {
                            RefuelsScreen(
                                uiState = uiState,
                                onAddRefuel = viewModel::addRefuel,
                                onDeleteRefuel = viewModel::deleteRefuel
                            )
                        }
                        composable(AppDestination.Maintenance.route) {
                            MaintenanceScreen(
                                uiState = uiState,
                                onAddMaintenance = viewModel::addMaintenance,
                                onDeleteMaintenance = viewModel::deleteMaintenance
                            )
                        }
                        composable(AppDestination.Profile.route) {
                            PricesAndProfileScreen(
                                uiState = uiState,
                                onRefreshPrices = viewModel::refreshFuelPrices,
                                onDismissBanner = viewModel::clearStatusMessage,
                                onSaveProfile = viewModel::updateCarProfile,
                                onTestOilReminder = {
                                    viewModel.triggerOilReminderTest(this@MainActivity)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(this, permission) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }
}
