package com.example.motionremote.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.motionremote.core.GestureEvents;
import com.example.motionremote.core.MiniPlayer;

public class GestureCommandReceiver extends BroadcastReceiver {
    public interface UiUpdater {
        void onPlayerStateChanged(boolean isPlaying, String lastEventText);
        void onNextChanged(int trackIndex, String lastEventText);
        void onPrevChanged(int trackIndex, String lastEventText);
    }

    private final MiniPlayer miniPlayer;
    private final UiUpdater uiUpdater;

    public GestureCommandReceiver(@NonNull MiniPlayer miniPlayer, @NonNull UiUpdater uiUpdater) {
        this.miniPlayer = miniPlayer;
        this.uiUpdater = uiUpdater;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        final String action = intent.getAction();
        if (GestureEvents.ACTION_GESTURE_COMMAND.equals(action)) {
            String cmd = intent.getStringExtra(GestureEvents.EXTRA_COMMAND);
            Log.d("GestureCmdReceiver", "Recibido comando: " + cmd);
            long ts = System.currentTimeMillis();
            if (GestureEvents.CMD_PLAY_PAUSE.equals(cmd)) {
                boolean isPlaying = miniPlayer.togglePlayPause();
                String text = "PLAY_PAUSE @" + ts;
                Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
                uiUpdater.onPlayerStateChanged(isPlaying, text);
            } else if (GestureEvents.CMD_NEXT.equals(cmd)) {
                int idx = miniPlayer.next();
                String text = "NEXT -> pista #" + idx + " @" + ts;
                Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
                uiUpdater.onNextChanged(idx, text);
            } else if (GestureEvents.CMD_PREV.equals(cmd)) {
                int idx = miniPlayer.prev();
                String text = "PREV -> pista #" + idx + " @" + ts;
                Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
                uiUpdater.onPrevChanged(idx, text);
            }
        }
    }
}


