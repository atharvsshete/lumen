// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package org.thoughtcrime.securesms.database;

import org.thoughtcrime.securesms.database.model.MessageId;

@SuppressWarnings("unused")
public class DatabaseObserver {
    public void notifyMessageUpdateObservers(MessageId messageId) {
        throw new UnsupportedOperationException("Stub");
    }

    public void notifyConversationListeners(long threadId) {
        throw new UnsupportedOperationException("Stub");
    }
}
