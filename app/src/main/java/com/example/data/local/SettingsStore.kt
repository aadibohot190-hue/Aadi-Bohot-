package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ganpati_settings")

data class ShopSettings(
    val language: String = "en", // "en" or "hi"
    val shopName: String = "Ganpati Jewellers",
    val shopAddress: String = "",
    val shopPhone: String = "",
    val gstin: String = "",
    val invoicePrefix: String = "GJ",
    val nextInvoiceSeq: Int = 1,
    val defaultGstPercent: Double = 3.0,
    val pinLockEnabled: Boolean = true,
    val autoBackupEnabled: Boolean = true,
    val lastBackupTimestamp: Long = 0L,
    val termsText: String = "Goods once sold will be exchanged as per prevailing purity norms. Subject to local jurisdiction."
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val SHOP_NAME = stringPreferencesKey("shop_name")
        val SHOP_ADDRESS = stringPreferencesKey("shop_address")
        val SHOP_PHONE = stringPreferencesKey("shop_phone")
        val GSTIN = stringPreferencesKey("gstin")
        val INVOICE_PREFIX = stringPreferencesKey("invoice_prefix")
        val NEXT_INVOICE_SEQ = intPreferencesKey("next_invoice_seq")
        val DEFAULT_GST = doublePreferencesKey("default_gst")
        val PIN_LOCK_ENABLED = booleanPreferencesKey("pin_lock_enabled")
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val LAST_BACKUP_TS = longPreferencesKey("last_backup_ts")
        val TERMS_TEXT = stringPreferencesKey("terms_text")
    }

    val settingsFlow: Flow<ShopSettings> = context.dataStore.data.map { prefs ->
        ShopSettings(
            language = prefs[Keys.LANGUAGE] ?: "en",
            shopName = prefs[Keys.SHOP_NAME] ?: "Ganpati Jewellers",
            shopAddress = prefs[Keys.SHOP_ADDRESS] ?: "",
            shopPhone = prefs[Keys.SHOP_PHONE] ?: "",
            gstin = prefs[Keys.GSTIN] ?: "",
            invoicePrefix = prefs[Keys.INVOICE_PREFIX] ?: "GJ",
            nextInvoiceSeq = prefs[Keys.NEXT_INVOICE_SEQ] ?: 1,
            defaultGstPercent = prefs[Keys.DEFAULT_GST] ?: 3.0,
            pinLockEnabled = prefs[Keys.PIN_LOCK_ENABLED] ?: true,
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: true,
            lastBackupTimestamp = prefs[Keys.LAST_BACKUP_TS] ?: 0L,
            termsText = prefs[Keys.TERMS_TEXT] ?: "Goods once sold will be exchanged as per prevailing purity norms. Subject to local jurisdiction."
        )
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun updateShopProfile(name: String, address: String, phone: String, gstin: String, prefix: String, gst: Double, terms: String) {
        context.dataStore.edit {
            it[Keys.SHOP_NAME] = name.ifBlank { "Ganpati Jewellers" }
            it[Keys.SHOP_ADDRESS] = address
            it[Keys.SHOP_PHONE] = phone
            it[Keys.GSTIN] = gstin
            it[Keys.INVOICE_PREFIX] = prefix.ifBlank { "GJ" }
            it[Keys.DEFAULT_GST] = gst
            it[Keys.TERMS_TEXT] = terms
        }
    }

    suspend fun incrementInvoiceSeq(): Int {
        var assigned = 1
        context.dataStore.edit { prefs ->
            assigned = prefs[Keys.NEXT_INVOICE_SEQ] ?: 1
            prefs[Keys.NEXT_INVOICE_SEQ] = assigned + 1
        }
        return assigned
    }

    suspend fun setPinLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PIN_LOCK_ENABLED] = enabled }
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_BACKUP_ENABLED] = enabled }
    }

    suspend fun setLastBackupTimestamp(ts: Long) {
        context.dataStore.edit { it[Keys.LAST_BACKUP_TS] = ts }
    }
}
