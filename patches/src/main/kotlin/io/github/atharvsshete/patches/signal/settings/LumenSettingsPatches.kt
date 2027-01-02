package io.github.atharvsshete.patches.signal.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.atharvsshete.patches.signal.conversation.addSmaliMethod
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL

private const val SIGNAL = "Lorg/thoughtcrime/securesms"
private const val EXTENSION = "Lio/github/atharvsshete/extension/signal"
private const val SETTINGS = "$EXTENSION/LumenSettings;"
private const val CALL_CONFIRM = "$EXTENSION/CallConfirm;"
private const val SETTINGS_ROW = "$EXTENSION/LumenSettingsRow;"
private const val LAZY_LIST = "Landroidx/compose/foundation/lazy/LazyListIntervalContent;"
private const val COMPOSABLE_LAMBDA = "Landroidx/compose/runtime/internal/ComposableLambdaImpl;"
private const val SETTINGS_LIST_BUILDER = "Lorg/signal/network/api/AccountApiV2\$\$ExternalSyntheticLambda7;"
private const val CONVERSATION = "$SIGNAL/conversation/v2/ConversationFragment;"
private const val MENU_CALLBACK = "$SIGNAL/conversation/v2/ConversationFragment\$ConversationOptionsMenuCallback;"
private const val COMPOSE_TEXT = "$SIGNAL/components/ComposeText;"
private const val NAVIGATION_MODEL = "$SIGNAL/main/MainNavigationViewModel;"
private const val COMMUNICATION_ACTIONS = "$SIGNAL/util/CommunicationActions;"
private const val CALL_CONTEXT = "$SIGNAL/util/CommunicationActions\$CallContext;"
private const val ALREADY_IN_CALL = "$SIGNAL/util/CommunicationActions\$OnUserAlreadyInAnotherCall;"
private const val RECIPIENT = "$SIGNAL/recipients/Recipient;"

private object SettingsListFingerprint : Fingerprint(
    definingClass = SETTINGS_LIST_BUILDER,
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(fieldAccess(definingClass = "Lorg/signal/appsettings/home/AppSettingsState;", name = "showAppUpdates")),
)

private val lumenSettingsPatch = patch(
    description = "Adds Lumen's on-device feature settings to the Signal settings screen.",
) {
    extendWith("extensions/signal.mpe")

    execute {
        val application = mutableClassDefBy("$SIGNAL/ApplicationContext;")
        application.methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $SETTINGS->initialize(Landroid/content/Context;)V",
        )

        val list = SettingsListFingerprint.method
        val afterDataAndStorage = SettingsListFingerprint.instructionMatches.single().index
        val preceding = list.implementation!!.instructions[afterDataAndStorage - 1]
        val itemCall = (preceding as? ReferenceInstruction)?.reference as? MethodReference
        val listRegister = (preceding as? FiveRegisterInstruction)?.registerC
        if (itemCall?.name != "item\$default" || itemCall.parameterTypes.firstOrNull() != LAZY_LIST || listRegister == null) {
            throw PatchException("Could not identify the settings list after Data and storage.")
        }
        val addRow = mutableClassDefBy(SETTINGS_LIST_BUILDER).addSmaliMethod(
            name = "lumenAddSettingsRow",
            parameters = listOf(LAZY_LIST),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            registerCount = 5,
            instructions = """
                new-instance v0, $SETTINGS_ROW
                invoke-direct {v0}, $SETTINGS_ROW-><init>()V
                new-instance v1, $COMPOSABLE_LAMBDA
                const v2, 0x4c756d65
                const/4 v3, 0x0
                invoke-direct {v1, v2, v3, v0}, $COMPOSABLE_LAMBDA-><init>(IZLjava/lang/Object;)V
                const-string v0, "lumen_settings"
                invoke-virtual {p0, v0, v1}, $LAZY_LIST->item(Ljava/lang/Object;Lkotlin/jvm/functions/Function3;)V
                return-void
            """,
        )
        list.addInstructions(afterDataAndStorage, "invoke-static/range {v$listRegister .. v$listRegister}, $addRow")
    }
}

@Suppress("unused")
val cleanLinksPatch = patch(
    name = "Clean links before sending",
    description = "Adds a Clean links action to chat menus. Preview changes and remove known tracking parameters from a draft.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    dependsOn(lumenSettingsPatch)

    execute {
        mutableClassDefBy(SETTINGS).methods.single { it.name == "hasCleanLinks" }.returnEarly(true)
        val callback = mutableClassDefBy(MENU_CALLBACK)
        val created = callback.methods.single { it.name == "onOptionsMenuCreated" && it.parameterTypes == listOf("Landroid/view/Menu;") }
        created.addInstructions(
            0,
            """
                iget-object t0, p0, $MENU_CALLBACK->this${'$'}0:$CONVERSATION
                invoke-static {t0}, $CONVERSATION->access${'$'}getComposeText($CONVERSATION)$COMPOSE_TEXT
                move-result-object t0
                invoke-static {p1, t0}, $EXTENSION/CleanLinks;->addMenuItem(Landroid/view/Menu;Landroid/widget/EditText;)V
            """,
        )
        val provider = mutableClassDefBy("$SIGNAL/conversation/ConversationOptionsMenu\$Provider;")
        provider.methods.single { it.name == "onPrepareMenu" && it.parameterTypes == listOf("Landroid/view/Menu;") }
            .addInstructions(
                0,
                "invoke-static/range {p1 .. p1}, $EXTENSION/CleanLinks;->updateMenuVisibility(Landroid/view/Menu;)V",
            )
    }
}

@Suppress("unused")
val disableSwipeReplyPatch = patch(
    name = "Disable swipe-to-reply",
    description = "Turn off the swipe-to-reply gesture from Lumen settings. Reply stays available in the message menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    dependsOn(lumenSettingsPatch)

    execute {
        mutableClassDefBy(SETTINGS).methods.single { it.name == "hasSwipeToggle" }.returnEarly(true)
        val swipe = mutableClassDefBy("$SIGNAL/conversation/ConversationItemSwipeCallback;")
        swipe.methods.single { it.name == "cannotSwipeViewHolder" }.addInstructions(
            0,
            """
                invoke-static {}, $SETTINGS->disableSwipeReply()Z
                move-result t0
                if-eqz t0, :stock
                return t0
                :stock
            """,
        )
        val conversation = mutableClassDefBy(CONVERSATION)
        conversation.methods.singleOrNull { it.name == "maybeShowSwipeToReplyTooltip" }?.addInstructions(
            0,
            """
                invoke-static {}, $SETTINGS->disableSwipeReply()Z
                move-result t0
                if-eqz t0, :stock
                return-void
                :stock
            """,
        )
    }
}

@Suppress("unused")
val hideNotificationRemindersPatch = patch(
    name = "Hide notification reminders",
    description = "Hide Signal's recurring Turn on notifications banner from Lumen settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    dependsOn(lumenSettingsPatch)

    execute {
        mutableClassDefBy(SETTINGS).methods.single { it.name == "hasReminderToggle" }.returnEarly(true)
        val megaphones = mutableClassDefBy("$SIGNAL/megaphone/Megaphones;")
        megaphones.methods.single { it.name == "shouldShowNotificationsMegaphone" }.addInstructions(
            0,
            """
                invoke-static {}, $SETTINGS->hideNotificationReminders()Z
                move-result t0
                if-eqz t0, :stock
                const/4 t0, 0x0
                return t0
                :stock
            """,
        )
        val navigation = mutableClassDefBy(NAVIGATION_MODEL)
        navigation.methods.single { it.name == "refreshNavigationBarState" }.addInstructions(
            0,
            """
                invoke-static {}, $SETTINGS->consumeNotificationReminderChange()Z
                move-result t0
                if-eqz t0, :stock
                invoke-direct/range {p0 .. p0}, $NAVIGATION_MODEL->requestNextMegaphone()V
                :stock
            """,
        )
    }
}

@Suppress("unused")
val hideCallsTabPatch = patch(
    name = "Hide Calls tab",
    description = "Hide the Calls tab in the bottom navigation from Lumen settings. Calls are still available from chats.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    dependsOn(lumenSettingsPatch)

    execute {
        mutableClassDefBy(SETTINGS).methods.single { it.name == "hasCallsToggle" }.returnEarly(true)
        val companion = mutableClassDefBy("$SIGNAL/main/MainNavigationBarState\$Companion;")
        val destinations = companion.methods.single { it.name == "getALL_DESTINATIONS" }
        val instructions = destinations.implementation!!.instructions
        val returnIndex = instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        val register = (instructions[returnIndex] as OneRegisterInstruction).registerA
        destinations.addInstructions(
            returnIndex,
            """
                invoke-static/range {v$register .. v$register}, $SETTINGS->filterNavigationTabs(Ljava/util/List;)Ljava/util/List;
                move-result-object v$register
            """,
        )
    }
}

@Suppress("unused")
val hideInvitePromptsPatch = patch(
    name = "Hide Invite to Signal prompts",
    description = "Hide the Invite to Signal row in New Message and New Call contact pickers from Lumen settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    dependsOn(lumenSettingsPatch)

    execute {
        mutableClassDefBy(SETTINGS).methods.single { it.name == "hasInviteToggle" }.returnEarly(true)
        val configBuilder = mutableClassDefBy("$SIGNAL/contacts/paged/ContactSearchConfiguration\$ConfigurationBuilder;")
        configBuilder.methods.single {
            it.name == "arbitrary" && it.parameterTypes == listOf("Ljava/lang/String;", "[Ljava/lang/String;")
        }.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $SETTINGS->shouldHideArbitraryRow(Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :stock
                return-void
                :stock
            """,
        )
    }
}

@Suppress("unused")
val confirmBeforeCallingPatch = patch(
    name = "Confirm before calling",
    description = "Ask for confirmation before starting a voice or video call from Lumen settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGNAL)
    dependsOn(lumenSettingsPatch)

    execute {
        mutableClassDefBy(SETTINGS).methods.single { it.name == "hasCallConfirmToggle" }.returnEarly(true)
        val actions = mutableClassDefBy(COMMUNICATION_ACTIONS)

        val confirmVoice = actions.addSmaliMethod(
            name = "lumenConfirmVoiceCall",
            parameters = listOf(CALL_CONTEXT, RECIPIENT, ALREADY_IN_CALL),
            returnType = "Z",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            registerCount = 8,
            instructions = """
                invoke-static {}, $CALL_CONFIRM->shouldConfirmCall()Z
                move-result v0
                if-eqz v0, :proceed
                if-eqz p0, :proceed
                invoke-interface {p0}, $CALL_CONTEXT->isAvailable()Z
                move-result v0
                if-eqz v0, :proceed
                invoke-interface {p0}, $CALL_CONTEXT->getContext()Landroid/content/Context;
                move-result-object v0
                if-eqz v0, :proceed
                const/4 v1, 0x0
                if-eqz p1, :no_name
                invoke-virtual {p1, v0}, $RECIPIENT->getDisplayName(Landroid/content/Context;)Ljava/lang/String;
                move-result-object v1
                :no_name
                move-object v2, p0
                move-object v3, p1
                move-object v4, p2
                invoke-static/range {v0 .. v4}, $CALL_CONFIRM->confirmVoiceCall(Landroid/content/Context;Ljava/lang/String;$CALL_CONTEXT$RECIPIENT$ALREADY_IN_CALL)Z
                move-result v0
                return v0
                :proceed
                const/4 v0, 0x0
                return v0
            """,
        )

        val confirmVideo = actions.addSmaliMethod(
            name = "lumenConfirmVideoCall",
            parameters = listOf(CALL_CONTEXT, RECIPIENT, "Z", ALREADY_IN_CALL),
            returnType = "Z",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            registerCount = 10,
            instructions = """
                invoke-static {}, $CALL_CONFIRM->shouldConfirmCall()Z
                move-result v0
                if-eqz v0, :proceed
                if-eqz p0, :proceed
                invoke-interface {p0}, $CALL_CONTEXT->isAvailable()Z
                move-result v0
                if-eqz v0, :proceed
                invoke-interface {p0}, $CALL_CONTEXT->getContext()Landroid/content/Context;
                move-result-object v0
                if-eqz v0, :proceed
                const/4 v1, 0x0
                if-eqz p1, :no_name
                invoke-virtual {p1, v0}, $RECIPIENT->getDisplayName(Landroid/content/Context;)Ljava/lang/String;
                move-result-object v1
                :no_name
                move-object v2, p0
                move-object v3, p1
                move v4, p2
                move-object v5, p3
                invoke-static/range {v0 .. v5}, $CALL_CONFIRM->confirmVideoCall(Landroid/content/Context;Ljava/lang/String;$CALL_CONTEXT${RECIPIENT}Z$ALREADY_IN_CALL)Z
                move-result v0
                return v0
                :proceed
                const/4 v0, 0x0
                return v0
            """,
        )

        actions.methods.single {
            it.name == "startVoiceCall" && it.parameterTypes == listOf(CALL_CONTEXT, RECIPIENT, ALREADY_IN_CALL)
        }.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p2}, $confirmVoice
                move-result t0
                if-eqz t0, :stock
                return-void
                :stock
            """,
        )

        actions.methods.single {
            it.name == "startVideoCall" && it.parameterTypes == listOf(CALL_CONTEXT, RECIPIENT, "Z", ALREADY_IN_CALL)
        }.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p3}, $confirmVideo
                move-result t0
                if-eqz t0, :stock
                return-void
                :stock
            """,
        )
    }
}
