package com.example.pocketpt.data

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.roDataStore by preferencesDataStore(name = "ro_data_store")