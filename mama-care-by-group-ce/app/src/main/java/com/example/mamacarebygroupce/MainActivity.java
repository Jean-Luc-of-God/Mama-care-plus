package com.example.mamacarebygroupce;

import android.os.Bundle;
import androidx.activity.ComponentActivity;

public class MainActivity extends ComponentActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // This is the correct way to call our cross-platform Compose UI
        // from a Java Activity.
        AndroidApp.setContent(this);
    }
}
