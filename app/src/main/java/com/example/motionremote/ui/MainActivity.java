package com.example.motionremote.ui;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

import com.example.motionremote.R;
import com.example.motionremote.core.GestureEvents;
import com.example.motionremote.core.MiniPlayer;
import com.example.motionremote.databinding.ActivityMainBinding;
import com.example.motionremote.receivers.GestureCommandReceiver;
import com.example.motionremote.receivers.MotionReceiver;
import com.example.motionremote.sensors.MotionService;
import com.example.motionremote.util.PermissionsHelper;

public class MainActivity extends AppCompatActivity implements GestureCommandReceiver.UiUpdater {
    private PermissionsHelper permissionsHelper;
    private MiniPlayer miniPlayer;
    private GestureCommandReceiver gestureCommandReceiver;
    private MotionReceiver motionReceiver;

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        miniPlayer = new MiniPlayer();
        permissionsHelper = new PermissionsHelper(this);

        binding.btnPlayPause.setOnClickListener(v -> onPlayerStateChanged(miniPlayer.togglePlayPause(), "Botón Play/Pause"));
        binding.btnNext.setOnClickListener(v -> onNextChanged(miniPlayer.next(), "Botón Next"));

        if (permissionsHelper.hasCameraPermission()) {
            attachCameraFragment();
        } else {
            permissionsHelper.requestCameraPermission(new PermissionsHelper.OnPermissionResultListener() {
                @Override
                public void onGranted() { attachCameraFragment(); }
                @Override
                public void onDenied() { Log.w("MainActivity", "Permiso de cámara denegado"); }
            });
        }

        // Solicitar POST_NOTIFICATIONS si aplica antes de iniciar el servicio foreground
        permissionsHelper.requestPostNotificationsIfNeeded();

        // Iniciar servicio de movimiento en primer plano
        Intent svc = new Intent(this, MotionService.class);
        ContextCompat.startForegroundService(this, svc);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Registrar receivers dinámicamente
        gestureCommandReceiver = new GestureCommandReceiver(miniPlayer, this);
        IntentFilter f1 = new IntentFilter(GestureEvents.ACTION_GESTURE_COMMAND);
        ContextCompat.registerReceiver(this, gestureCommandReceiver, f1, ContextCompat.RECEIVER_NOT_EXPORTED);

        motionReceiver = new MotionReceiver();
        IntentFilter f2 = new IntentFilter(GestureEvents.ACTION_MOTION_EVENT);
        ContextCompat.registerReceiver(this, motionReceiver, f2, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gestureCommandReceiver != null) {
            unregisterReceiver(gestureCommandReceiver);
            gestureCommandReceiver = null;
        }
        if (motionReceiver != null) {
            unregisterReceiver(motionReceiver);
            motionReceiver = null;
        }
    }

    private void attachCameraFragment() {
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.replace(R.id.fragmentContainer, new CameraXFragment());
        ft.commitAllowingStateLoss();
    }

    @Override
    public void onPlayerStateChanged(boolean isPlaying, String lastEventText) {
        binding.txtStatus.setText("Estado: " + (isPlaying ? "Playing" : "Paused"));
        binding.txtLastEvent.setText("Último evento: " + lastEventText);
    }

    @Override
    public void onNextChanged(int trackIndex, String lastEventText) {
        binding.txtLastEvent.setText("Último evento: " + lastEventText + " | Pista: #" + trackIndex);
    }

    @Override
    public void onPrevChanged(int trackIndex, String lastEventText) {
        binding.txtLastEvent.setText("Último evento: " + lastEventText + " | Pista: #" + trackIndex);
    }
}


