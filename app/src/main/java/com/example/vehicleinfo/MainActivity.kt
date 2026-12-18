package com.example.vehicleinfo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vehicleinfo.data.AppSettings
import com.example.vehicleinfo.data.VehicleInfoResponse
import com.example.vehicleinfo.ui.UiState
import com.example.vehicleinfo.ui.VehicleViewModel
import com.example.vehicleinfo.ui.theme.RTOVehicleInfoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RTOVehicleInfoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    VehicleInfoScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleInfoScreen(viewModel: VehicleViewModel = viewModel()) {
    var vehicleNumber by remember { mutableStateOf("") }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun performSearch(query: String = vehicleNumber) {
        keyboardController?.hide()
        vehicleNumber = query.uppercase()
        viewModel.lookupVehicle(query)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("RTO Vehicle Info", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    if (uiState is UiState.Success) {
                        val info = (uiState as UiState.Success).data
                        IconButton(onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Vehicle Info - ${info.rcNumber}")
                                putExtra(Intent.EXTRA_TEXT, info.toShareText())
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Vehicle Details"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share details")
                        }
                    }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "API Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = vehicleNumber,
                onValueChange = { vehicleNumber = it.uppercase() },
                label = { Text("Vehicle Number (e.g. MH31AB1234)") },
                singleLine = true,
                trailingIcon = {
                    if (vehicleNumber.isNotEmpty()) {
                        IconButton(onClick = { vehicleNumber = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(onSearch = { performSearch() }),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { performSearch() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (settings.demoMode) "Search Vehicle (Demo Mode)" else "Search Vehicle (Live API)")
            }

            if (recentSearches.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(recentSearches) { plate ->
                        AssistChip(
                            onClick = { performSearch(plate) },
                            label = { Text(plate) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (val state = uiState) {
                is UiState.Idle -> {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Enter any Indian Registration Number",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Supports standard RTO plates (MH31AB1234) and Bharat Series plates (22BH1234AA). Tap the gear icon in the top bar to switch between Demo Mode and your live backend API.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is UiState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                is UiState.Success -> {
                    VehicleDetailsList(state.data)
                }
            }
        }
    }

    if (showSettingsDialog) {
        ApiSettingsDialog(
            currentSettings = settings,
            onDismiss = { showSettingsDialog = false },
            onSave = { updated ->
                viewModel.updateSettings(updated)
                showSettingsDialog = false
            }
        )
    }
}

@Composable
fun NumberPlateBanner(info: VehicleInfoResponse) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(2.dp, Color(0xFF1E293B)),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .background(Color(0xFF1565C0))
                    .padding(horizontal = 10.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "IND",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = info.rcNumber,
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "${info.maker} ${info.model}",
                    color = Color(0xFF475569),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Surface(
                color = if (info.rcStatus.equals("ACTIVE", ignoreCase = true)) {
                    Color(0xFFDCFCE7)
                } else {
                    Color(0xFFFEE2E2)
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Text(
                    text = info.rcStatus,
                    color = if (info.rcStatus.equals("ACTIVE", ignoreCase = true)) {
                        Color(0xFF166534)
                    } else {
                        Color(0xFF991B1B)
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun VehicleDetailsList(info: VehicleInfoResponse) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            NumberPlateBanner(info)
        }
        if (info.isDemoData) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Demo Mode Active: Showing sample data. Open Settings (top-right gear) and add your live backend proxy URL to fetch real Vahan RC records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        item {
            InfoSectionCard(
                title = "Registration & Owner",
                rows = listOf(
                    "RC Number" to info.rcNumber,
                    "RC Status" to info.rcStatus,
                    "Owner Name" to info.ownerName,
                    "S/O / D/O / W/O" to info.fatherName,
                    "RTO Authority" to info.rtoAuthority,
                    "Registered On" to info.registrationDate,
                    "RC Valid Upto" to info.rcExpiryDate,
                    "Address" to info.presentAddress
                )
            )
        }
        item {
            InfoSectionCard(
                title = "Vehicle Specifications",
                rows = listOf(
                    "Maker" to info.maker,
                    "Model" to info.model,
                    "Vehicle Class" to info.vehicleClass,
                    "Fuel Type" to info.fuelType,
                    "Emission Norms" to info.emissionNorms,
                    "Color" to info.color,
                    "Chassis No." to info.chassisNumber,
                    "Engine No." to info.engineNumber
                )
            )
        }
        item {
            InfoSectionCard(
                title = "Insurance & Compliance",
                rows = listOf(
                    "Insurance Co." to info.insuranceCompany,
                    "Policy No." to info.insurancePolicyNo,
                    "Insurance Upto" to info.insuranceUpto,
                    "PUCC Valid Upto" to info.puccUpto,
                    "Fitness Upto" to info.fitnessUpto,
                    "Road Tax Upto" to info.roadTaxUpto
                )
            )
        }
        item {
            InfoSectionCard(
                title = "Finance & Legal Status",
                rows = listOf(
                    "Financier (HPA)" to info.financier,
                    "Blacklist Status" to info.blacklistStatus
                )
            )
        }
    }
}

@Composable
fun InfoSectionCard(title: String, rows: List<Pair<String, String>>) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            rows.forEachIndexed { index, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(0.42f)
                    )
                    Text(
                        text = value.ifBlank { "N/A" },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(0.58f)
                    )
                }
                if (index < rows.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }
}

@Composable
fun ApiSettingsDialog(
    currentSettings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (AppSettings) -> Unit
) {
    var demoMode by remember { mutableStateOf(currentSettings.demoMode) }
    var endpointUrl by remember { mutableStateOf(currentSettings.apiEndpointUrl) }
    var apiKey by remember { mutableStateOf(currentSettings.apiKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("API & Server Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Built-in Demo Mode", fontWeight = FontWeight.Medium)
                        Text(
                            "Test the app offline with sample RC data",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = demoMode, onCheckedChange = { demoMode = it })
                }

                OutlinedTextField(
                    value = endpointUrl,
                    onValueChange = { endpointUrl = it },
                    label = { Text("Backend Proxy Endpoint URL") },
                    placeholder = { Text("https://your-server.com/api/v1/vehicle-lookup") },
                    enabled = !demoMode,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("Optional X-API-Key Header") },
                    enabled = !demoMode,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    AppSettings(
                        demoMode = demoMode,
                        apiEndpointUrl = endpointUrl,
                        apiKey = apiKey
                    )
                )
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
