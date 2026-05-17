package com.example.volumelock;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private Button lockButton;
    private TextView volumeText;
    private TextView statusText;
    private AudioManager audioManager;
    private boolean isLocked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lockButton = findViewById(R.id.lock_button);
        volumeText = findViewById(R.id.volume_text);
        statusText = findViewById(R.id.status_text);
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);

        updateVolumeDisplay();

        lockButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isLocked) {
                    // 解锁音量
                    stopService(new Intent(MainActivity.this, VolumeLockService.class));
                    isLocked = false;
                    lockButton.setText(R.string.lock_volume);
                    statusText.setText(R.string.volume_unlocked);
                    Toast.makeText(MainActivity.this, R.string.service_stopped, Toast.LENGTH_SHORT).show();
                } else {
                    // 锁定音量
                    int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                    Intent intent = new Intent(MainActivity.this, VolumeLockService.class);
                    intent.putExtra("lockVolume", currentVolume);
                    startService(intent);
                    isLocked = true;
                    lockButton.setText(R.string.unlock_volume);
                    statusText.setText(R.string.volume_locked);
                    Toast.makeText(MainActivity.this, R.string.service_started, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateVolumeDisplay();
    }

    private void updateVolumeDisplay() {
        int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        volumeText.setText(getString(R.string.current_volume, currentVolume));
    }
}