package com.gmodvr.flat;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

/**
 * Temporary placeholder for the reconstruction workspace.
 * This is not the original GDroid LauncherActivity.
 */
public final class LauncherActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView message = new TextView(this);
        message.setText(
            "GDroid reconstruction workspace\n\n" +
            "This is a clean placeholder, not the original launcher.\n" +
            "The original implementation must be rebuilt and tested."
        );
        message.setTextSize(18);
        message.setPadding(32, 48, 32, 48);
        setContentView(message);
    }
}
