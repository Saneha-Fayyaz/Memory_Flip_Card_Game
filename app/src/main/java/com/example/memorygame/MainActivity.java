package com.example.memorygame;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private GridLayout gridLayout;
    private TextView tvMoves;
    private Button btnRestart;

    private int moves = 0;
    private int pairsMatched = 0;
    private boolean isBusy = false; // Prevents clicking while animating

    private TextView firstSelectedCard = null;
    private TextView secondSelectedCard = null;

    // 8 pairs of Emojis for a 4x4 grid
    private final String[] emojis = {"🍎", "🍌", "🍉", "🍇", "🍓", "🍒", "🍍", "🥝"};
    private List<String> cardValues = new ArrayList<>();
    private List<TextView> allCards = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridLayout = findViewById(R.id.gridLayout);
        tvMoves = findViewById(R.id.tvMoves);
        btnRestart = findViewById(R.id.btnRestart);

        btnRestart.setOnClickListener(v -> setupGame());

        setupGame();
    }

    private void setupGame() {
        moves = 0;
        pairsMatched = 0;
        isBusy = false;
        firstSelectedCard = null;
        secondSelectedCard = null;
        updateMovesText();

        cardValues.clear();
        for (String emoji : emojis) {
            cardValues.add(emoji);
            cardValues.add(emoji); // Add pairs
        }
        Collections.shuffle(cardValues); // Randomize board

        createGrid();
    }

    private void createGrid() {
        gridLayout.removeAllViews();
        allCards.clear();

        int size = cardValues.size();
        for (int i = 0; i < size; i++) {
            TextView card = new TextView(this);

            // Set layout parameters so cards stretch equally
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);
            card.setLayoutParams(params);

            card.setBackgroundResource(R.drawable.card_back);
            card.setGravity(Gravity.CENTER);
            card.setTextSize(40f);
            card.setTag(cardValues.get(i)); // Store the emoji secretly in the tag

            int finalI = i;
            card.setOnClickListener(v -> onCardClicked(card, finalI));

            gridLayout.addView(card);
            allCards.add(card);
        }
    }

    private void onCardClicked(TextView card, int index) {
        // Ignore clicks if busy, already matched, or already flipped up
        if (isBusy || card.getText().toString().equals(card.getTag().toString())
                || card == firstSelectedCard) {
            return;
        }

        flipCard(card, card.getTag().toString(), true);

        if (firstSelectedCard == null) {
            firstSelectedCard = card;
        } else {
            secondSelectedCard = card;
            moves++;
            updateMovesText();
            checkMatch();
        }
    }

    private void checkMatch() {
        if (firstSelectedCard.getTag().equals(secondSelectedCard.getTag())) {
            // Match found!
            pairsMatched++;
            firstSelectedCard.setBackgroundResource(R.drawable.card_matched);
            secondSelectedCard.setBackgroundResource(R.drawable.card_matched);

            firstSelectedCard = null;
            secondSelectedCard = null;

            if (pairsMatched == emojis.length) {
                showWinDialog();
            }
        } else {
            // No match, flip them back after a short delay
            isBusy = true;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                flipCard(firstSelectedCard, "", false);
                flipCard(secondSelectedCard, "", false);
                firstSelectedCard = null;
                secondSelectedCard = null;
                isBusy = false;
            }, 1000); // 1 second delay
        }
    }

    private void flipCard(final TextView card, final String textToShow, boolean faceUp) {
        // Smooth 3D flip animation
        ObjectAnimator flipOut = ObjectAnimator.ofFloat(card, "rotationY", 0f, 90f);
        flipOut.setDuration(150);
        ObjectAnimator flipIn = ObjectAnimator.ofFloat(card, "rotationY", -90f, 0f);
        flipIn.setDuration(150);

        flipOut.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (faceUp) {
                    card.setText(textToShow);
                    card.setBackgroundResource(R.drawable.card_front);
                } else {
                    card.setText("");
                    card.setBackgroundResource(R.drawable.card_back);
                }
                flipIn.start();
            }
        });
        flipOut.start();
    }

    private void updateMovesText() {
        tvMoves.setText("Moves: " + moves);
    }

    private void showWinDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Congratulations!")
                .setMessage("You completed the game in " + moves + " moves.")
                .setPositiveButton("Play Again", (dialog, which) -> setupGame())
                .setCancelable(false)
                .show();
    }
}