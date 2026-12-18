# RTO Vehicle Info (Android + GitHub Actions Ready)

Native Android app (Kotlin + Jetpack Compose + Material 3) to look up Indian vehicle Registration Certificate (RC) details from a vehicle registration number, preconfigured to build an installable APK automatically on **GitHub Actions**.

## Build the APK on GitHub (No Android Studio Needed)

1. Unzip `RTOVehicleInfoApp-v2.zip`.
2. Create a new repository on GitHub.
3. Upload all files and folders (make sure the `.github` folder is included — if uploading via browser, ensure hidden files/folders are visible, or push via Git).
4. Open the **Actions** tab in your GitHub repository.
5. Wait for **Build Android Debug APK** to finish (takes ~2–4 minutes on first run).
6. Click the completed workflow run and download **RTOVehicleInfo-debug-apk** under **Artifacts**.
7. Extract and install `app-debug.apk` on your Android phone.

## Using the App

- **Instant Demo Mode (Default):** Works immediately after installing the APK so you can test plate validation (`MH31AB1234`, `DL01CA9999`, `22BH1234AA`), UI cards, search history, and WhatsApp/text sharing.
- **Connect Live Vahan / RC API:**
  1. Deploy `backend-proxy/` (e.g., on Render, Railway, or a VPS) and add your licensed Vahan RC API credentials (`RC_API_URL`, `RC_API_KEY`, `DEMO_MODE=false`) in `.env`.
  2. Open the app, tap the **Settings (gear)** icon in the top-right corner, turn off **Demo Mode**, and enter your backend URL (e.g., `https://your-server.onrender.com/api/v1/vehicle-lookup`).

## Project Structure

- `.github/workflows/build-apk.yml` — Automated GitHub Actions APK build workflow
- `app/` — Android Kotlin + Jetpack Compose source code & resources
- `backend-proxy/` — Secure Node.js Express proxy server for licensed RC APIs
