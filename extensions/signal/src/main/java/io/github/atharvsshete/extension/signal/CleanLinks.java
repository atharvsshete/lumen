package io.github.atharvsshete.extension.signal;

import android.app.AlertDialog;
import android.net.Uri;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CleanLinks {
    private static final int CLEAN_LINKS_ITEM = 0x4c554d45;
    private static final Pattern LINK = Pattern.compile("(?i)\\bhttps?://[^\\s<>\\\"\u201c\u201d]+");

    private CleanLinks() {
    }

    public static void addMenuItem(Menu menu, EditText composer) {
        menu.add(Menu.NONE, CLEAN_LINKS_ITEM, Menu.NONE, "Clean links").setOnMenuItemClickListener(item -> {
            preview(composer);
            return true;
        });
        updateMenuVisibility(menu);
    }

    public static void updateMenuVisibility(Menu menu) {
        MenuItem item = menu.findItem(CLEAN_LINKS_ITEM);
        if (item != null) {
            item.setVisible(LumenSettings.Feature.CLEAN_LINKS.enabled());
        }
    }

    private static void preview(EditText composer) {
        if (!LumenSettings.Feature.CLEAN_LINKS.enabled()) {
            return;
        }
        String draft = composer.getText().toString();
        List<Change> changes = collectChanges(draft);
        if (changes.isEmpty()) {
            Toast.makeText(composer.getContext(), "No supported tracking parameters found", Toast.LENGTH_SHORT).show();
            return;
        }

        SpannableStringBuilder preview = new SpannableStringBuilder(draft);
        applyChanges(preview, changes);
        new AlertDialog.Builder(composer.getContext())
                .setTitle("Clean links in draft?")
                .setMessage(preview)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Clean links", (dialog, which) -> {
                    Editable text = composer.getText();
                    if (draft.contentEquals(text)) {
                        applyChanges(text, changes);
                    } else {
                        Toast.makeText(composer.getContext(), "Draft changed. Open Clean links again.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private static void applyChanges(Editable draft, List<Change> changes) {
        for (int i = changes.size() - 1; i >= 0; i--) {
            Change change = changes.get(i);
            draft.replace(change.start, change.end, change.url);
        }
    }

    private static List<Change> collectChanges(String draft) {
        List<Change> changes = new ArrayList<>();
        Matcher matcher = LINK.matcher(draft);
        while (matcher.find()) {
            int end = trimTrailingPunctuation(draft, matcher.start(), matcher.end());
            String original = draft.substring(matcher.start(), end);
            String cleaned = clean(original);
            if (!original.equals(cleaned)) {
                changes.add(new Change(matcher.start(), end, cleaned));
            }
        }
        return changes;
    }

    private static int trimTrailingPunctuation(String draft, int start, int end) {
        while (end > start) {
            char last = draft.charAt(end - 1);
            if (".,!?;".indexOf(last) >= 0) {
                end--;
            } else if (last == ')' && unmatchedClosingParen(draft, start, end)) {
                end--;
            } else {
                return end;
            }
        }
        return end;
    }

    private static boolean unmatchedClosingParen(String text, int start, int end) {
        int balance = 0;
        for (int i = start; i < end; i++) {
            if (text.charAt(i) == '(') balance++;
            if (text.charAt(i) == ')') balance--;
        }
        return balance < 0;
    }

    static String clean(String url) {
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException exception) {
            return url;
        }
        String host = uri.getHost();
        String query = uri.getRawQuery();
        if (host == null || query == null || uri.getRawUserInfo() != null) {
            return url;
        }
        host = host.toLowerCase(Locale.ROOT);
        List<String> kept = new ArrayList<>();
        boolean removed = false;
        for (String parameter : query.split("&", -1)) {
            int delimiter = parameter.indexOf('=');
            String rawKey = delimiter < 0 ? parameter : parameter.substring(0, delimiter);
            String key = Uri.decode(rawKey).toLowerCase(Locale.ROOT);
            // A URL signature can cover every query value. Leave these links intact.
            if (key.equals("signature") || key.equals("sig") || key.equals("token")
                    || key.equals("policy") || key.equals("hash") || key.startsWith("x-amz-")
                    || key.startsWith("x-goog-") || key.equals("x-ms-signature")) {
                return url;
            }
            boolean tracking = key.startsWith("utm_") || key.equals("fbclid") || key.equals("gclid")
                    || key.equals("msclkid")
                    || (key.equals("si") && (isDomain(host, "youtube.com") || isDomain(host, "youtu.be")))
                    || (key.equals("igsh") && isDomain(host, "instagram.com"));
            if (tracking) {
                removed = true;
            } else {
                kept.add(parameter);
            }
        }
        if (!removed) {
            return url;
        }
        int queryStart = url.indexOf('?');
        int fragmentStart = url.indexOf('#', queryStart);
        String preserved = String.join("&", kept);
        return url.substring(0, queryStart)
                + (preserved.isEmpty() ? "" : "?" + preserved)
                + (fragmentStart < 0 ? "" : url.substring(fragmentStart));
    }

    private static boolean isDomain(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    private static final class Change {
        final int start;
        final int end;
        final String url;

        Change(int start, int end, String url) {
            this.start = start;
            this.end = end;
            this.url = url;
        }
    }
}
