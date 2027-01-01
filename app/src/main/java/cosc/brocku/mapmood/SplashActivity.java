package cosc.brocku.mapmood;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * {@link AppCompatActivity} that serves as the splash screen for the MapMood application.
 * This activity displays a splash screen for a predefined duration before navigating
 * to the {@link MainActivity}. It also hides the Action Bar to provide an immersive
 * splash screen experience.
 */
public class SplashActivity extends AppCompatActivity {

    /**
     * Duration for which the splash screen is displayed, in milliseconds.
     * Currently set to 3 seconds.
     */
    private static final int SPLASH_DELAY_MS = 3000; // 3-second delay

    /**
     * Called when the activity is first created.
     * This method sets up the splash screen by hiding the Action Bar, setting the
     * content view, and scheduling a transition to the {@link MainActivity} after a delay.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this contains the data it most recently supplied in {@link #onSaveInstanceState}.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide the Action Bar if it exists to provide a full-screen splash experience
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Set the layout for the splash screen
        setContentView(R.layout.activity_splash);
        SystemBarInsets.apply(this);

        // Delay the splash screen for a specified duration before navigating to MainActivity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Create an intent to start the MainActivity
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent); // Start MainActivity
            finish(); // Finish SplashActivity so it's removed from the back stack
        }, SPLASH_DELAY_MS); // Delay duration in milliseconds
    }
}
