package com.example.memorygame3x3;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageButton; // IMPORTANT: Using ImageButton, not Button
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    GridLayout gridLayout;
    TextView tvScore;

    // CHANGED: We use ImageButton[] because standard Buttons don't handle PNG scaling well
    ImageButton[] buttons = new ImageButton[9];

    ArrayList<Integer> cards;

    // Game variables
    int firstCardIndex = -1;
    boolean isBusy = false;
    int matchesFound = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridLayout = findViewById(R.id.gridLayout);
        tvScore = findViewById(R.id.tvScore);

        setupGame();
    }

    void setupGame() {
        matchesFound = 0;
        firstCardIndex = -1;
        isBusy = false;
        tvScore.setText("Pairs: 0/4");
        gridLayout.removeAllViews();

        cards = new ArrayList<>();

        // ensure these match your filenames in res/drawable exactly!
        cards.add(R.drawable.apple);    cards.add(R.drawable.apple);
        cards.add(R.drawable.banana);   cards.add(R.drawable.banana);
        cards.add(R.drawable.cherries); cards.add(R.drawable.cherries);
        cards.add(R.drawable.orange);   cards.add(R.drawable.orange);

        Collections.shuffle(cards);

        // Add RESET button code at index 4 (The Middle)
        cards.add(4, -999);

        // 1. GET SCREEN WIDTH
        int screenWidth = getResources().getDisplayMetrics().widthPixels;

        // 2. CALCULATE BUTTON SIZE (Screen width / 3 columns)
        // Subtracting 40 to account for margins
        int buttonWidth = (screenWidth - 40) / 3;

        for (int i = 0; i < 9; i++) {
            ImageButton button = new ImageButton(this);

            // 3. APPLY SIZE & MARGINS
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = buttonWidth;
            params.height = buttonWidth; // Keep it square
            params.setMargins(5, 5, 5, 5);
            button.setLayoutParams(params);

            // 4. MAKE ICON SMALLER INSIDE THE BUTTON
            button.setPadding(20, 20, 20, 20);
            button.setScaleType(ImageView.ScaleType.FIT_CENTER);

            if (i == 4) {
                // --- RESET BUTTON ---
                button.setBackgroundColor(0x00000000); // Orange
                button.setImageResource(R.drawable.restart); // This uses your new image
                button.setOnClickListener(v -> setupGame());
            } else {
                // --- GAME CARD ---
                button.setBackgroundColor(0xFFEEEEEE); // Light Grey
                button.setImageResource(R.drawable.back); // Show back

                final int finalIndex = i;
                button.setOnClickListener(v -> onCardClick(button, finalIndex));
            }

            buttons[i] = button;
            gridLayout.addView(button);
        }
    }

    // CHANGED: Input is now ImageButton
    void onCardClick(ImageButton clickedButton, int index) {

        // CHANGED: Use getTag() instead of getText()
        if (isBusy || "OPEN".equals(clickedButton.getTag())) return;

        // 1. REVEAL THE IMAGE
        clickedButton.setImageResource(cards.get(index));
        clickedButton.setTag("OPEN"); // Mark as open

        if (firstCardIndex == -1) {
            // First card flipped
            firstCardIndex = index;
        } else {
            // Second card flipped
            isBusy = true;

            // Check for Match
            if (cards.get(firstCardIndex).equals(cards.get(index))) {
                // MATCH!
                matchesFound++;
                tvScore.setText("Pairs found: " + matchesFound + "/4");
                firstCardIndex = -1;
                isBusy = false;

                if (matchesFound == 4) {
                    Toast.makeText(this, "YOU WIN!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // NO MATCH - Flip back after 1 second
                new Handler().postDelayed(() -> {
                    // Reset First Card
                    buttons[firstCardIndex].setImageResource(R.drawable.back);
                    buttons[firstCardIndex].setTag(null); // Reset tag

                    // Reset Current Card
                    clickedButton.setImageResource(R.drawable.back);
                    clickedButton.setTag(null); // Reset tag

                    firstCardIndex = -1;
                    isBusy = false;
                }, 1000);
            }
        }
    }
}