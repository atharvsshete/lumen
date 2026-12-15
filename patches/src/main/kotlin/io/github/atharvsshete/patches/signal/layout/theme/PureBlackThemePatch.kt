package io.github.atharvsshete.patches.signal.layout.theme

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.colorOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL
import java.util.logging.Logger

private const val DEFAULT_BACKGROUND_COLOR = "#000000"
private const val DEFAULT_ELEVATED_SURFACE_COLOR = "#080808"
private const val DEFAULT_CONTAINER_SURFACE_COLOR = "#0C0C0E"
private const val DEFAULT_CARD_SURFACE_COLOR = "#121214"

private const val SURFACE_3_HEX = "#101013"
private const val SURFACE_5_HEX = "#161619"
private const val DIALOG_SECONDARY_HEX = "#18181B"
private const val SURFACE_VARIANT_32_NO_ALPHA_HEX = "#1F1F23"

@Suppress("unused")
val pureBlackThemePatch = patch(
    name = "Pure Black dark mode",
    description = "Switches Signal Android's dark mode surfaces to Pure Black (#000000) across both XML resources and Jetpack Compose screens.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIGNAL)

    val backgroundColorOption = colorOption(
        key = "backgroundColor",
        default = DEFAULT_BACKGROUND_COLOR,
        values = mapOf(
            "Pure black" to DEFAULT_BACKGROUND_COLOR,
        ),
        title = "Background / surface color",
        description = "Primary dark mode background and surface color (default: #000000)."
    )

    val elevatedSurfaceColorOption = colorOption(
        key = "elevatedSurfaceColor",
        default = DEFAULT_ELEVATED_SURFACE_COLOR,
        values = mapOf(
            "Near black (#080808)" to DEFAULT_ELEVATED_SURFACE_COLOR,
            "Pure black (#000000)" to DEFAULT_BACKGROUND_COLOR,
        ),
        title = "Elevated surface color (Surface 1)",
        description = "Low-elevation container and bottom navigation surface color (default: #080808)."
    )

    val containerSurfaceColorOption = colorOption(
        key = "containerSurfaceColor",
        default = DEFAULT_CONTAINER_SURFACE_COLOR,
        values = mapOf(
            "Deep charcoal (#0C0C0E)" to DEFAULT_CONTAINER_SURFACE_COLOR,
            "Near black (#080808)" to DEFAULT_ELEVATED_SURFACE_COLOR,
        ),
        title = "Container surface color (Surface 2)",
        description = "Elevated container and toolbar surface color (default: #0C0C0E)."
    )

    val cardSurfaceColorOption = colorOption(
        key = "cardSurfaceColor",
        default = DEFAULT_CARD_SURFACE_COLOR,
        values = mapOf(
            "Dark obsidian (#121214)" to DEFAULT_CARD_SURFACE_COLOR,
            "Deep charcoal (#0C0C0E)" to DEFAULT_CONTAINER_SURFACE_COLOR,
        ),
        title = "Card / surface variant color",
        description = "Card, dialog, and surface variant container color (default: #121214)."
    )

    execute {
        val logger = Logger.getLogger("PureBlackThemePatch")

        val backgroundRgb = normalizeHexRgb(backgroundColorOption.value ?: DEFAULT_BACKGROUND_COLOR)
        val elevatedRgb = normalizeHexRgb(elevatedSurfaceColorOption.value ?: DEFAULT_ELEVATED_SURFACE_COLOR)
        val containerRgb = normalizeHexRgb(containerSurfaceColorOption.value ?: DEFAULT_CONTAINER_SURFACE_COLOR)
        val cardRgb = normalizeHexRgb(cardSurfaceColorOption.value ?: DEFAULT_CARD_SURFACE_COLOR)

        val surface3Rgb = normalizeHexRgb(SURFACE_3_HEX)
        val surface5Rgb = normalizeHexRgb(SURFACE_5_HEX)
        val dialogSecondaryRgb = normalizeHexRgb(DIALOG_SECONDARY_HEX)
        val surfaceVariant32Rgb = normalizeHexRgb(SURFACE_VARIANT_32_NO_ALPHA_HEX)

        // 1. Patch Signal's base Material 3 dark color tokens (defined in res/values/colors.xml).
        //    values-night/material3_colors.xml aliases signal_colorBackground, signal_colorSurface,
        //    and signal_colorSurface1..5 directly to these signal_dark_* tokens.
        val baseDarkColors = linkedMapOf(
            "signal_dark_colorBackground" to "#FF$backgroundRgb",
            "signal_dark_colorSurface" to "#FF$backgroundRgb",
            "signal_dark_colorSurface1" to "#FF$elevatedRgb",
            "signal_dark_colorSurface2" to "#FF$containerRgb",
            "signal_dark_colorSurface3" to "#FF$surface3Rgb",
            "signal_dark_colorSurface4" to "#FF$cardRgb",
            "signal_dark_colorSurface5" to "#FF$surface5Rgb",
            "signal_dark_colorSurfaceVariant" to "#FF$cardRgb",
            "signal_dark_colorNeutral" to "#FF$backgroundRgb",
            "signal_dark_colorBackground_92" to "#EB$backgroundRgb",
            "signal_dark_colorSurface_87" to "#DE$backgroundRgb",
            "signal_dark_colorSurface5_80" to "#CC$surface5Rgb",
            "signal_dark_colorSurfaceVariant_92" to "#EB$cardRgb",
        )

        resourceXml("res/values/colors.xml", copy = false).use { colors ->
            baseDarkColors.forEach { (name, value) ->
                colors.root.appendChild("color") {
                    setAttribute("name", name)
                    text = value
                }
            }
        }

        // 2. Patch night-qualified hardcoded alpha/surface overrides (res/values-night/colors.xml).
        val nightColors = linkedMapOf(
            "signal_colorSurface_60" to "#99$backgroundRgb",
            "signal_colorBackground_0" to "#00$backgroundRgb",
            "signal_colorSurfaceVariant_38" to "#61$cardRgb",
            "signal_colorSurfaceVariant_64" to "#A3$cardRgb",
            "signal_colorSurfaceVariant_16_no_alpha" to "#FF$surface5Rgb",
            "signal_colorSurfaceVariant_32_no_alpha" to "#FF$surfaceVariant32Rgb",
            "signal_background_tertiary" to "#FF$containerRgb",
            "signal_background_dialog" to "#FF$cardRgb",
            "signal_background_dialog_secondary" to "#FF$dialogSecondaryRgb",
            "megaphone_background_color" to "#FF$cardRgb",
            "top_toast_background_color" to "#FF$cardRgb",
            "shared_contact_details_titlebar" to "#FF$backgroundRgb",
            "shared_contact_item_button_color" to "#FF$cardRgb",
            "reactions_screen_dark_shade_color" to "#D9$backgroundRgb",
        )

        resourceXml("res/values-night/colors.xml", copy = false).use { colors ->
            nightColors.forEach { (name, value) ->
                colors.root.appendChild("color") {
                    setAttribute("name", name)
                    text = value
                }
            }
        }

        // 3. Patch Signal's Jetpack Compose dark theme tokens in SignalThemeKt.<clinit>().
        val argbReplacements = mapOf(
            SIGNAL_DARK_SURFACE_ARGB to parseOpaqueArgb(backgroundRgb),
            SIGNAL_DARK_SURFACE_1_ARGB to parseOpaqueArgb(elevatedRgb),
            SIGNAL_DARK_SURFACE_2_ARGB to parseOpaqueArgb(containerRgb),
            SIGNAL_DARK_SURFACE_3_ARGB to parseOpaqueArgb(surface3Rgb),
            SIGNAL_DARK_SURFACE_4_ARGB to parseOpaqueArgb(cardRgb),
            SIGNAL_DARK_SURFACE_5_ARGB to parseOpaqueArgb(surface5Rgb),
            SIGNAL_DARK_SURFACE_VARIANT_ARGB to parseOpaqueArgb(cardRgb),
        )

        val inlinedMatch = SignalComposeThemeInlinedFingerprint.matchOrNull()
        val uninlinedMatch = if (inlinedMatch == null) {
            SignalComposeThemeUninlinedFingerprint.matchOrNull()
        } else {
            null
        }

        when {
            inlinedMatch != null -> {
                val packedReplacements = argbReplacements.entries.associate { (from, to) ->
                    from.toComposePackedColor() to to.toComposePackedColor()
                }
                val replaced = inlinedMatch.method.replaceWideLiterals(packedReplacements)
                logger.info("Patched $replaced inlined Compose dark theme color tokens in ${inlinedMatch.classDef.type}.")
            }

            uninlinedMatch != null -> {
                val replaced = uninlinedMatch.method.replaceWideLiterals(argbReplacements)
                logger.info("Patched $replaced Compose dark theme color tokens in ${uninlinedMatch.classDef.type}.")
            }

            else -> {
                logger.warning(
                    "Could not match SignalThemeKt.<clinit>(); XML dark theme colors were patched, " +
                        "but Compose dark color tokens were left unchanged."
                )
            }
        }
    }
}

private fun MutableMethod.replaceWideLiterals(replacements: Map<Long, Long>): Int {
    val instructions = implementation?.instructions ?: return 0
    var replacedCount = 0

    instructions.forEachIndexed { index, instruction ->
        if (instruction is WideLiteralInstruction && instruction is OneRegisterInstruction) {
            val replacement = replacements[instruction.wideLiteral]
            if (replacement != null) {
                replaceInstruction(
                    index,
                    BuilderInstruction51l(Opcode.CONST_WIDE, instruction.registerA, replacement)
                )
                replacedCount++
            }
        }
    }

    return replacedCount
}

private fun normalizeHexRgb(raw: String): String {
    val cleaned = raw.trim().removePrefix("#").uppercase()
    val rgb = when (cleaned.length) {
        6 -> cleaned
        8 -> cleaned.substring(2)
        else -> throw PatchException("Invalid hex color '$raw'. Expected #RRGGBB or #AARRGGBB.")
    }
    if (!rgb.all { it in '0'..'9' || it in 'A'..'F' }) {
        throw PatchException("Invalid hex color '$raw'. Expected hexadecimal digits.")
    }
    return rgb
}

private fun parseOpaqueArgb(rgb: String): Long =
    0xFF000000L or rgb.toLong(16)
