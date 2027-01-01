package ai.antigem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

class EtaAppearanceTest {
    @Test fun migrationOnlyWritesForAnOlderOrMalformedVersion() {
        val writes = mutableListOf<EtaAppearance>()
        assertEquals(EtaAppearance(), EtaAppearance.restore(emptyMap<String, Any>()) { writes.add(it) })
        assertEquals(listOf(EtaAppearance()), writes)

        val legacyDefault = mapOf("eta_version" to 1, "eta_monet" to false, "eta_palette" to "tonal_spot",
            "eta_accent" to "system", "eta_black" to false)
        assertEquals(EtaAppearance(), EtaAppearance.restore(legacyDefault) { writes.add(it) })
        assertEquals(2, writes.size)

        val custom = mapOf("eta_version" to 1, "eta_monet" to false, "eta_palette" to "fruit_salad",
            "eta_accent" to "teal", "eta_black" to true)
        val expected = EtaAppearance(false, Palette.FRUIT_SALAD, Accent.TEAL, true)
        assertEquals(expected, EtaAppearance.restore(custom) { writes.add(it) })
        assertEquals(3, writes.size)
        assertEquals(expected, EtaAppearance.restore(custom + ("eta_version" to 2)) { error("Repeated migration") })

        val classicDefault = legacyDefault + ("eta_version" to 2)
        val classic = EtaAppearance(false, Palette.TONAL_SPOT, Accent.SYSTEM, false)
        assertEquals(classic, EtaAppearance.restore(classicDefault) { error("Current classic choice must survive") })

        val malformed = mapOf("eta_version" to "invalid", "eta_accent" to "green")
        val malformedExpected = EtaAppearance(false, Palette.TONAL_SPOT, Accent.GREEN, false)
        assertEquals(malformedExpected, EtaAppearance.restore(malformed) { writes.add(it) })
        assertEquals(4, writes.size)
    }

    @Test fun classicFollowsSystemOrExplicitModeAndIgnoresStoredAccent() {
        val classic = EtaAppearance(monet = false, accent = Accent.RED, pureBlack = true)
        assertEquals(ColorSchemeMode.System, classic.colorMode(dark = true, system = true))
        assertEquals(ColorSchemeMode.Light, classic.colorMode(dark = false, system = false))
        assertEquals(ColorSchemeMode.Dark, classic.colorMode(dark = true, system = false))
        assertNull(classic.seedColor(36) { error("Classic requested a dynamic color") })
    }

    @Test fun legacyIdsAndMalformedChoicesUsePrototypeDefaults() {
        val old = mapOf("eta_version" to 2, "light_id" to "missing", "dark_id" to "custom_1", "eta_palette" to "unknown",
            "eta_accent" to 42, "chat_wallpaper_blur" to true)
        assertEquals(EtaAppearance(), EtaAppearance.read(old))
        assertEquals(EtaAppearance(), EtaAppearance.restore(old) { error("Current choices must not be rewritten") })
    }

    @Test fun malformedLegacyChoiceUsesClassicFallback() {
        val old = mapOf("eta_version" to 1, "eta_palette" to "unknown", "eta_accent" to 42)
        assertEquals(EtaAppearance(false, Palette.TONAL_SPOT, Accent.SYSTEM, false), EtaAppearance.restore(old) { })
    }

    @Test fun legacyPreferencesWithoutEtaKeysKeepClassicAppearance() {
        val old = mapOf("light_id" to "antigem_light", "dark_id" to "antigem_dark")
        val expected = EtaAppearance(false, Palette.TONAL_SPOT, Accent.SYSTEM, false)
        assertEquals(expected, EtaAppearance.restore(old) { })
    }

    @Test fun hiddenChoicesSurviveRestore() {
        val saved = mapOf("eta_version" to 2, "eta_monet" to false, "eta_palette" to "fruit_salad",
            "eta_accent" to "teal", "eta_black" to true)
        val expected = EtaAppearance(false, Palette.FRUIT_SALAD, Accent.TEAL, true)
        repeat(2) { assertEquals(expected, EtaAppearance.read(saved)) }
    }

    @Test fun classicChatDoesNotChangeTheBaseScheme() {
        val classic = EtaAppearance(monet = false, pureBlack = true)
        val base = darkColorScheme()
        val night = base.homeChat(classic, true)
        assertEquals(Color.Black, base.surface)
        assertEquals(Color(0xFF141414), night.surface)
        assertEquals(night.surface, night.background)
        assertEquals(Color(0xFF1C1C1C), night.surfaceVariant)
        assertEquals(Color(0xFF242424), night.surfaceContainer)
        assertEquals(Color(0xFF292929), night.surfaceContainerHigh)
        assertEquals(Color(0xFFF2F2F2), night.onSurface)
        assertEquals(Color(0xFFF2F2F2).copy(alpha = .65f), night.onSurfaceVariantSummary)
        assertEquals(Color(0xFFF2F2F2).copy(alpha = .48f), night.onSurfaceVariantActions)
        assertEquals(Color(0xFF277AF7), night.primary)
        assertEquals(Color(0xFF404040), night.outline)
        assertEquals(Color(0xFF393939), night.dividerLine)
        val day = lightColorScheme().homeChat(classic, false)
        assertEquals(Color(0xFFF7F7F7), day.surface)
        assertEquals(Color.White, day.background)
        assertEquals(Color(0xFFF3F3F3), day.surfaceVariant)
        assertEquals(Color.White, day.surfaceContainer)
        assertEquals(Color.Black, day.onSurface)
        assertEquals(Color(0x99000000), day.onSurfaceVariantSummary)
        assertEquals(Color(0x66000000), day.onSurfaceVariantActions)
        assertEquals(Color(0xFF3482FF), day.primary)
        assertEquals(Color(0xFFD9D9D9), day.outline)
        assertEquals(Color(0xFFE0E0E0), day.dividerLine)
        assertEquals(0xFFF0F0F0L, day.asAppTheme(false, "Eta").colors["user_bubble"])
    }

    @Test fun monetInterpolatesOnlyTheDarkPane() {
        val monet = EtaAppearance(monet = true, palette = Palette.TONAL_SPOT, accent = Accent.SYSTEM, pureBlack = false)
        val dark = darkColorScheme(surface = Color(0xFF181920))
        val normal = dark.homeChat(monet, true)
        assertEquals(dark.surface, normal.surface)
        assertEquals(lerp(dark.surface, dark.surfaceContainer, .5f), normal.surfaceVariant)
        val black = monet.copy(pureBlack = true)
        val oled = dark.homeChat(black, true)
        assertEquals(Color.Black, oled.surface)
        assertEquals(Color.Black, oled.background)
        assertEquals(lerp(Color.Black, dark.surfaceContainer, .75f), oled.surfaceVariant)
        val day = lightColorScheme().homeChat(black, false)
        assertEquals(day.surfaceContainer, day.surfaceVariant)
        assertEquals(Color.White, day.background)
    }
}
