package com.jubraz.mintmergeclock;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockActivity extends AppCompatActivity {

    private TextView tvHour;
    private TextView tvMinute;
    private TextView tvDate;
    private MergeableColonView mergeableColon;

    private final Handler timeHandler = new Handler(Looper.getMainLooper());
    private final Runnable timeRunnable = new Runnable() {
        @Override
        public void run() {
            updateClockAndDate();
            long now = System.currentTimeMillis();
            long delay = 1000L - (now % 1000L);
            timeHandler.postDelayed(this, Math.max(250L, delay));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureWindowFlags();
        setContentView(R.layout.activity_clock);

        tvHour = findViewById(R.id.tv_hour);
        tvMinute = findViewById(R.id.tv_minute);
        tvDate = findViewById(R.id.tv_date);
        mergeableColon = findViewById(R.id.mergeable_colon);

        applyFontStyle();
        applyResponsiveSizing();
        setupColonMergeAction();
        updateClockAndDate();
    }

    private void configureWindowFlags() {
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }

        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    private void applyFontStyle() {
        Typeface roundedFont = null;
        try {
            roundedFont = ResourcesCompat.getFont(this, R.font.rounded_clock_font);
        } catch (Exception ignored) {
        }

        if (roundedFont == null) {
            roundedFont = Typeface.create("sans-serif-rounded", Typeface.BOLD);
        }

        tvHour.setTypeface(roundedFont, Typeface.BOLD);
        tvMinute.setTypeface(roundedFont, Typeface.BOLD);
        tvDate.setTypeface(roundedFont, Typeface.BOLD);
    }

    private void applyResponsiveSizing() {
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int screenHeightPx = metrics.heightPixels;
        float targetTimeHeightPx = screenHeightPx * 0.56f;
        float scaledSp = targetTimeHeightPx / metrics.scaledDensity;
        float clampedSp = Math.max(90f, Math.min(scaledSp, 220f));

        tvHour.setTextSize(TypedValue.COMPLEX_UNIT_SP, clampedSp);
        tvMinute.setTextSize(TypedValue.COMPLEX_UNIT_SP, clampedSp);

        float dateSp = Math.max(18f, Math.min(clampedSp * 0.14f, 26f));
        tvDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, dateSp);
    }

    private void setupColonMergeAction() {
        mergeableColon.setOnDotsMergedListener(this::onUnlockAlgorithmPassed);
    }

    private void onUnlockAlgorithmPassed() {
        KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        boolean isLocked = km != null && km.isKeyguardLocked();

        if (isLocked) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                km.requestDismissKeyguard(this, new KeyguardManager.KeyguardDismissCallback() {
                    @Override
                    public void onDismissSucceeded() {
                        goToMainScreen();
                    }
                });
            } else {
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
                finish();
            }
        } else {
            goToMainScreen();
        }
    }

    private void goToMainScreen() {
        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
        homeIntent.addCategory(Intent.CATEGORY_HOME);
        homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(homeIntent);
        finish();
    }

    private void updateClockAndDate() {
        Date now = new Date();
        SimpleDateFormat hourFormat = new SimpleDateFormat("hh", Locale.getDefault());
        SimpleDateFormat minuteFormat = new SimpleDateFormat("mm", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());

        tvHour.setText(hourFormat.format(now));
        tvMinute.setText(minuteFormat.format(now));
        tvDate.setText(dateFormat.format(now));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mergeableColon != null) {
            mergeableColon.resetState();
        }
        timeHandler.removeCallbacks(timeRunnable);
        timeHandler.post(timeRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        timeHandler.removeCallbacks(timeRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timeHandler.removeCallbacks(timeRunnable);
    }
}
