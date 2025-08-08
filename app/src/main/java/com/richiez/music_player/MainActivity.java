package com.richiez.music_player;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.Random;

public class MainActivity extends AppCompatActivity {
    private ImageView bgImage;
    private ImageButton btnPlayPause;
    private ImageButton btnPrevious;
    private ImageButton btnNext;
    private ImageButton btnStop;

    private MediaPlayer mediaPlayer;
    private boolean isPlaying = true;
    private final String[] categories = {"lofi", "jazz"};
    private int currentCategory = -1;
    private int currentSongIndex = -1;
    private final int[] lofiSongs = {R.raw.lofi1, R.raw.lofi2};
    private final int[] jazzSongs = {R.raw.jazz1, R.raw.jazz2};

    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    private FusedLocationProviderClient fusedLocationClient;
    private Location lastLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bgImage = findViewById(R.id.bgImage);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnStop = findViewById(R.id.btnStop);

        startRandomSong();

        btnPlayPause.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    btnPlayPause.setImageResource(R.drawable.baseline_play_circle_24);
                    isPlaying = false;
                } else {
                    mediaPlayer.start();
                    btnPlayPause.setImageResource(R.drawable.baseline_pause_circle_24);
                    isPlaying = true;
                }
            }
        });

        btnNext.setOnClickListener(v -> {
            nextSong();
        });

        btnPrevious.setOnClickListener(v -> {
            previousSong();
        });

        btnStop.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                prepareMediaPlayer();
                btnPlayPause.setImageResource(R.drawable.baseline_play_circle_24);
                isPlaying = false;
            }
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
        } else {
            startLocationUpdates();
        }
    }

    private void startRandomSong() {
        Random random = new Random();
        currentCategory = random.nextInt(categories.length);

        if (currentCategory == 0) {
            currentSongIndex = random.nextInt(lofiSongs.length);
        } else {
            currentSongIndex = random.nextInt(jazzSongs.length);
        }

        startSong(currentCategory, currentSongIndex);
    }

    private void startSong(int category, int songIndex) {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }

        int songRes = (category == 0) ? lofiSongs[songIndex] : jazzSongs[songIndex];
        mediaPlayer = MediaPlayer.create(this, songRes);
        mediaPlayer.setLooping(true);
        mediaPlayer.start();

        isPlaying = true;

        updateBackground(category);
    }

    private void updateBackground(int category) {
        int bgRes = (category == 0) ? R.drawable.lofi_bg : R.drawable.jazz_bg;
        bgImage.setImageResource(bgRes);
    }
    private void nextSong() {
        if (currentCategory == 0) {
            currentSongIndex = (currentSongIndex + 1) % lofiSongs.length;
        } else {
            currentSongIndex = (currentSongIndex + 1) % jazzSongs.length;
        }
        startSong(currentCategory, currentSongIndex);
        btnPlayPause.setImageResource(R.drawable.baseline_pause_circle_24);
        isPlaying = true;
    }

    private void previousSong() {
        if (currentCategory == 0) {
            currentSongIndex = (currentSongIndex - 1 + lofiSongs.length) % lofiSongs.length;
        } else {
            currentSongIndex = (currentSongIndex - 1 + jazzSongs.length) % jazzSongs.length;
        }
        startSong(currentCategory, currentSongIndex);
        btnPlayPause.setImageResource(R.drawable.baseline_pause_circle_24);
        isPlaying = true;
    }

    private void prepareMediaPlayer() {
        int songRes = (currentCategory == 0) ? lofiSongs[currentSongIndex] : jazzSongs[currentSongIndex];
        mediaPlayer = MediaPlayer.create(this, songRes);
        mediaPlayer.setLooping(true);
    }

    @Override
    protected void onDestroy() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        super.onDestroy();
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    private void startLocationUpdates() {
        LocationRequest request = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 10000L
        ).setMinUpdateIntervalMillis(5000L).build();

        fusedLocationClient.requestLocationUpdates(request, new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) return;

                Location newLocation = locationResult.getLastLocation();
                if (lastLocation == null) {
                    lastLocation = newLocation;
                } else {
                    float distance = lastLocation.distanceTo(newLocation);
                    if (distance > 5) {
                        lastLocation = newLocation;
                        onSignificantLocationChange();
                    }
                }
            }
        }, getMainLooper());
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }
    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void onSignificantLocationChange() {
        Toast.makeText(this, "Location changed > 5 meters, switching category", Toast.LENGTH_SHORT).show();
        switchCategoryBasedOnConditions();
    }

    private void switchCategoryBasedOnConditions() {
        int newCategory = (currentCategory == 0) ? 1 : 0;

        Random random = new Random();
        currentSongIndex = (newCategory == 0)
                ? random.nextInt(lofiSongs.length)
                : random.nextInt(jazzSongs.length);

        startSong(newCategory, currentSongIndex);
        currentCategory = newCategory;

        btnPlayPause.setImageResource(R.drawable.baseline_pause_circle_24);
        isPlaying = true;
    }
}