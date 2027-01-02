// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package org.thoughtcrime.securesms.dependencies;

import org.thoughtcrime.securesms.database.DatabaseObserver;
import org.thoughtcrime.securesms.recipients.LiveRecipientCache;

@SuppressWarnings("unused")
public final class AppDependencies {
    public static LiveRecipientCache getRecipientCache() {
        throw new UnsupportedOperationException("Stub");
    }

    public static DatabaseObserver getDatabaseObserver() {
        throw new UnsupportedOperationException("Stub");
    }
}
