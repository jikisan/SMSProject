package com.example.smsproject;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int BACKGROUND_LOCATION_REQUEST_CODE = 101;

    private TextView statusText;
    private Button grantPermissionsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        statusText = findViewById(R.id.statusText);
        grantPermissionsButton = findViewById(R.id.grantPermissionsButton);

        grantPermissionsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestNecessaryPermissions();
            }
        });

        requestNecessaryPermissions();
    }

    private void requestNecessaryPermissions() {
        String[] permissions = new String[] {
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.SEND_SMS,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };

        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (allGranted) {
            requestBackgroundLocationIfNeeded();
        } else {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        }
    }

    private void requestBackgroundLocationIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION},
                        BACKGROUND_LOCATION_REQUEST_CODE);
            } else {
                updateStatus(true);
            }
        } else {
            updateStatus(true);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                requestBackgroundLocationIfNeeded();
            } else {
                Toast.makeText(this, "Permissions denied. App may not work correctly.",
                        Toast.LENGTH_LONG).show();
                updateStatus(false);
            }
        } else if (requestCode == BACKGROUND_LOCATION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "All permissions granted!", Toast.LENGTH_SHORT).show();
                updateStatus(true);
            } else {
                Toast.makeText(this, "Background location denied. App may not work when closed.",
                        Toast.LENGTH_LONG).show();
                updateStatus(true);
            }
        }
    }

    private void updateStatus(boolean hasPermissions) {
        if (hasPermissions) {
            statusText.setText("✓ App is Active!\n\n" +
                    "Listening for SMS messages.\n\n" +
                    "When someone sends \"asa na ka?\" from number 1234,\n" +
                    "this app will automatically reply with GPS coordinates.");
            grantPermissionsButton.setVisibility(View.GONE);
        } else {
            statusText.setText("⚠ Permissions Required\n\n" +
                    "Please grant all permissions for the app to work.\n\n" +
                    "Click the button below to grant permissions.");
            grantPermissionsButton.setVisibility(View.VISIBLE);
        }
    }
}
