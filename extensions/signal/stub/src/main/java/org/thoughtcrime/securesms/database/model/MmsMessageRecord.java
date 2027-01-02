// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package org.thoughtcrime.securesms.database.model;

@SuppressWarnings("unused")
public abstract class MmsMessageRecord extends MessageRecord {
    public MessageId getLatestRevisionId() {
        throw new UnsupportedOperationException("Stub");
    }
}
