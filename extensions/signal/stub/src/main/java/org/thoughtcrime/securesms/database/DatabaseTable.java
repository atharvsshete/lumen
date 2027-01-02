// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package org.thoughtcrime.securesms.database;

@SuppressWarnings("unused")
public abstract class DatabaseTable {
    public SQLiteDatabase getWritableDatabase() {
        throw new UnsupportedOperationException("Stub");
    }

}
