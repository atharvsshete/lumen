// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.patches.signal.messages

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL
import com.android.tools.smali.dexlib2.iface.value.LongEncodedValue

@Suppress("unused")
val antiDeleteMessagesPatch = patch(
    name = "Anti-delete messages",
    description = "Keep received chat messages and attachments when someone deletes them for everyone.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    extendWith("extensions/signal.mpe")

    execute {
        val totalMask = longConstant("$SIGNAL/database/MessageTypes;", "TOTAL_MASK")
        if (totalMask and longConstant(ANTI_DELETE, "REMOTE_DELETE_MARKER") != 0L) {
            throw PatchException("Signal message types already use the remote delete marker bit")
        }

        MarkAsRemoteDeleteFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1, p2 }, $ANTI_DELETE->keep($MESSAGE_TABLE$MESSAGE_RECORD$RECIPIENT_ID)Z
                move-result t0
                if-eqz t0, :stock
                return-void
                :stock
            """,
        )
    }
}

private fun longConstant(type: String, name: String) =
    (classDefBy(type).fields.single { it.name == name }.initialValue as LongEncodedValue).value
