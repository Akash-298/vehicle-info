package com.example.vehicleinfo.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vehicleinfo.data.AppSettings
import com.example.vehicleinfo.data.DemoVehicleProvider
import com.example.vehicleinfo.data.RetrofitClient
import com.example.vehicleinfo.data.VehicleInfoResponse
import com.example.vehicleinfo.data.VehicleLookupRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val data: VehicleInfoResponse) : UiState()
    data class Error(val message: String) : UiState()
}

class VehicleViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("rto_vehicle_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _recentSearches = MutableStateFlow(loadRecentSearches())
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val standardPlateRegex = Regex("^[A-Z]{2}[0-9]{1,2}[A-Z]{0,3}[0-9]{4}$")
    private val bhPlateRegex = Regex("^[0-9]{2}BH[0-9]{4}[A-Z]{1,2}$")

    private fun loadSettings(): AppSettings = AppSettings(
        demoMode = prefs.getBoolean("demo_mode", true),
        apiEndpointUrl = prefs.getString(
            "api_endpoint_url",
            "https://your-backend-server.com/api/v1/vehicle-lookup"
        ) ?: "https://your-backend-server.com/api/v1/vehicle-lookup",
        apiKey = prefs.getString("api_key", "") ?: ""
    )

    private fun loadRecentSearches(): List<String> {
        val raw = prefs.getString("recent_searches", "") ?: ""
        return raw.split(",").filter { it.isNotBlank() }
    }

    private fun saveRecentSearch(plate: String) {
        val updated = (listOf(plate) + _recentSearches.value.filterNot { it == plate }).take(6)
        _recentSearches.value = updated
        prefs.edit().putString("recent_searches", updated.joinToString(",")).apply()
    }

    fun updateSettings(newSettings: AppSettings) {
        _settings.value = newSettings
        prefs.edit()
            .putBoolean("demo_mode", newSettings.demoMode)
            .putString("api_endpoint_url", newSettings.apiEndpointUrl.trim())
            .putString("api_key", newSettings.apiKey.trim())
            .apply()
    }

    fun lookupVehicle(rawInput: String) {
        val cleaned = rawInput.uppercase().replace(Regex("[^A-Z0-9]"), "")

        if (!standardPlateRegex.matches(cleaned) && !bhPlateRegex.matches(cleaned)) {
            _uiState.value = UiState.Error(
                "Enter a valid Indian vehicle number (e.g., MH31AB1234 or 22BH1234AA)."
            )
            return
        }

        saveRecentSearch(cleaned)

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val currentSettings = _settings.value

            if (currentSettings.demoMode) {
                delay(450)
                _uiState.value = UiState.Success(DemoVehicleProvider.buildDemoResponse(cleaned))
                return@launch
            }

            val endpoint = currentSettings.apiEndpointUrl.trim()
            if (!endpoint.startsWith("http://") && !endpoint.startsWith("https://")) {
                _uiState.value = UiState.Error(
                    "Invalid Backend URL in Settings. Must start with https:// or http://"
                )
                return@launch
            }

            try {
                val headers = buildMap {
                    put("Content-Type", "application/json")
                    if (currentSettings.apiKey.isNotBlank()) {
                        put("X-API-Key", currentSettings.apiKey.trim())
                    }
                }
                val response = RetrofitClient.api.getVehicleInfo(
                    fullUrl = endpoint,
                    headers = headers,
                    request = VehicleLookupRequest(cleaned)
                )
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = UiState.Success(response.body()!!)
                } else {
                    _uiState.value = UiState.Error(
                        "Vehicle details not found (HTTP ${response.code()}). Check your backend proxy or API key."
                    )
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(
                    "Connection failed: ${e.localizedMessage ?: "Check internet or Settings URL."}"
                )
            }
        }
    }
}
