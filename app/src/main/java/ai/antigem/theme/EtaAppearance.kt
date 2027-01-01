// Adapted from Mangi-11/Eta 0fbbd4b, AppearanceSettings.kt and AgentAppTheme.kt, 2026-12-15.
// GPL-3.0. See docs/eta_ui_guide/PROGRESS.md for changes and third-party notices.
package ai.antigem.theme

import ai.antigem.i18n.L
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

internal enum class Palette(val style: ThemePaletteStyle) {
    TONAL_SPOT(ThemePaletteStyle.TonalSpot), NEUTRAL(ThemePaletteStyle.Neutral),
    VIBRANT(ThemePaletteStyle.Vibrant), EXPRESSIVE(ThemePaletteStyle.Expressive),
    RAINBOW(ThemePaletteStyle.Rainbow), FRUIT_SALAD(ThemePaletteStyle.FruitSalad),
    MONOCHROME(ThemePaletteStyle.Monochrome), FIDELITY(ThemePaletteStyle.Fidelity),
    CONTENT(ThemePaletteStyle.Content), CMF(ThemePaletteStyle.Cmf)
}

internal enum class Accent(val seed: Color?) {
    SYSTEM(null), BLUE(Color(0xFF4285F4)), PURPLE(Color(0xFF7C4DFF)), PINK(Color(0xFFE91E63)),
    RED(Color(0xFF7F1D1D)), ORANGE(Color(0xFFFF5722)), YELLOW(Color(0xFFFBBC04)),
    GREEN(Color(0xFF34A853)), TEAL(Color(0xFF00BCD4))
}

// Mode remains in AuthPreferences so a restored DataStore and all existing windows share one writer.
internal data class EtaAppearance(
    val monet: Boolean = true,
    val palette: Palette = Palette.EXPRESSIVE,
    val accent: Accent = Accent.RED,
    val pureBlack: Boolean = true
) {
    /** The signature of the Crimson Prototype appearance, not a separate preference that could get out of sync. */
    val isPrototype: Boolean get() = monet && palette == Palette.EXPRESSIVE && accent == Accent.RED && pureBlack

    companion object {
        private val etaKeys = listOf("eta_monet", "eta_palette", "eta_accent", "eta_black")
        private val legacyKeys = listOf("light_id", "dark_id", "chat_wallpaper_mode", "chat_wallpaper_blur",
            "chat_wallpaper_selection", "chat_wallpaper_has_picture", "chat_wallpaper_fade", "chat_wallpaper_art_fade")

        fun restore(values: Map<String, *>, save: (EtaAppearance) -> Unit): EtaAppearance {
            val version = values["eta_version"] as? Int ?: 0
            // Version 1 stored the old Eta defaults. Migrate only that exact default selection; custom choices stay intact.
            val legacyDefault = version < 2 && values["eta_monet"] == false && values["eta_palette"] == "tonal_spot" &&
                values["eta_accent"] == "system" && values["eta_black"] == false
            val hasEtaSelection = etaKeys.any { values.containsKey(it) }
            val hasLegacySelection = legacyKeys.any { values.containsKey(it) }
            val selection = when {
                legacyDefault || (!hasEtaSelection && !hasLegacySelection) -> EtaAppearance()
                version < 2 || !hasEtaSelection -> readLegacy(values)
                else -> read(values)
            }
            if (legacyDefault || version < 2 || !hasEtaSelection) save(selection)
            return selection
        }

        /** Read a version-1 selection without letting new defaults fill in missing legacy fields. */
        private fun readLegacy(values: Map<String, *>): EtaAppearance = EtaAppearance(
            monet = values["eta_monet"] as? Boolean ?: false,
            palette = Palette.entries.firstOrNull { it.name.lowercase() == values["eta_palette"] } ?: Palette.TONAL_SPOT,
            accent = Accent.entries.firstOrNull { it.name.lowercase() == values["eta_accent"] } ?: Accent.SYSTEM,
            pureBlack = values["eta_black"] as? Boolean ?: false
        )

        fun read(values: Map<String, *>): EtaAppearance = EtaAppearance(
            monet = values["eta_monet"] as? Boolean ?: true,
            palette = Palette.entries.firstOrNull { it.name.lowercase() == values["eta_palette"] } ?: Palette.EXPRESSIVE,
            accent = Accent.entries.firstOrNull { it.name.lowercase() == values["eta_accent"] } ?: Accent.RED,
            pureBlack = values["eta_black"] as? Boolean ?: true
        )
    }
}

internal fun EtaAppearance.colorMode(dark: Boolean, system: Boolean): ColorSchemeMode =
    when {
        // Prototype keeps its own crimson seed even when the phone follows the system theme.
        isPrototype -> if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight
        monet && system -> ColorSchemeMode.MonetSystem
        monet && dark -> ColorSchemeMode.MonetDark
        monet -> ColorSchemeMode.MonetLight
        system -> ColorSchemeMode.System
        dark -> ColorSchemeMode.Dark
        else -> ColorSchemeMode.Light
    }

// Resolve a dynamic color only for a System accent that actually needs one.
internal inline fun EtaAppearance.seedColor(sdk: Int, systemPrimary: () -> Color): Color? =
    when {
        !monet -> null
        accent != Accent.SYSTEM -> accent.seed
        sdk < 31 -> Accent.BLUE.seed
        palette == Palette.TONAL_SPOT -> null
        else -> systemPrimary()
    }

@Composable
internal fun EtaAppearance.rememberController(
    dark: Boolean,
    system: Boolean,
    sdk: Int,
    systemPrimary: () -> Color = { Accent.BLUE.seed ?: Color(0xFF4285F4) },
): ThemeController {
    val mode = colorMode(dark, system)
    val seed = seedColor(sdk, systemPrimary)
    return remember(mode, seed, palette, dark) {
        ThemeController(colorSchemeMode = mode, keyColor = seed, paletteStyle = palette.style,
            colorSpec = ThemeColorSpec.Spec2025, isDark = dark)
    }
}

@Composable
internal fun buildBaseScheme(
    appearance: EtaAppearance,
    dark: Boolean,
    controller: ThemeController,
    languageVersion: Int,
): EtaScheme {
    val raw = controller.currentColors()
    val name = remember(languageVersion, appearance, dark) { appearance.summary(dark) }
    // Controller results precede the mutable copy held by MiuixTheme.
    return remember(raw, dark, appearance, name) {
        val colors = when {
            appearance.isPrototype && dark -> raw.copy(
                background = Color(0xFF100709), surface = Color(0xFF1A0B10), surfaceVariant = Color(0xFF2A1018)
            )
            dark && appearance.monet && appearance.pureBlack -> raw.copy(background = Color.Black, surface = Color.Black)
            else -> raw
        }
        EtaScheme(colors, dark, name)
    }
}

internal fun Colors.homeChat(appearance: EtaAppearance, dark: Boolean): Colors = when {
    !dark -> copy(surfaceVariant = if (appearance.monet) surfaceContainer else Color(0xFFF3F3F3))
    appearance.isPrototype -> copy(
        surfaceVariant = Color(0xFF2A1018),
        onSurfaceVariantSummary = onSurface.copy(alpha = .65f),
        onSurfaceVariantActions = onSurface.copy(alpha = .48f)
    )
    !appearance.monet && surface.luminance() <= .004f -> copy(
        surface = Color(0xFF141414), background = Color(0xFF141414), surfaceVariant = Color(0xFF1C1C1C),
        onSurfaceVariantSummary = onSurface.copy(alpha = .65f),
        onSurfaceVariantActions = onSurface.copy(alpha = .48f)
    )
    appearance.monet && appearance.pureBlack -> copy(
        background = Color.Black, surface = Color.Black, surfaceVariant = lerp(Color.Black, surfaceContainer, .75f)
    )
    else -> copy(surfaceVariant = lerp(surface, surfaceContainer, .5f))
}

// Snapshot the values before MiuixTheme copies them into its mutable composition locals.
internal fun Colors.asAppTheme(dark: Boolean, name: String): AppTheme {
    val roles = buildMap<String, Long> {
        fun role(key: String, value: Color) { put(key, value.toArgb().toLong() and 0xffffffffL) }
        role("primary", primary); role("on_primary", onPrimary)
        role("primary_container", primaryContainer); role("on_primary_container", onPrimaryContainer)
        // Miuix secondary is a neutral fill, so pair it with readable neutral ink.
        role("secondary", secondary); role("on_secondary", onSurface)
        role("secondary_container", secondaryContainer); role("on_secondary_container", onSurfaceSecondary)
        role("tertiary", onTertiaryContainer); role("on_tertiary", tertiaryContainer)
        role("tertiary_container", tertiaryContainer); role("on_tertiary_container", onTertiaryContainer)
        role("background", background); role("on_background", onBackground)
        role("surface", surface); role("on_surface", onSurface)
        role("surface_variant", surfaceVariant); role("on_surface_variant", onSurfaceVariantSummary)
        role("surface_container_lowest", background); role("surface_container_low", surface)
        role("surface_container", surfaceContainer); role("surface_container_high", surfaceContainerHigh)
        role("surface_container_highest", surfaceContainerHighest)
        role("inverse_surface", onSurface); role("inverse_on_surface", surface); role("inverse_primary", primary)
        role("outline", outline); role("outline_variant", dividerLine)
        role("error", error); role("on_error", onError)
        role("error_container", errorContainer); role("on_error_container", onErrorContainer)
        role("card", surfaceContainer); role("text_secondary", onSurfaceVariantSummary)
        role("user_bubble", surfaceContainerHigh); role("thinking_bg", surfaceContainer)
        role("code_bg", surfaceContainer); role("code_text", onSurface)
        role("border", dividerLine); role("fill", surfaceContainerHigh)
        role("danger", error); role("danger_container", errorContainer)
        // The old light theme used a dark code canvas. Use dark syntax ink on light cards.
        if (!dark) {
            role("syntax_keyword", Color(0xFF7623A3)); role("syntax_control", Color(0xFF7623A3))
            role("syntax_string", Color(0xFF166534)); role("syntax_function", Color(0xFF1553A0))
            role("syntax_number", Color(0xFF984509)); role("syntax_attribute", Color(0xFF984509))
            role("syntax_type", Color(0xFF805500)); role("syntax_annotation", Color(0xFF805500))
            role("syntax_tag", Color(0xFFA61B43)); role("syntax_comment", Color(0xFF64686D))
            role("syntax_punctuation", onSurface)
        }
    }
    return AppTheme(if (dark) "eta_dark" else "eta_light", name, dark, builtIn = true, colors = roles)
}

internal class EtaScheme(val colors: Colors, dark: Boolean, name: String) {
    val theme = colors.asAppTheme(dark, name)
    val material = SharedThemeState.schemeOf(theme)
}

internal val LocalBaseScheme = staticCompositionLocalOf<EtaScheme> { error("Missing GeminiTheme") }
internal val LocalChatScheme = staticCompositionLocalOf<EtaScheme> { error("Missing GeminiTheme") }

@Composable
internal fun EtaSurface(scheme: EtaScheme, content: @Composable () -> Unit) {
    val family = ThemeFonts.appFamily
    val typography = remember(family) { appTypography(family) }
    val styles = remember(family) { top.yukonga.miuix.kmp.theme.defaultTextStyles().withAppFont(family) }
    MiuixTheme(colors = scheme.colors, textStyles = styles) {
        CompositionLocalProvider(LocalContentColor provides scheme.colors.onBackground) {
            MaterialTheme(colorScheme = scheme.material, typography = typography, content = content)
        }
    }
}

internal val Palette.label: String
    get() = when (this) {
        Palette.TONAL_SPOT -> L.settings.eta.tonalSpot
        Palette.NEUTRAL -> L.settings.eta.neutral
        Palette.VIBRANT -> L.settings.eta.vibrant
        Palette.EXPRESSIVE -> L.settings.eta.expressive
        Palette.RAINBOW -> L.settings.eta.rainbow
        Palette.FRUIT_SALAD -> L.settings.eta.fruitSalad
        Palette.MONOCHROME -> L.settings.eta.monochrome
        Palette.FIDELITY -> L.settings.eta.fidelity
        Palette.CONTENT -> L.settings.eta.content
        Palette.CMF -> L.settings.eta.cmf
    }

internal val Accent.label: String
    get() = when (this) {
        Accent.SYSTEM -> L.settings.eta.system
        Accent.BLUE -> L.settings.eta.blue
        Accent.PURPLE -> L.settings.eta.purple
        Accent.PINK -> L.settings.eta.pink
        Accent.RED -> L.settings.eta.red
        Accent.ORANGE -> L.settings.eta.orange
        Accent.YELLOW -> L.settings.eta.yellow
        Accent.GREEN -> L.settings.eta.green
        Accent.TEAL -> L.settings.eta.teal
    }

internal fun EtaAppearance.summary(dark: Boolean): String {
    val mode = if (dark) L.settings.themeQuick.dark else L.settings.themeQuick.light
    if (isPrototype) return "Crimson Prototype · $mode"
    return if (monet) "Eta $mode · ${palette.label} · ${accent.label}" else "Eta $mode"
}
