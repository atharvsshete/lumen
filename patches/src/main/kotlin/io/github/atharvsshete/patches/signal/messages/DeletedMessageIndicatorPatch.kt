// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.patches.signal.messages

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.patch.resourceXml
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL

private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val CONVERSATION_MESSAGE = "$SIGNAL/conversation/ConversationMessage;"
private const val V2_BINDING = "$SIGNAL/conversation/v2/items/V2ConversationItemTextOnlyBindingBridge;"

private const val IS_KEPT = "$ANTI_DELETE->isKept($MESSAGE_RECORD)Z"
private const val DECORATE = "Lio/github/atharvsshete/extension/signal/DeletedMessageIndicator;->decorate($TEXT_VIEW$MESSAGE_RECORD)V"

private const val V2_RECORD = """
    invoke-virtual { p0 }, $V2_HOLDER->getConversationMessage()$CONVERSATION_MESSAGE
    move-result-object t0
    invoke-virtual { t0 }, $CONVERSATION_MESSAGE->getMessageRecord()$MESSAGE_RECORD
    move-result-object t0
"""

private fun forceFooterIfKept(register: String) = """
    invoke-static { $register }, $IS_KEPT
    move-result t0
    if-eqz t0, :stock
    return t0
    :stock
"""

@Suppress("unused")
val deletedMessageIndicatorPatch = patch(
    name = "Deleted message indicator",
    description = "Show a deleted label beside the timestamp of messages kept after a remote delete.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    dependsOn(antiDeleteMessagesPatch)

    execute {
        resourceXml("res/values/strings.xml", copy = false).use { strings ->
            strings.root.appendChild("string") {
                setAttribute("name", "lumen_deleted_message_label")
                text = "Deleted"
            }
        }

        ForceFooterFingerprint.method.addInstructions(0, forceFooterIfKept("p1"))
        FooterSetMessageRecordFingerprint.let {
            it.method.addInstructions(
                it.instructionMatches.single().index + 1,
                """
                    iget-object t0, p0, $FOOTER->dateView:$TEXT_VIEW
                    invoke-static { t0, p1 }, $DECORATE
                """,
            )
        }

        V2IsForcedFooterFingerprint.method.addInstructions(0, V2_RECORD + forceFooterIfKept("t0"))
        V2BindFingerprint.let {
            val presentDate = methodCall(it.instructionMatches.single().getMethodCalled())
            it.method.findInstructionIndicesReversedOrThrow(presentDate).forEach { index ->
                it.method.addInstructions(
                    index + 1,
                    """
                        $V2_RECORD
                        iget-object t1, p0, $V2_HOLDER->binding:$V2_BINDING
                        invoke-virtual { t1 }, $V2_BINDING->getFooterDate()$TEXT_VIEW
                        move-result-object t1
                        invoke-static { t1, t0 }, $DECORATE
                    """,
                )
            }
        }
    }
}
