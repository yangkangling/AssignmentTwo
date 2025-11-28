package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private TextView tvScore, tvTimer;
    private ImageView[] moles = new ImageView[9];
    private int score = 0;
    private boolean isGameRunning = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    // Use this single Runnable to spawn moles
    private final Runnable showMoleRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isGameRunning) return;
            showRandomMole();
            handler.postDelayed(this, 1300); // One every 1.3 seconds
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        tvScore = findViewById(R.id.tv_score);
        tvTimer = findViewById(R.id.tv_timer);

        // 9 mole IDs
        moles[0] = findViewById(R.id.iv_mole_01);
        moles[1] = findViewById(R.id.iv_mole_02);
        moles[2] = findViewById(R.id.iv_mole_03);
        moles[3] = findViewById(R.id.iv_mole_04);
        moles[4] = findViewById(R.id.iv_mole_05);
        moles[5] = findViewById(R.id.iv_mole_06);
        moles[6] = findViewById(R.id.iv_mole_07);
        moles[7] = findViewById(R.id.iv_mole_08);
        moles[8] = findViewById(R.id.iv_mole_09);

        // Click gopher
        for (int i = 0; i < 9; i++) {
            int index = i;
            moles[i].setOnClickListener(v -> hitMole(index));
        }

        startGame();
    }

    private void startGame() {
        score = 0;
        tvScore.setText("Score: 0");
        isGameRunning = true;

        // 30-second countdown
        new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimer.setText("Timer: " + millisUntilFinished / 1000);
            }

            @Override
            public void onFinish() {
                tvTimer.setText("Timer: 0");
                endGame();
            }
        }.start();

        handler.post(showMoleRunnable); // Wobbles start to appear
    }

    private void showRandomMole() {
        for (ImageView mole : moles) {
            mole.setImageResource(R.drawable.img_without_mole);
            mole.setTag("empty");
        }
        int pos = random.nextInt(9);
        moles[pos].setImageResource(R.drawable.img_with_mole);
        moles[pos].setTag("up");
    }

    private void hitMole(int pos) {
        if ("up".equals(moles[pos].getTag())) {
            score++;
            tvScore.setText("Score: " + score);
            moles[pos].setImageResource(R.drawable.img_without_mole);
            moles[pos].setTag("empty");
        }
    }

    private void endGame() {
        isGameRunning = false;
        handler.removeCallbacks(showMoleRunnable); // Eliminate the gophers task

        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putExtra("SCORE", score);
        startActivity(intent);
        finish();
    }

    @SuppressLint("DeprecatedApi")
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(showMoleRunnable);
        super.onDestroy();
    }
}
