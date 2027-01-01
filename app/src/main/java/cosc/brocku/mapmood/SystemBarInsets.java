package cosc.brocku.mapmood;

import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Keeps content clear of the status bar, navigation bar, display cutout and keyboard.
 *
 * <p>Targeting Android 15+ (SDK 35+) makes every window edge-to-edge, so without this the
 * Map/Moods buttons and the Save button would sit under the gesture/navigation bar.
 */
final class SystemBarInsets {

    private SystemBarInsets() {
    }

    /**
     * Pads the activity's content view by the system bar insets. The top inset is skipped when an
     * action bar is showing, because the action bar already sits below the status bar.
     */
    static void apply(AppCompatActivity activity) {
        View content = activity.findViewById(android.R.id.content);
        if (content == null) {
            return;
        }
        ViewCompat.setOnApplyWindowInsetsListener(content, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime());
            ActionBar actionBar = activity.getSupportActionBar();
            boolean actionBarShowing = actionBar != null && actionBar.isShowing();
            view.setPadding(bars.left, actionBarShowing ? 0 : bars.top, bars.right, bars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(content);
    }
}
