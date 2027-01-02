// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.extension.signal;

import org.signal.core.models.recipients.RecipientId;
import org.thoughtcrime.securesms.database.DatabaseObserver;
import org.thoughtcrime.securesms.database.MessageTable;
import org.thoughtcrime.securesms.database.model.MessageId;
import org.thoughtcrime.securesms.database.model.MessageRecord;
import org.thoughtcrime.securesms.database.model.MmsMessageRecord;
import org.thoughtcrime.securesms.dependencies.AppDependencies;
import org.thoughtcrime.securesms.util.MessageRecordUtil;

public final class AntiDeleteMessages {
    public static final long REMOTE_DELETE_MARKER = 1L << 40;

    private AntiDeleteMessages() {
    }

    public static boolean keep(MessageTable table, MessageRecord record, RecipientId deletedBy) {
        if (record.isRemoteDelete() || record.isViewOnce() || record.getExpiresIn() != 0
                || MessageRecordUtil.isStory(record)
                || AppDependencies.getRecipientCache().getSelfId().equals(deletedBy)) {
            return false;
        }

        MessageId latestRevision = record instanceof MmsMessageRecord
                ? ((MmsMessageRecord) record).getLatestRevisionId()
                : null;
        long id = latestRevision != null ? latestRevision.getId() : record.getId();

        // Every revision points to the latest row, which is the row the conversation observes.
        table.getWritableDatabase().execSQL(
                "UPDATE message SET type = type | ? WHERE (_id = ? OR latest_revision_id = ?) AND deleted_by IS NULL",
                new Object[]{REMOTE_DELETE_MARKER, id, id});
        DatabaseObserver observer = AppDependencies.getDatabaseObserver();
        observer.notifyMessageUpdateObservers(new MessageId(id));
        observer.notifyConversationListeners(record.getThreadId());
        return true;
    }

    public static boolean isKept(MessageRecord record) {
        return (record.getType() & REMOTE_DELETE_MARKER) != 0;
    }
}
