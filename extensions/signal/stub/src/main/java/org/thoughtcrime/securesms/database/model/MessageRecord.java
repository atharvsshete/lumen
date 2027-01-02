// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package org.thoughtcrime.securesms.database.model;

@SuppressWarnings("unused")
public abstract class MessageRecord {
    public long getId() {
        throw new UnsupportedOperationException("Stub");
    }

    public long getThreadId() {
        throw new UnsupportedOperationException("Stub");
    }

    public long getType() {
        throw new UnsupportedOperationException("Stub");
    }

    public long getExpiresIn() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isRemoteDelete() {
        throw new UnsupportedOperationException("Stub");
    }

    public boolean isViewOnce() {
        throw new UnsupportedOperationException("Stub");
    }
}
