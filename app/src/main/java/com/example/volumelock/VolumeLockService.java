package com.example.volumelock;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

public class VolumeLockService extends Service {

    private static final String CHANNEL_ID = "VolumeLockServiceChannel";
    private AudioManager audioManager;
    private int lockVolume;
    private Handler handler;
    private Runnable volumeCheckRunnable;

    @Override
    public void onCreate() {
        super.onCreate();
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        handler = new Handler(Looper.getMainLooper());
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra("lockVolume")) {
            lockVolume = intent.getIntExtra("lockVolume", audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
            Log.d("VolumeLockService", "Volume locked at: " + lockVolume);
        }

        // 启动前台服务
        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Volume Lock")
                .setContentText("Volume is locked at " + lockVolume)
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .build();
        startForeground(1, notification);

        // 开始定期检查音量
        startVolumeCheck();

        return START_STICKY;
    }

    private void startVolumeCheck() {
        volumeCheckRunnable = new Runnable() {
            @Override
            public void run() {
                checkAndRestoreVolume();
                handler.postDelayed(this, 200); // 每200毫秒检查一次，更快恢复音量
            }
        };
        handler.post(volumeCheckRunnable);
    }

    private void checkAndRestoreVolume() {
        int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        if (currentVolume != lockVolume) {
            Log.d("VolumeLockService", "Volume changed to: " + currentVolume + ", restoring to: " + lockVolume);
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, lockVolume, 0);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Volume Lock Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (handler != null && volumeCheckRunnable != null) {
            handler.removeCallbacks(volumeCheckRunnable);
        }
        Log.d("VolumeLockService", "Service destroyed");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}