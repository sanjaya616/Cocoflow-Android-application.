package com.example.data.firebase

import com.example.data.model.FirebaseConfigInfo

/**
 * Validates BuildConfig Firebase values injected via Secrets Gradle Plugin.
 * Filters empty values and common template placeholders (such as YOUR_FIREBASE_WEB_API_KEY
 * or your-project) so the app never silently connects to a nonexistent placeholder project.
 */
object FirebaseSecretSanitizer {
    const val DEFAULT_PROJECT_ID = "cocoflow-d6d46"
    const val DEFAULT_DATABASE_URL = "https://cocoflow-d6d46-default-rtdb.europe-west1.firebasedatabase.app"
    const val DEFAULT_MACHINE_ID = "cocoflow-01"

    fun isPlaceholderOrBlank(raw: String?): Boolean {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return true
        val lower = value.lowercase()
        return lower == "unset" ||
            lower == "missing" ||
            lower == "null" ||
            lower.startsWith("your_") ||
            lower.startsWith("your-") ||
            lower.contains("your-project") ||
            lower.contains("your_firebase") ||
            lower.contains("your_web_app") ||
            lower.contains("your_sender") ||
            lower.startsWith("replace_") ||
            lower.contains("placeholder")
    }

    fun clean(raw: String?): String =
        if (isPlaceholderOrBlank(raw)) "" else raw!!.trim()

    fun buildConfigInfo(
        rawApiKey: String?,
        rawAppId: String?,
        rawProjectId: String?,
        rawDatabaseUrl: String?,
        rawMachineId: String?,
    ): FirebaseConfigInfo {
        val apiKey = clean(rawApiKey)
        val appId = clean(rawAppId)
        val projectId = clean(rawProjectId).ifEmpty { DEFAULT_PROJECT_ID }
        val databaseUrl = clean(rawDatabaseUrl).ifEmpty { DEFAULT_DATABASE_URL }
        val machineId = clean(rawMachineId).ifEmpty { DEFAULT_MACHINE_ID }

        val placeholderKeys = buildList {
            if (!rawApiKey.isNullOrBlank() && isPlaceholderOrBlank(rawApiKey)) add("VITE_FIREBASE_API_KEY")
            if (!rawAppId.isNullOrBlank() && isPlaceholderOrBlank(rawAppId)) add("VITE_FIREBASE_APP_ID")
            if (!rawProjectId.isNullOrBlank() && isPlaceholderOrBlank(rawProjectId)) add("VITE_FIREBASE_PROJECT_ID")
            if (!rawDatabaseUrl.isNullOrBlank() && isPlaceholderOrBlank(rawDatabaseUrl)) add("VITE_FIREBASE_DATABASE_URL")
        }

        val missingKeys = buildList {
            if (apiKey.isEmpty()) add("VITE_FIREBASE_API_KEY")
            if (appId.isEmpty()) add("VITE_FIREBASE_APP_ID")
        }

        return FirebaseConfigInfo(
            projectId = projectId,
            databaseUrl = databaseUrl,
            machineId = machineId,
            telemetryPath = "/machines/$machineId/telemetry",
            commandsPath = "/machines/$machineId/commands",
            isConfigured = missingKeys.isEmpty(),
            missingKeys = missingKeys,
            placeholderKeysDetected = placeholderKeys,
        )
    }
}
