package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cocoflowDataStore: DataStore<Preferences> by preferencesDataStore(name = "cocoflow_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val PAUSE_IN_BACKGROUND = booleanPreferencesKey("pause_in_background")
        val NOTIFY_CYCLE_COMPLETE = booleanPreferencesKey("notify_cycle_complete")
        val NOTIFY_LOW_WATER = booleanPreferencesKey("notify_low_water")
        val NOTIFY_FILTER_REMINDER = booleanPreferencesKey("notify_filter_reminder")
        val NOTIFY_SAFETY_FAULT = booleanPreferencesKey("notify_safety_fault")
    }

    val preferencesFlow: Flow<AppPreferences> = context.cocoflowDataStore.data.map { prefs ->
        AppPreferences(
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            pauseListenerInBackground = prefs[Keys.PAUSE_IN_BACKGROUND] ?: true,
            notifyCycleComplete = prefs[Keys.NOTIFY_CYCLE_COMPLETE] ?: true,
            notifyLowWater = prefs[Keys.NOTIFY_LOW_WATER] ?: true,
            notifyFilterReminder = prefs[Keys.NOTIFY_FILTER_REMINDER] ?: true,
            notifySafetyFault = prefs[Keys.NOTIFY_SAFETY_FAULT] ?: true,
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.cocoflowDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setPauseListenerInBackground(enabled: Boolean) {
        context.cocoflowDataStore.edit { it[Keys.PAUSE_IN_BACKGROUND] = enabled }
    }

    suspend fun updateNotificationSetting(
        cycleComplete: Boolean? = null,
        lowWater: Boolean? = null,
        filterReminder: Boolean? = null,
        safetyFault: Boolean? = null,
    ) {
        context.cocoflowDataStore.edit { prefs ->
            cycleComplete?.let { prefs[Keys.NOTIFY_CYCLE_COMPLETE] = it }
            lowWater?.let { prefs[Keys.NOTIFY_LOW_WATER] = it }
            filterReminder?.let { prefs[Keys.NOTIFY_FILTER_REMINDER] = it }
            safetyFault?.let { prefs[Keys.NOTIFY_SAFETY_FAULT] = it }
        }
    }
}
