package com.example.vehicleinfo.data

object DemoVehicleProvider {
    private val rtoMap = mapOf(
        "MH31" to ("NAGPUR (CITY) RTO, MAHARASHTRA" to "Civil Lines, Nagpur, Maharashtra - 440001"),
        "MH40" to ("NAGPUR (RURAL) RTO, MAHARASHTRA" to "Wadi, Nagpur, Maharashtra - 440023"),
        "MH49" to ("NAGPUR (EAST) RTO, MAHARASHTRA" to "Bhandara Road, Nagpur, Maharashtra - 440008"),
        "MH12" to ("PUNE RTO, MAHARASHTRA" to "Sangamwadi, Pune, Maharashtra - 411001"),
        "MH01" to ("MUMBAI (CENTRAL) RTO, MAHARASHTRA" to "Tardeo, Mumbai, Maharashtra - 400034"),
        "DL01" to ("MALL ROAD RTO, DELHI" to "Civil Lines, North Delhi, Delhi - 110054"),
        "HR26" to ("GURUGRAM RTO, HARYANA" to "Sector 14, Gurugram, Haryana - 122001"),
        "UP32" to ("LUCKNOW RTO, UTTAR PRADESH" to "Transport Nagar, Lucknow, UP - 226012"),
        "KA01" to ("BENGALURU CENTRAL RTO, KARNATAKA" to "Koramangala, Bengaluru, Karnataka - 560034"),
        "GJ01" to ("AHMEDABAD RTO, GUJARAT" to "Subhash Bridge, Ahmedabad, Gujarat - 380027"),
        "TN01" to ("CHENNAI CENTRAL RTO, TAMIL NADU" to "Ayanavaram, Chennai, Tamil Nadu - 600023")
    )

    private val stateMap = mapOf(
        "MH" to "MAHARASHTRA",
        "DL" to "DELHI",
        "HR" to "HARYANA",
        "UP" to "UTTAR PRADESH",
        "KA" to "KARNATAKA",
        "GJ" to "GUJARAT",
        "TN" to "TAMIL NADU",
        "RJ" to "RAJASTHAN",
        "MP" to "MADHYA PRADESH",
        "TS" to "TELANGANA",
        "AP" to "ANDHRA PRADESH",
        "WB" to "WEST BENGAL",
        "KL" to "KERALA",
        "PB" to "PUNJAB",
        "BR" to "BIHAR",
        "CG" to "CHHATTISGARH"
    )

    fun buildDemoResponse(rcNumber: String): VehicleInfoResponse {
        val isBhSeries = Regex("^[0-9]{2}BH.*").matches(rcNumber)
        val prefix4 = rcNumber.take(4)
        val prefix2 = rcNumber.take(2)

        val (rtoAuthority, address) = when {
            isBhSeries -> "BHARAT SERIES (MoRTH CENTRAL)" to "Pan-India Transferable Registration (Demo)"
            rtoMap.containsKey(prefix4) -> rtoMap[prefix4]!!
            stateMap.containsKey(prefix2) -> {
                val st = stateMap[prefix2]!!
                "$prefix4 RTO, $st" to "District HQ, $st"
            }
            else -> "$prefix4 REGIONAL TRANSPORT OFFICE" to "India (Demo Record)"
        }

        val sampleModels = listOf(
            Triple("MARUTI SUZUKI INDIA LTD", "FRONX DELTA CNG", "PETROL / CNG"),
            Triple("TATA MOTORS PASSENGER VEHICLES", "NEXON EV EMPOWERED 45", "ELECTRIC (BOV)"),
            Triple("HYUNDAI MOTOR INDIA LTD", "CRETA SX PETROL", "PETROL"),
            Triple("MAHINDRA & MAHINDRA LTD", "XUV 3XO AX5", "DIESEL")
        )
        val pick = sampleModels[Math.abs(rcNumber.hashCode()) % sampleModels.size]

        return VehicleInfoResponse(
            rcNumber = rcNumber,
            rcStatus = "ACTIVE",
            ownerName = "RAHUL SHARMA (DEMO)",
            fatherName = "SURESH SHARMA",
            presentAddress = address,
            rtoAuthority = rtoAuthority,
            registrationDate = "14-Aug-2023",
            rcExpiryDate = "13-Aug-2038",
            vehicleClass = "Motor Car (LMV)",
            maker = pick.first,
            model = pick.second,
            fuelType = pick.third,
            emissionNorms = if (pick.third.contains("ELECTRIC")) "ZERO EMISSION (EV)" else "BHARAT STAGE VI",
            color = "PEARL ARCTIC WHITE",
            chassisNumber = "MA3EWB22S00${rcNumber.takeLast(4)}X",
            engineNumber = "K12MN45${rcNumber.takeLast(4)}",
            insuranceCompany = "HDFC ERGO General Insurance",
            insurancePolicyNo = "2311204589${rcNumber.takeLast(4)}000",
            insuranceUpto = "13-Aug-2027",
            puccUpto = if (pick.third.contains("ELECTRIC")) "Exempt (Electric)" else "10-Nov-2027",
            fitnessUpto = "13-Aug-2038",
            roadTaxUpto = "LTT (Lifetime Tax)",
            financier = "HDFC BANK LTD",
            blacklistStatus = "Not Blacklisted",
            isDemoData = true
        )
    }
}
