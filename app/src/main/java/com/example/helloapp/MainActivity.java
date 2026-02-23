package com.example.helloapp;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.card.MaterialCardView;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private EditText etMin, etMax, etGuess;
    private Button btnStart, btnGuess, btnReset;
    private TextView tvInstructions, tvHint, tvTitle, tvTries;
    private ImageView ivGameIcon;
    private MaterialCardView rangeCard, gameCard;

    private int targetNumber;
    private int minRange, maxRange;
    private int triesCount = 0;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        ivGameIcon = findViewById(R.id.ivGameIcon);
        tvTitle = findViewById(R.id.tvTitle);
        etMin = findViewById(R.id.etMin);
        etMax = findViewById(R.id.etMax);
        etGuess = findViewById(R.id.etGuess);
        btnStart = findViewById(R.id.btnStart);
        btnGuess = findViewById(R.id.btnGuess);
        btnReset = findViewById(R.id.btnReset);
        tvInstructions = findViewById(R.id.tvInstructions);
        tvHint = findViewById(R.id.tvHint);
        tvTries = findViewById(R.id.tvTries);
        rangeCard = findViewById(R.id.rangeCard);
        gameCard = findViewById(R.id.gameCard);

        btnStart.setOnClickListener(v -> startGame());
        btnGuess.setOnClickListener(v -> checkGuess());
        btnReset.setOnClickListener(v -> resetGame());

        // Entrance animations
        tvTitle.setAlpha(0f);
        tvTitle.setTranslationY(-50f);
        tvTitle.animate().alpha(1f).translationY(0f).setDuration(1000).start();
        
        ivGameIcon.setAlpha(0f);
        ivGameIcon.setScaleX(0.5f);
        ivGameIcon.setScaleY(0.5f);
        ivGameIcon.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(800).setStartDelay(200).start();
    }

    private void startGame() {
        String minStr = etMin.getText().toString().trim();
        String maxStr = etMax.getText().toString().trim();

        if (minStr.isEmpty() || maxStr.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            minRange = Integer.parseInt(minStr);
            maxRange = Integer.parseInt(maxStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        if (minRange >= maxRange) {
            Toast.makeText(this, getString(R.string.error_range), Toast.LENGTH_SHORT).show();
            return;
        }

        targetNumber = random.nextInt(maxRange - minRange + 1) + minRange;
        triesCount = 0;
        updateTriesDisplay();
        
        tvInstructions.setText(getString(R.string.guess_instruction, minRange, maxRange));
        
        // Transition animations
        rangeCard.animate().alpha(0f).translationX(-100f).setDuration(400).withEndAction(() -> {
            rangeCard.setVisibility(View.GONE);
            gameCard.setVisibility(View.VISIBLE);
            gameCard.setAlpha(0f);
            gameCard.setTranslationX(100f);
            gameCard.animate().alpha(1f).translationX(0f).setDuration(500).start();
        }).start();

        ivGameIcon.animate().rotationBy(360).setDuration(600).start();
        
        tvHint.setText("");
        etGuess.setText("");
    }

    private void checkGuess() {
        String guessStr = etGuess.getText().toString().trim();
        if (guessStr.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_guess), Toast.LENGTH_SHORT).show();
            return;
        }

        int guess;
        try {
            guess = Integer.parseInt(guessStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        triesCount++;
        updateTriesDisplay();

        if (guess < targetNumber) {
            tvHint.setText(getString(R.string.too_low));
            tvHint.setTextColor(ContextCompat.getColor(this, R.color.secondary));
            animateHintShake();
        } else if (guess > targetNumber) {
            tvHint.setText(getString(R.string.too_high));
            tvHint.setTextColor(ContextCompat.getColor(this, R.color.primary));
            animateHintShake();
        } else {
            tvHint.setText(getString(R.string.correct, triesCount));
            tvHint.setTextColor(ContextCompat.getColor(this, R.color.success));
            btnGuess.setEnabled(false);
            etGuess.setEnabled(false);
            
            // Victory animation
            tvHint.animate().scaleX(1.2f).scaleY(1.2f).setDuration(500).withEndAction(() -> {
                tvHint.animate().scaleX(1.0f).scaleY(1.0f).setDuration(500);
            });
            
            ivGameIcon.animate().scaleX(1.4f).scaleY(1.4f).rotationBy(360).setDuration(1000).start();
        }
        etGuess.setText("");
    }

    private void updateTriesDisplay() {
        tvTries.setText(getString(R.string.tries_count, triesCount));
        tvTries.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction(() -> {
            tvTries.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100);
        });
    }

    private void animateHintShake() {
        tvHint.setAlpha(0f);
        tvHint.animate().alpha(1f).translationYBy(-20f).setDuration(200).withEndAction(() -> {
            tvHint.animate().translationYBy(20f).setDuration(200);
        }).start();
    }

    private void resetGame() {
        gameCard.animate().alpha(0f).translationX(100f).setDuration(400).withEndAction(() -> {
            gameCard.setVisibility(View.GONE);
            rangeCard.setVisibility(View.VISIBLE);
            rangeCard.setAlpha(0f);
            rangeCard.setTranslationX(-100f);
            rangeCard.animate().alpha(1f).translationX(0f).setDuration(500).start();
        }).start();
        
        btnGuess.setEnabled(true);
        etGuess.setEnabled(true);
        etGuess.setText("");
        tvHint.setText("");
        tvHint.setScaleX(1.0f);
        tvHint.setScaleY(1.0f);
        ivGameIcon.animate().rotationBy(-360).scaleX(1f).scaleY(1f).setDuration(600).start();
    }
}
