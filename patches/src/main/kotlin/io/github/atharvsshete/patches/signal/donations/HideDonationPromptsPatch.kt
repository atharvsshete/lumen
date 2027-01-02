// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.patches.signal.donations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL

private const val ACTION = "Lorg/thoughtcrime/securesms/database/model/RemoteMegaphoneRecord\$ActionId;"

@Suppress("unused")
val hideDonationPromptsPatch = patch(
    name = "Hide donation prompts",
    description = "Hide donation and gift campaigns in the chat list.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)

    execute {
        ShouldShowDonateMegaphoneFingerprint.method.returnEarly(false)

        MegaphoneConditionFilterFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, $MEGAPHONE->getPrimaryActionId()$ACTION
                move-result-object t0
                if-eqz t0, :secondary
                invoke-virtual { t0 }, $ACTION->isDonateAction()Z
                move-result t0
                if-nez t0, :hide
                :secondary
                invoke-virtual { p0 }, $MEGAPHONE->getSecondaryActionId()$ACTION
                move-result-object t0
                if-eqz t0, :stock
                invoke-virtual { t0 }, $ACTION->isDonateAction()Z
                move-result t0
                if-eqz t0, :stock
                :hide
                const/4 t0, 0x0
                return t0
                :stock
            """,
        )
    }
}
