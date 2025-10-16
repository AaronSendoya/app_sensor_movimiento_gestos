package com.example.motionremote.core;

import java.util.concurrent.ConcurrentHashMap;

public class Debounce {
    private final long minIntervalMs;
    private long lastGlobalTs;
    private final ConcurrentHashMap<String, Long> tagToLastTs;

    public Debounce(long minIntervalMs) {
        this.minIntervalMs = minIntervalMs;
        this.lastGlobalTs = 0L;
        this.tagToLastTs = new ConcurrentHashMap<>();
    }

    public boolean allow() {
        long now = System.currentTimeMillis();
        if (now - lastGlobalTs >= minIntervalMs) {
            lastGlobalTs = now;
            return true;
        }
        return false;
    }

    public boolean allow(String tag) {
        long now = System.currentTimeMillis();
        Long last = tagToLastTs.get(tag);
        if (last == null || now - last >= minIntervalMs) {
            tagToLastTs.put(tag, now);
            return true;
        }
        return false;
    }
}


