import express from "express";
import axios from "axios";
import "dotenv/config";

const app = express();
app.use(express.json());

const PORT = process.env.PORT || 3000;
const DEMO_MODE = process.env.DEMO_MODE !== "false" || !process.env.RC_API_KEY;

app.get("/health", (_req, res) => {
  res.json({ status: "ok", demo_mode: DEMO_MODE });
});

app.post("/api/v1/vehicle-lookup", async (req, res) => {
  const rcNumber = (req.body.rc_number || "").toUpperCase().replace(/[^A-Z0-9]/g, "");
  if (!rcNumber) {
    return res.status(400).json({ error: "rc_number is required" });
  }

  if (DEMO_MODE) {
    return res.json({
      rc_number: rcNumber,
      rc_status: "ACTIVE",
      owner_name: "RAHUL SHARMA (DEMO)",
      father_name: "SURESH SHARMA",
      present_address: "Civil Lines, Nagpur, Maharashtra - 440001",
      rto_authority: "NAGPUR (CITY) RTO, MAHARASHTRA",
      registration_date: "14-Aug-2023",
      rc_expiry_date: "13-Aug-2038",
      vehicle_class: "Motor Car (LMV)",
      maker: "MARUTI SUZUKI INDIA LTD",
      model: "FRONX DELTA CNG",
      fuel_type: "PETROL / CNG",
      emission_norms: "BHARAT STAGE VI",
      color: "PEARL ARCTIC WHITE",
      chassis_number: "MA3EWB22S00XXXXX1",
      engine_number: "K12MN45XXXXX",
      insurance_company: "HDFC ERGO General Insurance",
      insurance_policy_no: "2311204589123400000",
      insurance_upto: "13-Aug-2027",
      pucc_upto: "10-Nov-2027",
      fitness_upto: "13-Aug-2038",
      road_tax_upto: "LTT (Lifetime Tax)",
      financier: "HDFC BANK LTD",
      blacklist_status: "Not Blacklisted",
      is_demo_data: true
    });
  }

  try {
    const providerRes = await axios.post(
      process.env.RC_API_URL,
      { rc_number: rcNumber },
      {
        headers: {
          "X-API-Key": process.env.RC_API_KEY,
          "Content-Type": "application/json"
        },
        timeout: 20000
      }
    );

    const d = providerRes.data.data || providerRes.data;
    return res.json({
      rc_number: d.rc_number || rcNumber,
      rc_status: d.rc_status || "N/A",
      owner_name: d.owner_name || "N/A",
      father_name: d.father_name || "N/A",
      present_address: d.present_address || "N/A",
      rto_authority: d.registered_at || d.rto || "N/A",
      registration_date: d.registration_date || "N/A",
      rc_expiry_date: d.fit_up_to || d.rc_expiry_date || "N/A",
      vehicle_class: d.vehicle_category || d.class || "N/A",
      maker: d.maker_description || d.maker || "N/A",
      model: d.maker_model || d.model || "N/A",
      fuel_type: d.fuel_type || "N/A",
      emission_norms: d.norms_type || "N/A",
      color: d.color || "N/A",
      chassis_number: d.chassis_number || "N/A",
      engine_number: d.engine_number || "N/A",
      insurance_company: d.insurance_company || "N/A",
      insurance_policy_no: d.insurance_policy_number || "N/A",
      insurance_upto: d.insurance_upto || "N/A",
      pucc_upto: d.pucc_upto || "N/A",
      fitness_upto: d.fit_up_to || "N/A",
      road_tax_upto: d.tax_upto || "N/A",
      financier: d.financer || "None / Cash",
      blacklist_status: d.blacklist_status || "Not Blacklisted",
      is_demo_data: false
    });
  } catch (err) {
    console.error("RC API error:", err.response?.data || err.message);
    return res.status(err.response?.status || 500).json({
      error: "Failed to fetch RC details from provider"
    });
  }
});

app.listen(PORT, () => {
  console.log(`Vehicle Info Proxy running on http://localhost:${PORT} (DEMO_MODE=${DEMO_MODE})`);
});
