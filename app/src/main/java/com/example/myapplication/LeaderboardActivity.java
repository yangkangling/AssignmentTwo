package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class LeaderboardActivity extends AppCompatActivity {
    // Avatar color resources
    private final int[] avatarColors = {
            R.drawable.img_grey_mole,
            R.drawable.img_blue_mole,
            R.drawable.img_orange_mole,
            R.drawable.img_green_mole,
            R.drawable.img_purple_mole,
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        // A back arrow will automatically appear in the top left corner.
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Leaderboard");
        }

        loadAndShowLeaderboard();   // Read and display the real leaderboard
    }

    private void loadAndShowLeaderboard() {
        SharedPreferences sp = getSharedPreferences("Leaderboard", MODE_PRIVATE);
        Map<String, ?> allEntries = sp.getAll();

        // Convert all players into objects and sort them.
        List<Player> players = new ArrayList<>();
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            String[] parts = entry.getValue().toString().split("\\|"); // Format: Name|Score|Color Index
            if (parts.length == 3) {
                players.add(new Player(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
            }
        }
        Collections.sort(players, (a, b) -> b.score - a.score); // descending order

        // show top 5
        for (int i = 0; i < 5; i++) {
            int nameId = getResources().getIdentifier("tv_leaderboard_name" + (i + 1), "id", getPackageName());
            int scoreId = getResources().getIdentifier("tv_leaderboard_score" + (i + 1), "id", getPackageName());
            int avatarId = getResources().getIdentifier("iv_leaderboard_avatar" + (i + 1), "id", getPackageName());

            TextView tvName = findViewById(nameId);
            TextView tvScore = findViewById(scoreId);
            ImageView ivAvatar = findViewById(avatarId);

            if (i < players.size()) {
                Player p = players.get(i);
                tvName.setText(p.name);
                tvScore.setText(String.valueOf(p.score));
                ivAvatar.setBackgroundResource(avatarColors[p.colorIndex % avatarColors.length]);
            } else {
                // if there is no data, display "—"
                tvName.setText("——");
                tvScore.setText("——");
                ivAvatar.setBackgroundResource(R.drawable.img_grey_mole);
            }
        }
    }

    // Internal class: Player
    private static class Player {
        String name;
        int score;
        int colorIndex;

        Player(String name, int score, int colorIndex) {
            this.name = name;
            this.score = score;
            this.colorIndex = colorIndex;
        }
    }

    // Both the back button and the top arrow return to the main screen.
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}