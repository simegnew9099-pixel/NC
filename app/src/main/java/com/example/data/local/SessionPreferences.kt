package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "covenant_prefs")

class SessionPreferences(private val context: Context) {
  private val keyEmail = stringPreferencesKey("logged_in_email")
  private val keyLanguage = stringPreferencesKey("app_language")

  val loggedInEmail: Flow<String?> =
    context.dataStore.data.map { prefs -> prefs[keyEmail]?.takeIf { it.isNotBlank() } }

  val appLanguage: Flow<AppLanguage> =
    context.dataStore.data.map { prefs ->
      if (prefs[keyLanguage] == AppLanguage.AM.code) AppLanguage.AM else AppLanguage.EN
    }

  suspend fun setLoggedInEmail(email: String?) {
    context.dataStore.edit { prefs ->
      if (email.isNullOrBlank()) prefs.remove(keyEmail) else prefs[keyEmail] = email
    }
  }

  suspend fun setAppLanguage(language: AppLanguage) {
    context.dataStore.edit { prefs -> prefs[keyLanguage] = language.code }
  }
}
