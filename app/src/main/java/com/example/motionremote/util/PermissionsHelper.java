package com.example.motionremote.util;

import android.content.pm.PackageManager;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

public class PermissionsHelper {
    public interface OnPermissionResultListener {
        void onGranted();
        void onDenied();
    }

    private final ComponentActivity activity;
    private final ActivityResultLauncher<String> requestPermissionLauncher;
    private final ActivityResultLauncher<String> requestNotificationsLauncher;
    private OnPermissionResultListener listener;

    public PermissionsHelper(@NonNull ComponentActivity activity) {
        this.activity = activity;
        this.requestPermissionLauncher = activity.registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), isGranted -> {
                    if (listener != null) {
                        if (isGranted) listener.onGranted();
                        else listener.onDenied();
                    }
                }
        );
        this.requestNotificationsLauncher = activity.registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), isGranted -> { /* opcional: feedback */ }
        );
    }

    public boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(activity, android.Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    public void requestCameraPermission(@NonNull OnPermissionResultListener listener) {
        this.listener = listener;
        if (hasCameraPermission()) {
            listener.onGranted();
            return;
        }
        Toast.makeText(activity, "Se requiere permiso de cámara para la vista previa", Toast.LENGTH_SHORT).show();
        requestPermissionLauncher.launch(android.Manifest.permission.CAMERA);
    }

    public void requestPostNotificationsIfNeeded() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(activity, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestNotificationsLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}


