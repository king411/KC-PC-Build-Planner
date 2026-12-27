package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.ShopBranding
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.shopSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "king_computer_settings"
)

data class ShopSettings(
    val assemblyChargeInr: Int = ShopBranding.DEFAULT_ASSEMBLY_CHARGE,
    val gstEnabled: Boolean = true,
    val gstPercent: Int = ShopBranding.DEFAULT_GST_PERCENT,
    val quoteValidityDays: Int = ShopBranding.DEFAULT_VALIDITY_DAYS,
    val termsText: String = ShopBranding.DEFAULT_TERMS,
    val adminPin: String = ShopBranding.DEFAULT_ADMIN_PIN,
    val nextQuoteSeq: Int = 1,
)

class ShopSettingsRepository(private val context: Context) {
    private object Keys {
        val ASSEMBLY_CHARGE = intPreferencesKey("assembly_charge_inr")
        val GST_ENABLED = booleanPreferencesKey("gst_enabled")
        val GST_PERCENT = intPreferencesKey("gst_percent")
        val VALIDITY_DAYS = intPreferencesKey("quote_validity_days")
        val TERMS_TEXT = stringPreferencesKey("terms_text")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val NEXT_QUOTE_SEQ = intPreferencesKey("next_quote_seq")
    }

    val settingsFlow: Flow<ShopSettings> = context.shopSettingsDataStore.data.map { prefs ->
        ShopSettings(
            assemblyChargeInr = prefs[Keys.ASSEMBLY_CHARGE] ?: ShopBranding.DEFAULT_ASSEMBLY_CHARGE,
            gstEnabled = prefs[Keys.GST_ENABLED] ?: true,
            gstPercent = prefs[Keys.GST_PERCENT] ?: ShopBranding.DEFAULT_GST_PERCENT,
            quoteValidityDays = prefs[Keys.VALIDITY_DAYS] ?: ShopBranding.DEFAULT_VALIDITY_DAYS,
            termsText = prefs[Keys.TERMS_TEXT] ?: ShopBranding.DEFAULT_TERMS,
            adminPin = prefs[Keys.ADMIN_PIN] ?: ShopBranding.DEFAULT_ADMIN_PIN,
            nextQuoteSeq = prefs[Keys.NEXT_QUOTE_SEQ] ?: 1,
        )
    }

    suspend fun getCurrent(): ShopSettings = settingsFlow.first()

    suspend fun updateSettings(
        assemblyChargeInr: Int,
        gstEnabled: Boolean,
        gstPercent: Int,
        quoteValidityDays: Int,
        termsText: String,
    ) {
        context.shopSettingsDataStore.edit { prefs ->
            prefs[Keys.ASSEMBLY_CHARGE] = assemblyChargeInr.coerceAtLeast(0)
            prefs[Keys.GST_ENABLED] = gstEnabled
            prefs[Keys.GST_PERCENT] = gstPercent.coerceIn(0, 28)
            prefs[Keys.VALIDITY_DAYS] = quoteValidityDays.coerceIn(1, 90)
            prefs[Keys.TERMS_TEXT] = termsText.trim().ifBlank { ShopBranding.DEFAULT_TERMS }
        }
    }

    suspend fun updateAdminPin(newPin: String) {
        context.shopSettingsDataStore.edit { prefs ->
            prefs[Keys.ADMIN_PIN] = newPin.trim()
        }
    }

    /** Atomically allocates the next KC-Q-XXXX quote number. */
    suspend fun allocateNextQuoteNumber(): String {
        var allocated = 1
        context.shopSettingsDataStore.edit { prefs ->
            val current = prefs[Keys.NEXT_QUOTE_SEQ] ?: 1
            allocated = current
            prefs[Keys.NEXT_QUOTE_SEQ] = current + 1
        }
        return String.format(Locale.US, "KC-Q-%04d", allocated)
    }
}
