package com.example.motionremote.sensors;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.motionremote.R;
import com.example.motionremote.core.GestureEvents;

public class MotionService extends Service implements SensorEventListener, ShakeDetector.OnShakeListener {
    public static final String CHANNEL_ID = "motion_channel";
    private static final int NOTIFICATION_ID = 1001;

    private HandlerThread sensorsThread;
    private Handler sensorsHandler;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor rotationVector;
    private ShakeDetector shakeDetector;
<<<<<<< HEAD
=======
    // Debug flag to enable detailed sensor logs in ShakeDetector
    private static final boolean DEBUG_SENSORS = false;
>>>>>>> 490a47d (Calibración de los sensores)

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d("MotionService", "onCreate");
        sensorsThread = new HandlerThread("SensorsThread");
        sensorsThread.start();
        sensorsHandler = new Handler(sensorsThread.getLooper());

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        }
<<<<<<< HEAD
        shakeDetector = new ShakeDetector(this, 2.3f, 500L, 1000L);
=======
    // Use updated, more conservative defaults exposed by ShakeDetector
    shakeDetector = new ShakeDetector(this, ShakeDetector.DEFAULT_G_THRESHOLD, ShakeDetector.DEFAULT_WINDOW_MS, ShakeDetector.DEFAULT_MIN_INTERVAL_MS);
    ShakeDetector.DEBUG_SENSORS = DEBUG_SENSORS;
>>>>>>> 490a47d (Calibración de los sensores)

        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME, sensorsHandler);
            Log.d("MotionService", "Acelerómetro registrado");
        } else {
            Log.w("MotionService", "Acelerómetro no disponible");
        }
        if (rotationVector != null) {
            sensorManager.registerListener(this, rotationVector, SensorManager.SENSOR_DELAY_GAME, sensorsHandler);
            Log.d("MotionService", "RotationVector registrado");
        } else {
            Log.w("MotionService", "RotationVector no disponible");
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("MotionService", "onStartCommand");
        if (intent != null && "STOP".equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        // Mover startForeground aquí para evitar restricciones de Android 14 al crearlo
        createNotificationChannel();
        Notification notification = buildNotification();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, 0);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("MotionService", "onDestroy");
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
            Log.d("MotionService", "Acelerómetro desregistrado");
        }
        if (sensorsThread != null) {
            sensorsThread.quitSafely();
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription(getString(R.string.notification_channel_desc));
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification() {
        Intent stopIntent = new Intent(this, MotionService.class);
        stopIntent.setAction("STOP");
        PendingIntent piStop = PendingIntent.getService(this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText("Sacudir para Next")
                .setSmallIcon(R.mipmap.ic_launcher)
                .addAction(0, getString(R.string.notification_stop), piStop)
                .setOngoing(true)
                .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE);
        return builder.build();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            shakeDetector.onAccelerometer(event.values[0], event.values[1], event.values[2], event.timestamp);
        } else if (event.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {
            handleTilt(event.values, event.timestamp);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override
    public void onShake() {
        Log.d("MotionService", "Shake detectado -> NEXT");
        Intent i = new Intent(GestureEvents.ACTION_GESTURE_COMMAND);
        i.putExtra(GestureEvents.EXTRA_COMMAND, GestureEvents.CMD_NEXT);
        i.setPackage(getPackageName());
        sendBroadcast(i);
    }

    // Detección de inclinación usando Rotation Vector → roll en grados
    private float[] rotationMatrix = new float[9];
    private float[] orientation = new float[3];
<<<<<<< HEAD
=======
    // For angular velocity estimation (deg/s)
    private float[] prevOrientation = null;
    private long prevOrientationTimeMs = 0L;
>>>>>>> 490a47d (Calibración de los sensores)
    private long lastTiltEventMs = 0L;
    private static final long TILT_DEBOUNCE_MS = 800L;
    private static final float ROLL_THRESHOLD_DEG = 25f; // ajustar sensibilidad

    private void handleTilt(float[] rotationVectorValues, long timestampNanos) {
        // Convertir a matriz de rotación y orientación
        try {
            android.hardware.SensorManager.getRotationMatrixFromVector(rotationMatrix, rotationVectorValues);
            android.hardware.SensorManager.getOrientation(rotationMatrix, orientation);
<<<<<<< HEAD
            // orientación: [azimuth, pitch, roll] en radianes
            float rollDeg = (float) Math.toDegrees(orientation[2]);
            long nowMs = timestampNanos / 1_000_000L;
            if (nowMs - lastTiltEventMs < TILT_DEBOUNCE_MS) return;
=======
                // orientación: [azimuth, pitch, roll] en radianes
                float rollDeg = (float) Math.toDegrees(orientation[2]);
                long nowMs = timestampNanos / 1_000_000L;
                // Estimate angular velocity (deg/s) by finite difference of orientation angles
                float angVelDegPerSec = 0f;
                if (prevOrientation != null && prevOrientationTimeMs > 0) {
                    float dRoll = Math.abs((float) Math.toDegrees(orientation[2] - prevOrientation[2]));
                    float dt = (nowMs - prevOrientationTimeMs) / 1000f;
                    if (dt > 0f) angVelDegPerSec = dRoll / dt;
                }
                // give estimate to shakeDetector for gating
                if (shakeDetector != null) {
                    shakeDetector.setAngularVelocityDegPerSec(angVelDegPerSec);
                }

                if (nowMs - lastTiltEventMs < TILT_DEBOUNCE_MS) {
                    // update prev orientation for next angular velocity estimation
                    if (prevOrientation == null) prevOrientation = new float[3];
                    System.arraycopy(orientation, 0, prevOrientation, 0, 3);
                    prevOrientationTimeMs = nowMs;
                    return;
                }
>>>>>>> 490a47d (Calibración de los sensores)

            if (rollDeg > ROLL_THRESHOLD_DEG) {
                // inclinado a la derecha → NEXT
                lastTiltEventMs = nowMs;
                Intent i = new Intent(GestureEvents.ACTION_GESTURE_COMMAND);
                i.putExtra(GestureEvents.EXTRA_COMMAND, GestureEvents.CMD_NEXT);
                i.setPackage(getPackageName());
                sendBroadcast(i);
                Log.d("MotionService", "Tilt derecha (" + rollDeg + ") -> NEXT");
            } else if (rollDeg < -ROLL_THRESHOLD_DEG) {
                // inclinado a la izquierda → PREV
                lastTiltEventMs = nowMs;
                Intent i = new Intent(GestureEvents.ACTION_GESTURE_COMMAND);
                i.putExtra(GestureEvents.EXTRA_COMMAND, GestureEvents.CMD_PREV);
                i.setPackage(getPackageName());
                sendBroadcast(i);
                Log.d("MotionService", "Tilt izquierda (" + rollDeg + ") -> PREV");
            }
        } catch (Exception e) {
            Log.w("MotionService", "Error procesando tilt", e);
        }
    }
}


