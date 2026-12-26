package com.autofueltracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.autofueltracker.ui.components.Formatters
import com.autofueltracker.ui.components.StatusBanner
import com.autofueltracker.ui.state.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PricesAndProfileScreen(
    uiState: MainUiState,
    onRefreshPrices: () -> Unit,
    onDismissBanner: () -> Unit,
    onSaveProfile: (
        name: String,
        currentOdometerKm: Int,
        lastOilChangeKm: Int,
        oilIntervalKm: Int,
        defaultFuelType: String
    ) -> Unit,
    onTestOilReminder: () -> Unit
) {
    val profile = uiState.carProfile
    var carName by remember { mutableStateOf("") }
    var odometerText by remember { mutableStateOf("") }
    var lastOilText by remember { mutableStateOf("") }
    var intervalText by remember { mutableStateOf("") }
    var defaultFuel by remember { mutableStateOf("АИ-92") }
    var savedNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(profile) {
        if (profile != null) {
            carName = profile.name
            odometerText = profile.currentOdometerKm.toString()
            lastOilText = profile.lastOilChangeKm.toString()
            intervalText = profile.oilIntervalKm.toString()
            defaultFuel = profile.defaultFuelType
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Бағалар және Көлік профилі") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.priceStatusMessage != null) {
                item {
                    StatusBanner(
                        message = uiState.priceStatusMessage,
                        isError = uiState.isPriceError,
                        onDismiss = onDismissBanner
                    )
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Өзекті отын бағалары (Retrofit + Room)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            if (uiState.isRefreshingPrices) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                IconButton(onClick = onRefreshPrices) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Жаңарту")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        uiState.fuelPrices.forEach { price ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(price.fuelType, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "${price.stationName} • ${Formatters.formatDateTime(price.updatedAtMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${Formatters.formatKzt(price.priceKzt)}/л",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Көлік баптаулары",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = carName,
                            onValueChange = { carName = it },
                            label = { Text("Көлік атауы") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = odometerText,
                            onValueChange = { odometerText = it },
                            label = { Text("Ағымдағы жүріс (км)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = lastOilText,
                            onValueChange = { lastOilText = it },
                            label = { Text("Соңғы май ауыстырған жүріс (км)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = intervalText,
                            onValueChange = { intervalText = it },
                            label = { Text("Май ауыстыру интервалы (км)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Негізгі отын түрі:",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("АИ-92", "АИ-95", "ДТ").forEach { type ->
                                FilterChip(
                                    selected = defaultFuel == type,
                                    onClick = { defaultFuel = type },
                                    label = { Text(type) }
                                )
                            }
                        }
                        if (savedNotice != null) {
                            Text(
                                text = savedNotice!!,
                                color = MaterialTheme.colorScheme.secondary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = {
                                val odo = odometerText.toIntOrNull() ?: 0
                                val lastOil = lastOilText.toIntOrNull() ?: 0
                                val interval = intervalText.toIntOrNull() ?: 8000
                                onSaveProfile(carName, odo, lastOil, interval, defaultFuel)
                                savedNotice = "Профиль сақталды!"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Профильді сақтау")
                        }
                        OutlinedButton(
                            onClick = onTestOilReminder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Тест хабарлама (WorkManager)")
                        }
                    }
                }
            }
        }
    }
}
