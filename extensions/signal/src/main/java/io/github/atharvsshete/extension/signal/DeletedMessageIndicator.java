// Adapted from Yosarso Patches (GPL-3.0). See NOTICE for source and attribution.

package io.github.atharvsshete.extension.signal;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.CharacterStyle;
import android.text.style.ReplacementSpan;
import android.widget.TextView;

import org.thoughtcrime.securesms.database.model.MessageRecord;

public final class DeletedMessageIndicator {
    private static final String LABEL = "lumen_deleted_message_label";
    private static final int RED_ON_LIGHT = 0xFFBA1B1B;
    private static final int RED_ON_DARK = 0xFFFFB4A9;

    private DeletedMessageIndicator() {
    }

    public static void decorate(TextView date, MessageRecord record) {
        if (!AntiDeleteMessages.isKept(record)) {
            return;
        }

        Resources resources = date.getResources();
        String packageName = date.getContext().getPackageName();
        int labelId = resources.getIdentifier(LABEL, "string", packageName);
        if (labelId == 0) {
            packageName = "org.thoughtcrime.securesms";
            labelId = resources.getIdentifier(LABEL, "string", packageName);
        }
        String label = labelId != 0 ? resources.getString(labelId) : "Deleted";
        CharSequence timestamp = date.getText();
        CharSequence description = date.getContentDescription();

        if (timestamp instanceof Spanned
                && ((Spanned) timestamp).getSpans(0, timestamp.length(), RedSpan.class).length != 0) {
            return;
        }

        int iconId = resources.getIdentifier("symbol_trash_compact_20", "drawable", packageName);
        Drawable icon = iconId != 0 ? date.getContext().getDrawable(iconId) : null;
        SpannableStringBuilder text = new SpannableStringBuilder();
        if (icon != null) {
            text.append("\uFFFC ");
            text.setSpan(new IconSpan(icon.mutate()), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        int labelStart = text.length();
        text.append(label);
        text.setSpan(new RedSpan(), labelStart, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        date.setText(text.append(" · ").append(timestamp));
        date.setContentDescription(TextUtils.concat(label, ", ",
                TextUtils.isEmpty(description) ? timestamp : description));
    }

    // Light footer text means a dark bubble or media behind it.
    static int red(int textColor) {
        int brightness = Color.red(textColor) * 299 + Color.green(textColor) * 587 + Color.blue(textColor) * 114;
        return brightness > 127_500 ? RED_ON_DARK : RED_ON_LIGHT;
    }

    static final class RedSpan extends CharacterStyle {
        @Override
        public void updateDrawState(TextPaint paint) {
            paint.setColor(red(paint.getColor()));
        }
    }

    static final class IconSpan extends ReplacementSpan {
        private final Drawable icon;

        IconSpan(Drawable icon) {
            this.icon = icon;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            return Math.round(paint.getTextSize());
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end,
                         float x, int top, int y, int bottom, Paint paint) {
            int size = Math.round(paint.getTextSize());
            Paint.FontMetricsInt metrics = paint.getFontMetricsInt();
            icon.setBounds(0, 0, size, size);
            icon.setTint(red(paint.getColor()));
            canvas.save();
            canvas.translate(x, y + (metrics.ascent + metrics.descent - size) / 2f);
            icon.draw(canvas);
            canvas.restore();
        }
    }
}
