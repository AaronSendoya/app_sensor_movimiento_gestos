package com.example.motionremote.sensors;

public class ShakeDetector {
    public interface OnShakeListener { void onShake(); }

    private final OnShakeListener listener;
    private final float gThreshold;
    private final long windowMs;
    private final long minIntervalMs;

<<<<<<< HEAD
=======
    // --- New calibration/constants (tweakable) ---
    // Default values are conservative to reduce false positives on lateral sways.
    public static final float DEFAULT_G_THRESHOLD = 2.8f; // g's (previously ~2.3f)
    public static final long DEFAULT_WINDOW_MS = 500L; // window in ms (400-600ms recommended)
    public static final long DEFAULT_MIN_INTERVAL_MS = 1300L; // debounce between shakes (1200-1500ms)
    private static final float ALPHA = 0.9f; // gravity filter alpha (higher -> more smoothing of slow movements)
    private static final float JERK_THRESHOLD = 6.0f; // g per second (requires a rapid change)
    private static final float DOMINANT_AXIS_RATIO = 0.8f; // if one axis >80% energy, ignore (likely lateral sway)
    private static final int MIN_PEAK_COUNT = 2; // require at least this many peaks inside window
    private static final float ANGULAR_VEL_THRESHOLD_DEG_S = 100f; // deg/s; if rotation is high without accel, likely a wrist turn
    public static boolean DEBUG_SENSORS = false; // set true to enable detailed logs

>>>>>>> 490a47d (Calibración de los sensores)
    private float gravityX = 0f;
    private float gravityY = 0f;
    private float gravityZ = 0f;

    private boolean windowActive = false;
    private long windowStartMs = 0L;
    private long lastShakeMs = 0L;
<<<<<<< HEAD
=======
    private int peakCount = 0;

    // For jerk calculation
    private float prevGMag = 0f;
    private long prevTimeMs = 0L;

    // Angular velocity (deg/s) reported from MotionService when rotation vector is available
    private float lastAngularVelocityDegPerSec = 0f;
>>>>>>> 490a47d (Calibración de los sensores)

    public ShakeDetector(OnShakeListener listener, float gThreshold, long windowMs, long minIntervalMs) {
        this.listener = listener;
        this.gThreshold = gThreshold;
        this.windowMs = windowMs;
        this.minIntervalMs = minIntervalMs;
    }

    public void onAccelerometer(float ax, float ay, float az, long timestampNanos) {
        // Convert timestamp nanos to ms for easier comparisons
        long nowMs = timestampNanos / 1_000_000L;
<<<<<<< HEAD
        // High-pass filter to remove gravity
        final float alpha = 0.8f;
        gravityX = alpha * gravityX + (1 - alpha) * ax;
        gravityY = alpha * gravityY + (1 - alpha) * ay;
        gravityZ = alpha * gravityZ + (1 - alpha) * az;
=======
        // High-pass filter to remove gravity (exponential smoothing)
        gravityX = ALPHA * gravityX + (1 - ALPHA) * ax;
        gravityY = ALPHA * gravityY + (1 - ALPHA) * ay;
        gravityZ = ALPHA * gravityZ + (1 - ALPHA) * az;
>>>>>>> 490a47d (Calibración de los sensores)

        float gx = ax - gravityX;
        float gy = ay - gravityY;
        float gz = az - gravityZ;

        float gMag = (float) Math.sqrt(gx * gx + gy * gy + gz * gz) / 9.80665f; // in g

<<<<<<< HEAD
        if (gMag > gThreshold) {
            if (!windowActive) {
                windowActive = true;
                windowStartMs = nowMs;
=======
        // Jerk: magnitude change rate (g / s)
        float jerk = 0f;
        if (prevTimeMs > 0 && nowMs > prevTimeMs) {
            float dt = (nowMs - prevTimeMs) / 1000f; // seconds
            if (dt > 0f) {
                jerk = Math.abs(gMag - prevGMag) / dt;
            }
        }

        // Axis dominance check: reject if a single axis overwhelmingly dominates (likely sway)
        float energy = gx*gx + gy*gy + gz*gz + 1e-6f;
        float fracX = (gx*gx) / energy;
        float fracY = (gy*gy) / energy;
        float fracZ = (gz*gz) / energy;
        boolean dominantAxis = (fracX > DOMINANT_AXIS_RATIO) || (fracY > DOMINANT_AXIS_RATIO) || (fracZ > DOMINANT_AXIS_RATIO);

        // Angular gating: if high rotation rate without concurrent high accel, ignore (wrist/turn)
        if (lastAngularVelocityDegPerSec > ANGULAR_VEL_THRESHOLD_DEG_S && gMag < gThreshold) {
            if (DEBUG_SENSORS) {
                android.util.Log.d("ShakeDetector", String.format("IGNORED by angular gating: angVel=%.1f deg/s g=%.2f", lastAngularVelocityDegPerSec, gMag));
            }
            // update prevs and exit early
            prevGMag = gMag; prevTimeMs = nowMs;
            return;
        }

        // Peak detection: count peaks that have sufficient magnitude and jerk and are not single-axis dominated
        boolean isPeak = (gMag > gThreshold) && (jerk > JERK_THRESHOLD) && (!dominantAxis);
        if (isPeak) {
            if (!windowActive) {
                windowActive = true;
                windowStartMs = nowMs;
                peakCount = 1;
            } else {
                peakCount++;
            }
            if (DEBUG_SENSORS) {
                android.util.Log.d("ShakeDetector", String.format("PEAK detected g=%.2f jerk=%.2f peaks=%d fracX=%.2f fracY=%.2f fracZ=%.2f", gMag, jerk, peakCount, fracX, fracY, fracZ));
>>>>>>> 490a47d (Calibración de los sensores)
            }
        }

        if (windowActive) {
            if (nowMs - windowStartMs >= windowMs) {
<<<<<<< HEAD
                // window elapsed; register a shake event
                windowActive = false;
                if (nowMs - lastShakeMs >= minIntervalMs) {
                    lastShakeMs = nowMs;
                    if (listener != null) listener.onShake();
                }
            }
        }
=======
                // window elapsed; decide
                windowActive = false;
                int peaks = peakCount;
                peakCount = 0;
                if (peaks >= MIN_PEAK_COUNT) {
                    if (nowMs - lastShakeMs >= minIntervalMs) {
                        lastShakeMs = nowMs;
                        if (listener != null) {
                            if (DEBUG_SENSORS) android.util.Log.d("ShakeDetector", "SHAKE accepted (peaks=" + peaks + ")");
                            listener.onShake();
                        }
                    } else {
                        if (DEBUG_SENSORS) android.util.Log.d("ShakeDetector", "SHAKE suppressed by minInterval");
                    }
                } else {
                    if (DEBUG_SENSORS) android.util.Log.d("ShakeDetector", "window ended but peaks < MIN_PEAK_COUNT -> ignored (" + peaks + ")");
                }
            }
        }

        // persist previous values for next iteration
        prevGMag = gMag;
        prevTimeMs = nowMs;
        if (DEBUG_SENSORS) {
            android.util.Log.d("ShakeDetector", String.format("ACC sample g=%.2f jerk=%.2f dominated=%b angVel=%.1f", gMag, jerk, dominantAxis, lastAngularVelocityDegPerSec));
        }
    }

    /**
     * Called by MotionService (or sensor owner) to provide an estimate of angular velocity (deg/s)
     * derived from rotation vector or gyroscope. Used only for gating heuristics.
     */
    public void setAngularVelocityDegPerSec(float angVelDegPerSec) {
        this.lastAngularVelocityDegPerSec = Math.abs(angVelDegPerSec);
>>>>>>> 490a47d (Calibración de los sensores)
    }
}


