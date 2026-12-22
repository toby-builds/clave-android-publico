package com.bitwarden.ui.platform.theme.color

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/**
 * The default [BitwardenColorScheme] for dark mode.
 */
val darkBitwardenColorScheme: BitwardenColorScheme = BitwardenColorScheme(
    isDarkTheme = true,
    isDynamicTheme = false,
    text = BitwardenColorScheme.TextColors(
        primary = Color(color = 0xFFFFFFFF),
        secondary = Color(color = 0xFF9A9AB3),
        interaction = Color(color = 0xFFA779FF),
        reversed = Color(color = 0xFF191927),
        codePink = Color(color = 0xFFFF8FD0),
        codeBlue = Color(color = 0xFFA779FF),
    ),
    background = BitwardenColorScheme.BackgroundColors(
        primary = Color(color = 0xFF191927),
        secondary = Color(color = 0xFF1F1F31),
        tertiary = Color(color = 0xFF2A2A42),
        alert = Color(color = 0xFF2A2A42),
        scrim = Color(color = 0x99000000),
        pressed = Color(color = 0xFF2C2C42),
    ),
    stroke = BitwardenColorScheme.StrokeColors(
        divider = Color(color = 0xFF2C2C42),
        border = Color(color = 0xFF6D4AFF),
        segmentedNav = Color(color = 0xFF2C2C42),
    ),
    icon = BitwardenColorScheme.IconColors(
        primary = Color(color = 0xFF9A9AB3),
        secondary = Color(color = 0xFFA779FF),
        reversed = Color(color = 0xFF1F1F31),
        badgeBackground = Color(color = 0xFF6D4AFF),
        badgeForeground = Color(color = 0xFFFFFFFF),
    ),
    filledButton = BitwardenColorScheme.FilledButtonColors(
        background = Color(color = 0xFF6D4AFF),
        backgroundDisabled = Color(color = 0xFF2C2C42),
        backgroundReversed = Color(color = 0xFFFFFFFF),
        foreground = Color(color = 0xFFFFFFFF),
        foregroundDisabled = Color(color = 0xFF6B6B85),
        foregroundReversed = Color(color = 0xFF6D4AFF),
    ),
    outlineButton = BitwardenColorScheme.OutlineButtonColors(
        border = Color(color = 0xFF6D4AFF),
        borderDisabled = Color(color = 0xFF2C2C42),
        borderReversed = Color(color = 0xFFFFFFFF),
        foreground = Color(color = 0xFFA779FF),
        foregroundDisabled = Color(color = 0xFF6B6B85),
        foregroundReversed = Color(color = 0xFF191927),
    ),
    toggleButton = BitwardenColorScheme.ToggleButtonColors(
        backgroundOn = Color(color = 0xFF6D4AFF),
        backgroundOff = Color(color = 0xFF2C2C42),
        switch = Color(color = 0xFFFFFFFF),
    ),
    sliderButton = BitwardenColorScheme.SliderButtonColors(
        knobBackground = Color(color = 0xFF6D4AFF),
        knobLabel = Color(color = 0xFFFFFFFF),
        filled = Color(color = 0xFF6D4AFF),
        unfilled = Color(color = 0xFF2C2C42),
    ),
    status = BitwardenColorScheme.StatusColors(
        strong = Color(color = 0xFF3ED598),
        good = Color(color = 0xFFA779FF),
        weak1 = Color(color = 0xFFF08FA4),
        weak2 = Color(color = 0xFFFFBF00),
        error = Color(color = 0xFFF08FA4),
    ),
    statusBadge = BitwardenColorScheme.StatusBadgeColors(
        success = BitwardenColorScheme.StatusBadgeVariantColors(
            border = Color(color = 0xFF1F3538),
            background = Color(color = 0xFF1F3538),
            text = Color(color = 0xFF3ED598),
        ),
        error = BitwardenColorScheme.StatusBadgeVariantColors(
            border = Color(color = 0xFF460809),
            background = Color(color = 0xFF460809),
            text = Color(color = 0xFFF08FA4),
        ),
        warning = BitwardenColorScheme.StatusBadgeVariantColors(
            border = Color(color = 0xFF441600),
            background = Color(color = 0xFF441600),
            text = Color(color = 0xFFFFBF00),
        ),
        primary = BitwardenColorScheme.StatusBadgeVariantColors(
            border = Color(color = 0xFF2C2C42),
            background = Color(color = 0xFF2A2A42),
            text = Color(color = 0xFFFFFFFF),
        ),
    ),
    illustration = BitwardenColorScheme.IllustrationColors(
        stroke = Color(color = 0xFF1F1F31),
        fillPrimary = Color(color = 0xFF6D4AFF),
        fillSecondary = Color(color = 0xFFA779FF),
        fillTertiary = Color(color = 0xFF2A2A42),
        fillAccent = Color(color = 0xFF3ED598),
        logo = Color(color = 0xFFFFFFFF),
    ),
)

/**
 * The default [BitwardenColorScheme] for light mode.
 */
val lightBitwardenColorScheme: BitwardenColorScheme = BitwardenColorScheme(
    isDarkTheme = false,
    isDynamicTheme = false,
    text = BitwardenColorScheme.TextColors(
        primary = Color(color = 0xFF1B1B2A),
        secondary = Color(color = 0xFF57576B),
        interaction = Color(color = 0xFF5B34E8),
        reversed = Color(color = 0xFFFFFFFF),
        codePink = Color(color = 0xFFC01176),
        codeBlue = Color(color = 0xFF5B34E8),
    ),
    background = BitwardenColorScheme.BackgroundColors(
        primary = Color(color = 0xFFF7F7FB),
        secondary = Color(color = 0xFFFFFFFF),
        tertiary = Color(color = 0xFFECEBF5),
        alert = Color(color = 0xFFECEBF5),
        scrim = Color(color = 0x66000000),
        pressed = Color(color = 0xFFE4E4EE),
    ),
    stroke = BitwardenColorScheme.StrokeColors(
        divider = Color(color = 0xFFE4E4EE),
        border = Color(color = 0xFF6D4AFF),
        segmentedNav = Color(color = 0xFFECEBF5),
    ),
    icon = BitwardenColorScheme.IconColors(
        primary = Color(color = 0xFF57576B),
        secondary = Color(color = 0xFF6D4AFF),
        reversed = Color(color = 0xFFFFFFFF),
        badgeBackground = Color(color = 0xFF6D4AFF),
        badgeForeground = Color(color = 0xFFFFFFFF),
    ),
    filledButton = BitwardenColorScheme.FilledButtonColors(
        background = Color(color = 0xFF6D4AFF),
        backgroundDisabled = Color(color = 0xFFE4E4EE),
        backgroundReversed = Color(color = 0xFFFFFFFF),
        foreground = Color(color = 0xFFFFFFFF),
        foregroundDisabled = Color(color = 0xFFA0A0B8),
        foregroundReversed = Color(color = 0xFF6D4AFF),
    ),
    outlineButton = BitwardenColorScheme.OutlineButtonColors(
        border = Color(color = 0xFF6D4AFF),
        borderDisabled = Color(color = 0xFFE4E4EE),
        borderReversed = Color(color = 0xFFFFFFFF),
        foreground = Color(color = 0xFF5B34E8),
        foregroundDisabled = Color(color = 0xFFA0A0B8),
        foregroundReversed = Color(color = 0xFFFFFFFF),
    ),
    toggleButton = BitwardenColorScheme.ToggleButtonColors(
        backgroundOn = Color(color = 0xFF6D4AFF),
        backgroundOff = Color(color = 0xFFD6D6E4),
        switch = Color(color = 0xFFFFFFFF),
    ),
    sliderButton = BitwardenColorScheme.SliderButtonColors(
        knobBackground = Color(color = 0xFF6D4AFF),
        knobLabel = Color(color = 0xFFFFFFFF),
        filled = Color(color = 0xFF6D4AFF),
        unfilled = Color(color = 0xFFE4E4EE),
    ),
    status = BitwardenColorScheme.StatusColors(
        strong = Color(color = 0xFF0A6440),
        good = Color(color = 0xFF5B34E8),
        weak1 = Color(color = 0xFFC0304B),
        weak2 = Color(color = 0xFFAC5800),
        error = Color(color = 0xFFC0304B),
    ),
    statusBadge = BitwardenColorScheme.StatusBadgeColors(
        success = BitwardenColorScheme.StatusBadgeVariantColors(
            border = Color(color = 0xFFDFF0E8),
            background = Color(color = 0xFFDFF0E8),
            text = Color(color = 0xFF0A6440),
        ),
        error = BitwardenColorScheme.StatusBadgeVariantColors(
            border = Color(color = 0xFFFFECEF),
            background = Color(color = 0xFFFFECEF),
            text = Color(color = 0xFFC0304B),
        ),
        warning = BitwardenColorScheme.StatusBadgeVariantColors(
            border = Color(color = 0xFFFFF8E4),
            background = Color(color = 0xFFFFF8E4),
            text = Color(color = 0xFFAC5800),
        ),
        primary = BitwardenColorScheme.StatusBadgeVariantColors(
            border = Color(color = 0xFFE4E4EE),
            background = Color(color = 0xFFECEBF5),
            text = Color(color = 0xFF1B1B2A),
        ),
    ),
    illustration = BitwardenColorScheme.IllustrationColors(
        stroke = Color(color = 0xFF5B34E8),
        fillPrimary = Color(color = 0xFFECEBF5),
        fillSecondary = Color(color = 0xFFA779FF),
        fillTertiary = Color(color = 0xFFFFFFFF),
        fillAccent = Color(color = 0xFF3ED598),
        logo = Color(color = 0xFF6D4AFF),
    ),
)

/**
 * Creates a [BitwardenColorScheme] based on dynamic Material You colors.
 */
@Suppress("LongMethod")
internal fun dynamicBitwardenColorScheme(
    materialColorScheme: ColorScheme,
    isDarkTheme: Boolean,
): BitwardenColorScheme {
    val defaultTheme = if (isDarkTheme) darkBitwardenColorScheme else lightBitwardenColorScheme
    return BitwardenColorScheme(
        isDarkTheme = isDarkTheme,
        isDynamicTheme = true,
        text = BitwardenColorScheme.TextColors(
            primary = materialColorScheme.onBackground,
            secondary = materialColorScheme.onSurface,
            interaction = materialColorScheme.primary,
            reversed = materialColorScheme.onTertiary,
            codePink = defaultTheme.text.codePink,
            codeBlue = defaultTheme.text.codeBlue,
        ),
        background = BitwardenColorScheme.BackgroundColors(
            primary = materialColorScheme.background,
            secondary = materialColorScheme.surfaceContainer,
            tertiary = materialColorScheme.surfaceContainerHighest,
            alert = materialColorScheme.inverseSurface,
            scrim = materialColorScheme.scrim.copy(alpha = 0.4f),
            pressed = materialColorScheme.onSurfaceVariant,
        ),
        stroke = BitwardenColorScheme.StrokeColors(
            divider = materialColorScheme.outlineVariant,
            border = materialColorScheme.primary,
            segmentedNav = materialColorScheme.outline,
        ),
        icon = BitwardenColorScheme.IconColors(
            primary = materialColorScheme.onBackground,
            secondary = materialColorScheme.primary,
            reversed = materialColorScheme.inversePrimary,
            badgeBackground = materialColorScheme.error,
            badgeForeground = materialColorScheme.onError,
        ),
        filledButton = BitwardenColorScheme.FilledButtonColors(
            background = materialColorScheme.primary,
            backgroundDisabled = materialColorScheme.onSurface.copy(alpha = 0.12f),
            backgroundReversed = materialColorScheme.surfaceContainerHighest,
            foreground = materialColorScheme.onPrimary,
            foregroundDisabled = materialColorScheme.onSurface.copy(alpha = 0.38f),
            foregroundReversed = materialColorScheme.onSurface,
        ),
        outlineButton = BitwardenColorScheme.OutlineButtonColors(
            border = materialColorScheme.outlineVariant,
            borderDisabled = materialColorScheme.outlineVariant,
            borderReversed = materialColorScheme.outlineVariant,
            foreground = materialColorScheme.primary,
            foregroundDisabled = materialColorScheme.onSurface,
            foregroundReversed = materialColorScheme.inversePrimary,
        ),
        toggleButton = BitwardenColorScheme.ToggleButtonColors(
            backgroundOn = materialColorScheme.primary,
            backgroundOff = materialColorScheme.onSurfaceVariant,
            switch = materialColorScheme.onPrimary,
        ),
        sliderButton = BitwardenColorScheme.SliderButtonColors(
            knobBackground = materialColorScheme.primary,
            knobLabel = materialColorScheme.onPrimary,
            filled = materialColorScheme.primary,
            unfilled = materialColorScheme.secondaryContainer,
        ),
        status = BitwardenColorScheme.StatusColors(
            strong = defaultTheme.status.strong,
            good = defaultTheme.status.good,
            weak1 = defaultTheme.status.weak1,
            weak2 = defaultTheme.status.weak2,
            error = defaultTheme.status.error,
        ),
        statusBadge = BitwardenColorScheme.StatusBadgeColors(
            success = defaultTheme.statusBadge.success,
            error = defaultTheme.statusBadge.error,
            warning = defaultTheme.statusBadge.warning,
            primary = defaultTheme.statusBadge.primary,
        ),
        illustration = BitwardenColorScheme.IllustrationColors(
            stroke = materialColorScheme.onSurface,
            fillPrimary = if (isDarkTheme) {
                materialColorScheme.outlineVariant
            } else {
                materialColorScheme.surfaceContainerHighest
            },
            fillSecondary = if (isDarkTheme) {
                materialColorScheme.surfaceContainerHighest
            } else {
                materialColorScheme.outlineVariant
            },
            fillTertiary = materialColorScheme.surface,
            fillAccent = materialColorScheme.tertiaryContainer,
            logo = materialColorScheme.primary,
        ),
    )
}

/**
 * Derives a Material [ColorScheme] from the [BitwardenColorScheme] using the [defaultColorScheme]
 * as a baseline.
 */
internal fun BitwardenColorScheme.toMaterialColorScheme(
    defaultColorScheme: ColorScheme,
): ColorScheme = defaultColorScheme.copy(
    primary = this.stroke.border,
    onSurfaceVariant = this.text.secondary,
)

/**
 * The raw colors that support the [BitwardenColorScheme].
 */
private data object PrimitiveColors {
    val gray100: Color = Color(color = 0xFFFFFFFF)
    val gray200: Color = Color(color = 0xFFF3F6F9)
    val gray300: Color = Color(color = 0xFFE6E9EF)
    val gray400: Color = Color(color = 0xFFD3D9E3)
    val gray500: Color = Color(color = 0xFF96A3BB)
    val gray600: Color = Color(color = 0xFF7F8FAD)
    val gray700: Color = Color(color = 0xFF5A6D91)
    val gray800: Color = Color(color = 0xFF79808E)
    val gray900: Color = Color(color = 0xFF657185)
    val gray1000: Color = Color(color = 0xFF303946)
    val gray1100: Color = Color(color = 0xFF202733)
    val gray1200: Color = Color(color = 0xFF121A27)
    val gray1300: Color = Color(color = 0xFF1B2029)
    val gray1400: Color = Color(color = 0xFF000000)

    val blue050: Color = Color(color = 0xFFEEF6FF)
    val blue100: Color = Color(color = 0xFFDBE5F6)
    val blue150: Color = Color(color = 0xFFBEDBFF)
    val blue200: Color = Color(color = 0xFFAAC3EF)
    val blue300: Color = Color(color = 0xFF79A1E9)
    val blue400: Color = Color(color = 0xFF65ABFF)
    val blue500: Color = Color(color = 0xFF175DDC)
    val blue600: Color = Color(color = 0xFF1A41AC)
    val blue700: Color = Color(color = 0xFF020F66)

    val teal400: Color = Color(color = 0xFF2CDDE9)

    val green050: Color = Color(color = 0xFFF0FDF4)
    val green100: Color = Color(color = 0xFFBFECC3)
    val green150: Color = Color(color = 0xFFB9F8CF)
    val green200: Color = Color(color = 0xFF6BF178)
    val green300: Color = Color(color = 0xFF0C8018)
    val green400: Color = Color(color = 0xFF08540F)
    val green800: Color = Color(color = 0xFF016630)
    val green950: Color = Color(color = 0xFF032E15)

    val red050: Color = Color(color = 0xFFFEF2F2)
    val red100: Color = Color(color = 0xFFFFECEF)
    val red150: Color = Color(color = 0xFFFFC9C9)
    val red200: Color = Color(color = 0xFFFF4E63)
    val red300: Color = Color(color = 0xFFCB263A)
    val red400: Color = Color(color = 0xFF951B2A)
    val red800: Color = Color(color = 0xFF9F0712)
    val red950: Color = Color(color = 0xFF460809)

    val yellow100: Color = Color(color = 0xFFFFF8E4)
    val yellow200: Color = Color(color = 0xFFFFBF00)
    val yellow300: Color = Color(color = 0xFFAC5800)

    val orange050: Color = Color(color = 0xFFFFF8F1)
    val orange200: Color = Color(color = 0xFFFCD9BD)
    val orange700: Color = Color(color = 0xFFB23300)
    val orange800: Color = Color(color = 0xFF8A2203)
    val orange950: Color = Color(color = 0xFF441600)

    val pink100: Color = Color(color = 0xFFC01176)
    val pink200: Color = Color(color = 0xFFFF8FD0)
}
