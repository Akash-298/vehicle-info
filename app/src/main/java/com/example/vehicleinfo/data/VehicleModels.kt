package com.example.vehicleinfo.data

import com.google.gson.annotations.SerializedName

data class VehicleLookupRequest(
    @SerializedName("rc_number") val rcNumber: String
)

data class VehicleInfoResponse(
    @SerializedName("rc_number") val rcNumber: String = "",
    @SerializedName("rc_status") val rcStatus: String = "N/A",
    @SerializedName("owner_name") val ownerName: String = "N/A",
    @SerializedName("father_name") val fatherName: String = "N/A",
    @SerializedName("present_address") val presentAddress: String = "N/A",
    @SerializedName("rto_authority") val rtoAuthority: String = "N/A",
    @SerializedName("registration_date") val registrationDate: String = "N/A",
    @SerializedName("rc_expiry_date") val rcExpiryDate: String = "N/A",
    @SerializedName("vehicle_class") val vehicleClass: String = "N/A",
    @SerializedName("maker") val maker: String = "N/A",
    @SerializedName("model") val model: String = "N/A",
    @SerializedName("fuel_type") val fuelType: String = "N/A",
    @SerializedName("emission_norms") val emissionNorms: String = "N/A",
    @SerializedName("color") val color: String = "N/A",
    @SerializedName("chassis_number") val chassisNumber: String = "N/A",
    @SerializedName("engine_number") val engineNumber: String = "N/A",
    @SerializedName("insurance_company") val insuranceCompany: String = "N/A",
    @SerializedName("insurance_policy_no") val insurancePolicyNo: String = "N/A",
    @SerializedName("insurance_upto") val insuranceUpto: String = "N/A",
    @SerializedName("pucc_upto") val puccUpto: String = "N/A",
    @SerializedName("fitness_upto") val fitnessUpto: String = "N/A",
    @SerializedName("road_tax_upto") val roadTaxUpto: String = "N/A",
    @SerializedName("financier") val financier: String = "None / Cash",
    @SerializedName("blacklist_status") val blacklistStatus: String = "Not Blacklisted",
    @SerializedName("is_demo_data") val isDemoData: Boolean = false
) {
    fun toShareText(): String = buildString {
        appendLine("Vehicle RC Summary: $rcNumber")
        appendLine("Status: $rcStatus")
        appendLine("Owner: $ownerName")
        appendLine("Maker/Model: $maker $model ($fuelType)")
        appendLine("Class: $vehicleClass | Color: $color")
        appendLine("RTO: $rtoAuthority")
        appendLine("Reg Date: $registrationDate | Valid Upto: $rcExpiryDate")
        appendLine("Chassis: $chassisNumber | Engine: $engineNumber")
        appendLine("Insurance: $insuranceCompany (Upto $insuranceUpto)")
        appendLine("PUCC Upto: $puccUpto | Fitness Upto: $fitnessUpto")
        appendLine("Financier: $financier | Blacklist: $blacklistStatus")
    }
}

data class AppSettings(
    val demoMode: Boolean = true,
    val apiEndpointUrl: String = "https://your-backend-server.com/api/v1/vehicle-lookup",
    val apiKey: String = ""
)
