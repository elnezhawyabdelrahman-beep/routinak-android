package com.routinak.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.routinakDataStore by preferencesDataStore(name = "routinak_preferences")

object PreferenceKeys {
    val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    val ONBOARDING_ANSWERS = stringPreferencesKey("onboarding_answers")
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val ENGLISH_LANGUAGE = booleanPreferencesKey("english_language")
}
