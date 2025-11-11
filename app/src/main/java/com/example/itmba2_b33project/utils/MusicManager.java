package com.example.itmba2_b33project.utils;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;

public class MusicManager {
    private static MediaPlayer mediaPlayer;

    public static void play(Context context, Uri uri, boolean loop) {
        stop(); // stop old one if exists
        mediaPlayer = MediaPlayer.create(context, uri);
        if (mediaPlayer != null) {
            mediaPlayer.setLooping(loop);
            mediaPlayer.start();
        }
    }

    public static void stop() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    public static boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }
}

