package org.thoughtcrime.securesms.util;

import org.thoughtcrime.securesms.recipients.Recipient;

@SuppressWarnings("unused")
public final class CommunicationActions {
    public interface CallContext {
    }

    public interface OnUserAlreadyInAnotherCall {
    }

    public static void startVoiceCall(
            CallContext callContext,
            Recipient recipient,
            OnUserAlreadyInAnotherCall onUserAlreadyInAnotherCall) {
        throw new UnsupportedOperationException("Stub");
    }

    public static void startVideoCall(
            CallContext callContext,
            Recipient recipient,
            boolean isCallLink,
            OnUserAlreadyInAnotherCall onUserAlreadyInAnotherCall) {
        throw new UnsupportedOperationException("Stub");
    }
}
