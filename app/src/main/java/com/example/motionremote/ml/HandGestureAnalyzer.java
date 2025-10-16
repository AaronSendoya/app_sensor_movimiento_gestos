package com.example.motionremote.ml;

import android.content.Context;
import android.content.Intent;
import android.media.Image;
import android.util.Log;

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
    private final ArrayDeque<Boolean> raisedWindow;

    public HandGestureAnalyzer(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.mlExecutor = Executors.newSingleThreadExecutor(r -> new Thread(r, "MLExecutor"));
        this.commandDebounce = new Debounce(1200);
        // Using on-device pose detector (fast). Cambia a accurate agregando la dependencia correspondiente
        PoseDetectorOptions options = new PoseDetectorOptions.Builder()
                .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                .build();
        this.poseDetector = PoseDetection.getClient(options);
        this.raisedWindow = new ArrayDeque<>();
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
                    Log.d(TAG, String.format("Frame procesado en %.2f ms", ms));
                })
                .addOnFailureListener(mlExecutor, e -> Log.w(TAG, "Pose failure", e))
                .addOnCompleteListener(task -> image.close());
    }

    private void handlePose(Pose pose) {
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
        Intent i = new Intent(GestureEvents.ACTION_GESTURE_COMMAND);
        i.putExtra(GestureEvents.EXTRA_COMMAND, GestureEvents.CMD_PLAY_PAUSE);
        i.setPackage(appContext.getPackageName());
        appContext.sendBroadcast(i);
    }
}


