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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.autofueltracker.data.local.entity.RefuelEntity
import com.autofueltracker.ui.components.Formatters
import com.autofueltracker.ui.state.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefuelsScreen(
    uiState: MainUiState,
    onAddRefuel: (
        odometerKm: Int,
        liters: Double,
        pricePerLiter: Double,
        fuelType: String,
        isFullTank: Boolean,
        note: String
    ) -> Unit,
    onDeleteRefuel: (RefuelEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Жанармай құю тарихы") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Жанармай қосу")
            }
        }
    ) { padding ->
        if (uiState.refuels.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Әзірге жанармай жазбалары жоқ",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Орташа шығынды есептеу үшін '+' батырмасын басыңыз.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.refuels, key = { it.id }) { refuel ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${refuel.fuelType} • ${Formatters.formatDecimal(refuel.liters, 1)} л",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Одометр: ${Formatters.formatKm(refuel.odometerKm)} • ${Formatters.formatDate(refuel.dateMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Сома: ${Formatters.formatKzt(refuel.totalCost)} (${Formatters.formatKzt(refuel.pricePerLiter)}/л)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                if (refuel.note.isNotBlank()) {
                                    Text(
                                        text = refuel.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteRefuel(refuel) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Өшіру",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddRefuelDialog(
            uiState = uiState,
            onDismiss = { showAddDialog = false },
            onConfirm = { odo, liters, price, type, full, note ->
                onAddRefuel(odo, liters, price, type, full, note)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddRefuelDialog(
    uiState: MainUiState,
    onDismiss: () -> Unit,
    onConfirm: (Int, Double, Double, String, Boolean, String) -> Unit
) {
    val fuelTypes = listOf("АИ-92", "АИ-95", "ДТ")
    var selectedFuel by remember {
        mutableStateOf(uiState.carProfile?.defaultFuelType ?: "АИ-92")
    }
    val cachedPrice = uiState.fuelPrices.find { it.fuelType == selectedFuel }?.priceKzt ?: 205.0

    var odometerText by remember {
        mutableStateOf((uiState.carProfile?.currentOdometerKm ?: 0).toString())
    }
    var litersText by remember { mutableStateOf("") }
    var priceText by remember(selectedFuel) { mutableStateOf(cachedPrice.toInt().toString()) }
    var isFullTank by remember { mutableStateOf(true) }
    var noteText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Жанармай қосу") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fuelTypes.forEach { type ->
                        FilterChip(
                            selected = selectedFuel == type,
                            onClick = { selectedFuel = type },
                            label = { Text(type) }
                        )
                    }
                }
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = { odometerText = it },
                    label = { Text("Одометр (км)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = litersText,
                    onValueChange = { litersText = it },
                    label = { Text("Көлемі (литр)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Бағасы (₸/литр)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isFullTank,
                        onCheckedChange = { isFullTank = it }
                    )
                    Text("Толық бак")
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Ескертпе (міндетті емес)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val odo = odometerText.toIntOrNull()
                val liters = litersText.replace(',', '.').toDoubleOrNull()
                val price = priceText.replace(',', '.').toDoubleOrNull()
                if (odo == null || odo <= 0 || liters == null || liters <= 0.0 || price == null || price <= 0.0) {
                    errorText = "Одометр, литр және бағаны дұрыс енгізіңіз"
                } else {
                    onConfirm(odo, liters, price, selectedFuel, isFullTank, noteText)
                }
            }) {
                Text("Сақтау")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Болдырмау")
            }
        }
    )
}
