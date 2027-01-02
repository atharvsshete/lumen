// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.patches.signal.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

private const val ROUTE = "Lorg/thoughtcrime/securesms/main/MainListRoute;"
internal const val STORIES_ROUTE = "$ROUTE->Stories:$ROUTE"

internal object NavigationDestinationsFingerprint : Fingerprint(
    definingClass = "Lorg/thoughtcrime/securesms/main/MainNavigationBarState;",
    name = "<clinit>",
    filters = listOf(
        fieldAccess(definingClass = ROUTE, name = "Stories", opcode = Opcode.SGET_OBJECT),
        fieldAccess(name = "ALL_DESTINATIONS", opcode = Opcode.SPUT_OBJECT),
    ),
)
