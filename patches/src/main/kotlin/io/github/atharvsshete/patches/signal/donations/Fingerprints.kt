// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.patches.signal.donations

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val REPOSITORY = "Lorg/thoughtcrime/securesms/megaphone/RemoteMegaphoneRepository;"
internal const val MEGAPHONE = "Lorg/thoughtcrime/securesms/database/model/RemoteMegaphoneRecord;"

internal object ShouldShowDonateMegaphoneFingerprint : Fingerprint(
    definingClass = REPOSITORY,
    name = "shouldShowDonateMegaphone",
    returnType = "Z",
    parameters = emptyList(),
)

internal object MegaphoneConditionFilterFingerprint : Fingerprint(
    definingClass = REPOSITORY,
    returnType = "Z",
    parameters = listOf(MEGAPHONE),
    filters = listOf(
        methodCall(definingClass = MEGAPHONE, name = "getConditionalId"),
        methodCall(definingClass = REPOSITORY, name = "checkCondition"),
    ),
)
