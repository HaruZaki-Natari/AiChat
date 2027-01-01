package ai.antigem.theme

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Test

class EtaMigrationTest {
    @Test fun restoreTwiceKeepsLegacyPreferencesAndSavesTheWholeSelection() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "eta-migration-${UUID.randomUUID()}"
        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        try {
            prefs.edit().putString("light_id", "antigem_light").putString("dark_id", "custom_night")
                .putString("chat_wallpaper_mode", "picture").putBoolean("eta_monet", false)
                .putString("eta_palette", "fidelity").putString("eta_accent", "pink")
                .putBoolean("eta_black", true).apply()
            val original = prefs.all
            val expected = EtaAppearance(false, Palette.FIDELITY, Accent.PINK, true)
            assertEquals(expected, EtaAppearance.restore(original) { it.save(prefs) })
            val saved = prefs.all
            assertEquals(2, saved["eta_version"])
            assertEquals(false, saved["eta_monet"])
            original.forEach { (key, value) -> assertEquals(key, value, saved[key]) }
            assertEquals(expected, EtaAppearance.restore(saved) { error("Already migrated") })
            assertEquals(saved, prefs.all)
        } finally {
            context.deleteSharedPreferences(name)
        }
    }

    @Test fun missingLegacyFieldsKeepClassicDefaults() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "eta-partial-migration-${UUID.randomUUID()}"
        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        try {
            prefs.edit().putString("eta_accent", "green").apply()
            val original = prefs.all
            val expected = EtaAppearance(false, Palette.TONAL_SPOT, Accent.GREEN, false)
            assertEquals(expected, EtaAppearance.restore(original) { it.save(prefs) })
            assertEquals(2, prefs.all["eta_version"])
            assertEquals(false, prefs.all["eta_monet"])
            assertEquals(original["eta_accent"], prefs.all["eta_accent"])
        } finally {
            context.deleteSharedPreferences(name)
        }
    }
}
