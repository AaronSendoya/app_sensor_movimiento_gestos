package com.example.motionremote.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import com.example.motionremote.core.GestureEvents;

public class MotionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (GestureEvents.ACTION_MOTION_EVENT.equals(action)) {
            String type = intent.getStringExtra(GestureEvents.EXTRA_MOTION_TYPE);
            String msg = "Motion event: " + type;
            Log.d("MotionReceiver", msg);
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        }
    }
}


