package io.github.atharvsshete.extension.signal;

import android.content.Context;
import android.widget.Button;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function3;

public final class LumenSettingsRow implements Function3<Object, Composer, Integer, Unit> {
    @Override
    public Unit invoke(Object scope, Composer composer, Integer changed) {
        AndroidView_androidKt.AndroidView(LumenSettingsRow::createButton, null, null, composer, 0, 6);
        return Unit.INSTANCE;
    }

    private static Button createButton(Context context) {
        Button button = new Button(context, null, android.R.attr.borderlessButtonStyle);
        button.setText("Lumen");
        button.setAllCaps(false);
        button.setOnClickListener(view -> LumenSettings.show(view.getContext()));
        return button;
    }
}
