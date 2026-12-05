package com.example.messenger;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class LoadedUserDataActivity extends AppCompatActivity {

    MediaPlayer mPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);
        Init();
    }

    private void Init() {
        // создаём плеер с файлом из res/raw
        mPlayer = MediaPlayer.create(this, R.raw.noise);
        if (mPlayer != null) {
            // устанавливаем громкость (от 0 до 1)
            mPlayer.setVolume(0.2f, 0.2f);
            // зацикливаем
            mPlayer.setLooping(true);
            mPlayer.start();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        // возвращаемся в приложение: продолжаем играть
        if (mPlayer != null && !mPlayer.isPlaying()) {
            mPlayer.start();
        }
        // через 3 секунды переходим к списку контактов
        handler.postDelayed(() -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }, 3000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // сворачиваем приложение: ставим на паузу
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.pause();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // если экран свернули, отменяем переход
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // окно закрыто: освобождаем плеер
        if (mPlayer != null) {
            mPlayer.release();
            mPlayer = null;
        }
    }
}