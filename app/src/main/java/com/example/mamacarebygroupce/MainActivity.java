package com.example.mamacarebygroupce;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.activity.ComponentActivity;
import androidx.activity.compose.ComponentActivityKt;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.mamacarebygroupce.db.DatabaseDriverFactory;
import com.example.mamacarebygroupce.location.LocationProvider;
import com.example.mamacarebygroupce.notifications.AndroidNotificationService;
import com.example.mamacarebygroupce.ui.screens.AppKt;
import kotlin.Unit;

public class MainActivity extends ComponentActivity {

    private LocationProvider locationProvider;

    // Runtime permission launcher for location
    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            // Permissions handled — LocationProvider checks them internally on each call
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        locationProvider = new LocationProvider(this);

        // Request permissions proactively so the OS dialog appears early
        boolean hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean hasCoarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean hasRecord = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;

        if (!hasFine && !hasCoarse || !hasRecord) {
            locationPermissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.RECORD_AUDIO
            });
        }

        // Request Notification Permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        final String geminiKey = BuildConfig.GEMINI_API_KEY != null ? BuildConfig.GEMINI_API_KEY : "";
        final String speechKey = BuildConfig.SPEECH_API_KEY != null ? BuildConfig.SPEECH_API_KEY : "";
        final LocationProvider lp = locationProvider;
        final DatabaseDriverFactory driverFactory = new DatabaseDriverFactory(this);
        final AndroidNotificationService notificationService = new AndroidNotificationService(this);

        // Bridge between Java and the shared Kotlin App with SQLDelight persistence
        ComponentActivityKt.setContent(this, null, (composer, i) -> {
            AppKt.App(
                driverFactory,
                lp,
                notificationService,
                geminiKey,
                speechKey,
                composer,
                0, // Use 0 to let Compose evaluate stability or use default bits
                0
            );
            return Unit.INSTANCE;
        });
    }
}
