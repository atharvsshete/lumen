package io.github.atharvsshete.extension.signal;

import android.app.AlertDialog;
import android.content.Context;

import org.thoughtcrime.securesms.recipients.Recipient;
import org.thoughtcrime.securesms.util.CommunicationActions;

import java.util.concurrent.atomic.AtomicBoolean;

public final class CallConfirm {
    private static final AtomicBoolean confirmed = new AtomicBoolean();

    private CallConfirm() {
    }

    public static boolean shouldConfirmCall() {
        if (!LumenSettings.confirmBeforeCalling()) {
            return false;
        }
        return !confirmed.getAndSet(false);
    }

    public static boolean confirmVoiceCall(
            Context context,
            String displayName,
            CommunicationActions.CallContext callContext,
            Recipient recipient,
            CommunicationActions.OnUserAlreadyInAnotherCall onUserAlreadyInAnotherCall) {
        if (context == null) {
            return false;
        }
        String message = (displayName != null && !displayName.isEmpty())
                ? "Voice call " + displayName + "?"
                : "Start this voice call?";
        new AlertDialog.Builder(context)
                .setTitle("Start voice call?")
                .setMessage(message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Call", (dialog, which) -> {
                    confirmed.set(true);
                    CommunicationActions.startVoiceCall(callContext, recipient, onUserAlreadyInAnotherCall);
                })
                .show();
        return true;
    }

    public static boolean confirmVideoCall(
            Context context,
            String displayName,
            CommunicationActions.CallContext callContext,
            Recipient recipient,
            boolean isCallLink,
            CommunicationActions.OnUserAlreadyInAnotherCall onUserAlreadyInAnotherCall) {
        if (context == null) {
            return false;
        }
        String message = (displayName != null && !displayName.isEmpty())
                ? "Video call " + displayName + "?"
                : "Start this video call?";
        new AlertDialog.Builder(context)
                .setTitle("Start video call?")
                .setMessage(message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Call", (dialog, which) -> {
                    confirmed.set(true);
                    CommunicationActions.startVideoCall(callContext, recipient, isCallLink, onUserAlreadyInAnotherCall);
                })
                .show();
        return true;
    }
}
