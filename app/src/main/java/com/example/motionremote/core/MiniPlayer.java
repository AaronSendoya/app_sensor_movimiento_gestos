package com.example.motionremote.core;

public class MiniPlayer {
    private boolean isPlaying;
    private int currentTrackIndex;

    public MiniPlayer() {
        this.isPlaying = false;
        this.currentTrackIndex = 1;
    }

    public synchronized boolean togglePlayPause() {
        isPlaying = !isPlaying;
        return isPlaying;
    }

    public synchronized int next() {
        currentTrackIndex += 1;
        return currentTrackIndex;
    }

    public synchronized int prev() {
        if (currentTrackIndex > 1) currentTrackIndex -= 1;
        return currentTrackIndex;
    }

    public synchronized boolean isPlaying() {
        return isPlaying;
    }

    public synchronized int getCurrentTrackIndex() {
        return currentTrackIndex;
    }
}


