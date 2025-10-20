package com.example.motionremote.ml;

import android.content.Context;
import android.content.Intent;
import android.media.Image;
import android.util.Log;
<<<<<<< HEAD
=======
import android.graphics.PointF;
>>>>>>> 490a47d (Calibración de los sensores)

import androidx.annotation.NonNull;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;

import com.example.motionremote.core.Debounce;
import com.example.motionremote.core.GestureEvents;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.pose.Pose;
import com.google.mlkit.vision.pose.PoseDetection;
import com.google.mlkit.vision.pose.PoseDetector;
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions;
import com.google.mlkit.vision.pose.PoseLandmark;

import java.util.ArrayDeque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HandGestureAnalyzer implements ImageAnalysis.Analyzer {
    private static final String TAG = "HandGestureAnalyzer";
    private final Context appContext;
    private final ExecutorService mlExecutor;
    private final Debounce commandDebounce;
    private final PoseDetector poseDetector;
<<<<<<< HEAD
    private final ArrayDeque<Boolean> raisedWindow;
=======

    // --- Open-palm detection constants (configurables) ---
    private static final float VIS_THRESH = 0.60f; // minimal visibility/confidence for landmarks
    private static final float FINGER_EXT_RATIO = 0.65f; // tip-to-wrist / palm_width
    private static final float FINGER_BEND_MAX_DEG = 35f; // if angle-based checks available
    private static final float THUMB_SPREAD_RATIO = 0.35f; // thumb_tip to index_mcp relative to palm width
    private static final float PALM_OPEN_RATIO = 0.75f; // avg tip distance to palm center / palm_width
    private static final float MIN_AREA_RATIO = 0.8f;
    private static final float MAX_AREA_RATIO = 6.0f;
    private static final int TEMPORAL_WINDOW_N = 5;
    private static final int TEMPORAL_REQUIRE_K = 3;
    private static final long DEBOUNCE_MS = 1200L; // respect existing debounce
    // Cooldown after emitting a PLAY_PAUSE (do not re-arm until palm disappears + cooldown elapsed)
    private static final long COOLDOWN_MS = 1300L; // recommended 1.3s
    private static final int OFF_FRAMES_REQUIRED = 3; // frames without palm to re-arm
    private static final boolean DEBUG_GESTURE = true; // set to true for debug logs

    // Temporal buffer for open-palm frames
    private final ArrayDeque<Boolean> openPalmWindow;
    private int frameCounter = 0;
    // State machine to avoid repeated emits while palm stays in view
    private enum State { IDLE, HAND_VALID, COOLDOWN }
    private State state = State.IDLE;
    private long lastEventTs = 0L;
    private int offFrames = 0;
>>>>>>> 490a47d (Calibración de los sensores)

    public HandGestureAnalyzer(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.mlExecutor = Executors.newSingleThreadExecutor(r -> new Thread(r, "MLExecutor"));
<<<<<<< HEAD
        this.commandDebounce = new Debounce(1200);
=======
        this.commandDebounce = new Debounce(DEBOUNCE_MS);
>>>>>>> 490a47d (Calibración de los sensores)
        // Using on-device pose detector (fast). Cambia a accurate agregando la dependencia correspondiente
        PoseDetectorOptions options = new PoseDetectorOptions.Builder()
                .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                .build();
        this.poseDetector = PoseDetection.getClient(options);
<<<<<<< HEAD
        this.raisedWindow = new ArrayDeque<>();
=======
        this.openPalmWindow = new ArrayDeque<>();
>>>>>>> 490a47d (Calibración de los sensores)
    }

    @Override
    @ExperimentalGetImage
    public void analyze(@NonNull ImageProxy image) {
        long start = System.nanoTime();
        Image mediaImage = image.getImage();
        if (mediaImage == null) {
            image.close();
            return;
        }
        int rotation = image.getImageInfo().getRotationDegrees();
        InputImage inputImage = InputImage.fromMediaImage(mediaImage, rotation);
        poseDetector.process(inputImage)
                .addOnSuccessListener(mlExecutor, pose -> {
                    handlePose(pose);
                    long end = System.nanoTime();
                    double ms = (end - start) / 1_000_000.0;
<<<<<<< HEAD
                    Log.d(TAG, String.format("Frame procesado en %.2f ms", ms));
=======
                    if (DEBUG_GESTURE) Log.d(TAG, String.format("Frame procesado en %.2f ms", ms));
>>>>>>> 490a47d (Calibración de los sensores)
                })
                .addOnFailureListener(mlExecutor, e -> Log.w(TAG, "Pose failure", e))
                .addOnCompleteListener(task -> image.close());
    }

    private void handlePose(Pose pose) {
<<<<<<< HEAD
        PoseLandmark rw = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST);
        PoseLandmark rs = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER);
        if (rw == null || rs == null) {
            enqueueRaised(false);
            return;
        }
        boolean raised = rw.getPosition().y < rs.getPosition().y; // wrist above shoulder
        enqueueRaised(raised);
        if (isRaisedStable() && commandDebounce.allow("PLAY_PAUSE")) {
            emitPlayPause();
        }
    }

    private void enqueueRaised(boolean raised) {
        if (raisedWindow.size() >= 5) raisedWindow.pollFirst();
        raisedWindow.addLast(raised);
    }

    private boolean isRaisedStable() {
        if (raisedWindow.size() < 3) return false;
        int trues = 0;
        for (boolean b : raisedWindow) if (b) trues++;
        return trues >= 3; // 3 of last 5 frames
    }

    private void emitPlayPause() {
        Log.d(TAG, "Emitir PLAY_PAUSE");
=======
        // Required landmarks for heuristic (using Pose as fallback): wrist + five finger landmarks
        PoseLandmark wrist = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST);
        PoseLandmark thumb = pose.getPoseLandmark(PoseLandmark.RIGHT_THUMB);
        PoseLandmark index = pose.getPoseLandmark(PoseLandmark.RIGHT_INDEX);
        PoseLandmark middle = pose.getPoseLandmark(PoseLandmark.RIGHT_MIDDLE);
        PoseLandmark ring = pose.getPoseLandmark(PoseLandmark.RIGHT_RING);
        PoseLandmark pinky = pose.getPoseLandmark(PoseLandmark.RIGHT_PINKY);
        PoseLandmark elbow = pose.getPoseLandmark(PoseLandmark.RIGHT_ELBOW);

        boolean hasMin = hasMinimumLandmarks(wrist, thumb, index, middle, ring, pinky);
        if (!hasMin) {
            enqueueOpenPalm(false);
            return;
        }

        // Compute palm width (index_mcp to pinky_mcp). Using index and pinky as stable proxies.
        float palmWidth = distance(index.getPosition(), pinky.getPosition());
        if (palmWidth <= 1e-3f) {
            enqueueOpenPalm(false);
            return;
        }

        // average tip distances -> since Pose may not provide separate tip/mcp for all fingers,
        // we use finger landmarks as proxies for tips and measure to wrist/palm center.
        PointF palmCenter = palmCenter(wrist, index, middle, ring, pinky);
        float avgTipDist = (distance(index.getPosition(), palmCenter)
                + distance(middle.getPosition(), palmCenter)
                + distance(ring.getPosition(), palmCenter)
                + distance(pinky.getPosition(), palmCenter)
                + distance(thumb.getPosition(), palmCenter)) / 5f;

        float palmOpenRatio = avgTipDist / palmWidth;

        // Thumb spread: thumb to index distance
        float thumbSpread = distance(thumb.getPosition(), index.getPosition()) / palmWidth;

        // Finger extension: use distance finger->wrist divided by palmWidth
        float idxExt = distance(index.getPosition(), wrist.getPosition()) / palmWidth;
        float midExt = distance(middle.getPosition(), wrist.getPosition()) / palmWidth;
        float ringExt = distance(ring.getPosition(), wrist.getPosition()) / palmWidth;
        float pinkyExt = distance(pinky.getPosition(), wrist.getPosition()) / palmWidth;
        float thumbExt = distance(thumb.getPosition(), wrist.getPosition()) / palmWidth;
        float avgFingerExt = (idxExt + midExt + ringExt + pinkyExt + thumbExt) / 5f;

        // ROI and elbow check
        android.graphics.RectF roi = handRoi(wrist, thumb, index, middle, ring, pinky);
        boolean elbowInside = false;
        if (elbow != null) {
            elbowInside = roi.contains(elbow.getPosition().x, elbow.getPosition().y);
        }
        float area = roi.width() * roi.height();
        float areaRatio = area / (palmWidth * palmWidth + 1e-6f);

        boolean palmOpen = (palmOpenRatio >= PALM_OPEN_RATIO)
                && (thumbSpread >= THUMB_SPREAD_RATIO)
                && (idxExt >= FINGER_EXT_RATIO) && (midExt >= FINGER_EXT_RATIO)
                && (ringExt >= FINGER_EXT_RATIO) && (pinkyExt >= FINGER_EXT_RATIO)
                && !elbowInside
                && (areaRatio >= MIN_AREA_RATIO && areaRatio <= MAX_AREA_RATIO);

        if (DEBUG_GESTURE && (frameCounter % 5 == 0 || palmOpen)) {
            Log.d(TAG, String.format("frame:%d palmOpenRatio=%.2f thumbSpread=%.2f avgExt=%.2f areaRatio=%.2f elbowInside=%b decision=%b",
                    frameCounter, palmOpenRatio, thumbSpread, avgFingerExt, areaRatio, elbowInside, palmOpen));
        }

        enqueueOpenPalm(palmOpen);
        frameCounter++;

        // K-of-N stability
        boolean kOfN = isOpenPalmStable();
        long nowMs = System.currentTimeMillis();

        // State transitions
        switch (state) {
            case IDLE:
                if (kOfN) {
                    // candidate detected, move to HAND_VALID
                    state = State.HAND_VALID;
                    if (DEBUG_GESTURE) Log.d(TAG, "State: IDLE -> HAND_VALID");
                }
                break;
            case HAND_VALID:
                if (!kOfN) {
                    // lost the gesture before emitting
                    state = State.IDLE;
                    if (DEBUG_GESTURE) Log.d(TAG, "State: HAND_VALID -> IDLE (lost gesture)");
                } else {
                    // stable and still valid: attempt emit if debounce allows
                    if (commandDebounce.allow("PLAY_PAUSE")) {
                        emitPlayPause();
                        state = State.COOLDOWN;
                        lastEventTs = nowMs;
                        offFrames = 0;
                        if (DEBUG_GESTURE) Log.d(TAG, "State: HAND_VALID -> COOLDOWN (emitted)");
                    }
                }
                break;
            case COOLDOWN:
                if (!kOfN) {
                    offFrames++;
                } else {
                    offFrames = 0; // still visible
                }
                // Re-arm only when cooldown elapsed AND palm has been absent for OFF_FRAMES_REQUIRED
                if (nowMs - lastEventTs >= COOLDOWN_MS && offFrames >= OFF_FRAMES_REQUIRED) {
                    state = State.IDLE;
                    if (DEBUG_GESTURE) Log.d(TAG, "State: COOLDOWN -> IDLE (re-armed)");
                }
                break;
        }

        // Debug decision log (only on state changes or periodic)
        boolean validNow = (state == State.HAND_VALID || state == State.COOLDOWN) && kOfN;
        debugLogDecision(validNow, palmOpenRatio, (idxExt + midExt + ringExt + pinkyExt) / 4f, thumbSpread, areaRatio, elbowInside);
    }

    // Helpers: temporal buffer
    private void enqueueOpenPalm(boolean open) {
        if (openPalmWindow.size() >= TEMPORAL_WINDOW_N) openPalmWindow.pollFirst();
        openPalmWindow.addLast(open);
    }

    private boolean isOpenPalmStable() {
        if (openPalmWindow.size() < TEMPORAL_REQUIRE_K) return false;
        int trues = 0;
        for (boolean b : openPalmWindow) if (b) trues++;
        return trues >= TEMPORAL_REQUIRE_K;
    }

    // Helper checks
    private boolean hasMinimumLandmarks(PoseLandmark wrist, PoseLandmark thumb, PoseLandmark index,
                                        PoseLandmark middle, PoseLandmark ring, PoseLandmark pinky) {
        if (wrist == null || thumb == null || index == null || middle == null || ring == null || pinky == null)
            return false;
        // No explicit visibility in PoseLandmark API in some versions; use presence as proxy.
        // If visibility/confidence available, could check landmark.getInFrameLikelihood() or similar.
        return true;
    }

    private PointF palmCenter(PoseLandmark wrist, PoseLandmark index, PoseLandmark middle, PoseLandmark ring, PoseLandmark pinky) {
        float cx = (wrist.getPosition().x + index.getPosition().x + middle.getPosition().x + ring.getPosition().x + pinky.getPosition().x) / 5f;
        float cy = (wrist.getPosition().y + index.getPosition().y + middle.getPosition().y + ring.getPosition().y + pinky.getPosition().y) / 5f;
        return new PointF(cx, cy);
    }

    private android.graphics.RectF handRoi(PoseLandmark... pts) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (PoseLandmark p : pts) {
            if (p == null) continue;
            float x = p.getPosition().x, y = p.getPosition().y;
            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;
        }
        if (minX == Float.MAX_VALUE) return new android.graphics.RectF(0,0,0,0);
        return new android.graphics.RectF(minX, minY, maxX, maxY);
    }

    private float distance(android.graphics.PointF a, android.graphics.PointF b) {
        float dx = a.x - b.x;
        float dy = a.y - b.y;
        return (float) Math.hypot(dx, dy);
    }

    private void emitPlayPause() {
        Log.d(TAG, "Emitir PLAY_PAUSE (open-palm)");
>>>>>>> 490a47d (Calibración de los sensores)
        Intent i = new Intent(GestureEvents.ACTION_GESTURE_COMMAND);
        i.putExtra(GestureEvents.EXTRA_COMMAND, GestureEvents.CMD_PLAY_PAUSE);
        i.setPackage(appContext.getPackageName());
        appContext.sendBroadcast(i);
    }
}


