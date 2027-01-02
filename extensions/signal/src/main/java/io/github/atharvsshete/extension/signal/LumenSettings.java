package io.github.atharvsshete.extension.signal;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class LumenSettings {
    private static volatile SharedPreferences preferences;
    private static final AtomicBoolean refreshNotificationReminder = new AtomicBoolean();

    private LumenSettings() {
    }

    public static void initialize(Context context) {
        preferences = context.getSharedPreferences("lumen_features", Context.MODE_PRIVATE);
    }

    enum Feature {
        CLEAN_LINKS("clean_links", "Clean links before sending", hasCleanLinks()),
        DISABLE_SWIPE("disable_swipe_reply", "Disable swipe-to-reply", hasSwipeToggle()),
        HIDE_REMINDERS("hide_notification_reminders", "Hide notification reminders", hasReminderToggle()),
        HIDE_CALLS("hide_calls_tab", "Hide Calls tab", hasCallsToggle()),
        HIDE_INVITE_PROMPTS("hide_invite_prompts", "Hide Invite to Signal prompts", hasInviteToggle()),
        CONFIRM_CALL("confirm_before_calling", "Confirm before calling", hasCallConfirmToggle());

        final String key;
        final String label;
        final boolean installed;

        Feature(String key, String label, boolean installed) {
            this.key = key;
            this.label = label;
            this.installed = installed;
        }

        boolean enabled() {
            SharedPreferences local = preferences;
            return installed && local != null && local.getBoolean(key, false);
        }
    }

    // Each selected Morphe patch enables its own row in the in-app menu.
    static boolean hasCleanLinks() { return false; }
    static boolean hasSwipeToggle() { return false; }
    static boolean hasReminderToggle() { return false; }
    static boolean hasCallsToggle() { return false; }
    static boolean hasInviteToggle() { return false; }
    static boolean hasCallConfirmToggle() { return false; }

    public static boolean disableSwipeReply() {
        return Feature.DISABLE_SWIPE.enabled();
    }

    public static boolean hideNotificationReminders() {
        return Feature.HIDE_REMINDERS.enabled();
    }

    public static boolean shouldHideArbitraryRow(String code) {
        return Feature.HIDE_INVITE_PROMPTS.enabled() && "invite-to-signal".equals(code);
    }

    public static boolean confirmBeforeCalling() {
        return Feature.CONFIRM_CALL.enabled();
    }

    public static boolean consumeNotificationReminderChange() {
        return refreshNotificationReminder.getAndSet(false);
    }

    public static List<?> filterNavigationTabs(List<?> destinations) {
        if (!Feature.HIDE_CALLS.enabled()) {
            return destinations;
        }
        List<Object> visible = new ArrayList<>(destinations);
        visible.removeIf(route -> route instanceof Enum<?> && ((Enum<?>) route).name().equals("Calls"));
        return visible;
    }

    static void show(Context context) {
        if (preferences == null) {
            initialize(context.getApplicationContext());
        }
        List<Feature> installed = new ArrayList<>();
        for (Feature feature : Feature.values()) {
            if (feature.installed) {
                installed.add(feature);
            }
        }

        String[] labels = new String[installed.size()];
        boolean[] selected = new boolean[installed.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = installed.get(i).label;
            selected[i] = installed.get(i).enabled();
        }

        new AlertDialog.Builder(context)
                .setTitle("Lumen")
                .setMultiChoiceItems(labels, selected, (dialog, index, enabled) -> selected[index] = enabled)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, button) -> {
                    boolean previouslyHidden = hideNotificationReminders();
                    SharedPreferences.Editor edit = preferences.edit();
                    for (int i = 0; i < selected.length; i++) {
                        edit.putBoolean(installed.get(i).key, selected[i]);
                    }
                    edit.apply();
                    if (previouslyHidden != hideNotificationReminders()) {
                        refreshNotificationReminder.set(true);
                    }
                })
                .show();
    }
}
