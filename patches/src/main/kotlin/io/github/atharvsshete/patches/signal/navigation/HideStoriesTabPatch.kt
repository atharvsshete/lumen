// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.patches.signal.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideStoriesTabPatch = patch(
    name = "Hide stories tab",
    description = "Hide Stories in the bottom navigation bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)

    execute {
        NavigationDestinationsFingerprint.let {
            val store = it.instructionMatches.last()
            val destinations = store.getInstruction<OneRegisterInstruction>().registerA

            it.method.addInstructions(
                store.index,
                """
                    new-instance t0, Ljava/util/ArrayList;
                    invoke-direct { t0, v$destinations }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                    sget-object v$destinations, $STORIES_ROUTE
                    invoke-virtual { t0, v$destinations }, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z
                    move-object v$destinations, t0
                """,
            )
        }
    }
}
