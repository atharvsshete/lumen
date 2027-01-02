// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.patches.signal.messages

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val SIGNAL = "Lorg/thoughtcrime/securesms"
internal const val MESSAGE_RECORD = "$SIGNAL/database/model/MessageRecord;"
internal const val MESSAGE_TABLE = "$SIGNAL/database/MessageTable;"
internal const val RECIPIENT_ID = "Lorg/signal/core/models/recipients/RecipientId;"
internal const val FOOTER = "$SIGNAL/components/ConversationItemFooter;"
internal const val V2_HOLDER = "$SIGNAL/conversation/v2/items/V2ConversationItemTextOnlyViewHolder;"

internal const val ANTI_DELETE = "Lio/github/atharvsshete/extension/signal/AntiDeleteMessages;"

internal object MarkAsRemoteDeleteFingerprint : Fingerprint(
    definingClass = MESSAGE_TABLE,
    name = "markAsRemoteDelete",
    returnType = "V",
    parameters = listOf(MESSAGE_RECORD, RECIPIENT_ID),
)

internal object ForceFooterFingerprint : Fingerprint(
    definingClass = "$SIGNAL/conversation/ConversationItem;",
    name = "forceFooter",
    returnType = "Z",
    parameters = listOf(MESSAGE_RECORD),
)

internal object FooterSetMessageRecordFingerprint : Fingerprint(
    definingClass = FOOTER,
    name = "setMessageRecord",
    returnType = "V",
    filters = listOf(methodCall(definingClass = FOOTER, name = "presentDate")),
)

internal object V2IsForcedFooterFingerprint : Fingerprint(
    definingClass = V2_HOLDER,
    name = "isForcedFooter",
    returnType = "Z",
    parameters = emptyList(),
)

internal object V2BindFingerprint : Fingerprint(
    definingClass = V2_HOLDER,
    name = "bind",
    returnType = "V",
    filters = listOf(methodCall(definingClass = V2_HOLDER, name = "presentDate")),
)
