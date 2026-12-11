package com.jubraz.mintmergeclock;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockActivity extends AppCompatActivity {

    private MergeableColonView mergeableColon;
    private TextView timeText;
    private TextView dateText;
    private Typeface roundedFont;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM", Locale.getDefault());

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        roundedFont = Typeface.create("sans-serif-rounded", Typeface.BOLD);
        if (roundedFont == null) {
            roundedFont = Typeface.DEFAULT_BOLD;
        }

        timeText = findViewById(getResources().getIdentifier("timeText", "id", getPackageName()));
        dateText = findViewById(getResources().getIdentifier("dateText", "id", getPackageName()));

        int colonId = getResources().getIdentifier("mergeableColon", "id", getPackageName());
        View foundColon = colonId != 0 ? findViewById(colonId) : null;
        if (foundColon instanceof MergeableColonView) {
            mergeableColon = (MergeableColonView) foundColon;
        } else {
            mergeableColon = new MergeableColonView(this);
        }

        if (timeText != null) {
            timeText.setTypeface(roundedFont);
        }
        if (dateText != null) {
            dateText.setTypeface(roundedFont);
        }

        updateClock();
    }

    private void updateClock() {
        Date now = new Date();
        if (timeText != null) {
            timeText.setText(timeFormat.format(now));
        }
        if (dateText != null) {
            dateText.setText(dateFormat.format(now));
        }
        if (mergeableColon != null) {
            mergeableColon.togglePulse();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(clockRunnable);
        handler.post(clockRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockRunnable);
    }

    public static class MergeableColonView extends View {
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean visibleDot = true;

        public MergeableColonView(android.content.Context context) {
            super(context);
            init();
        }

        public MergeableColonView(android.content.Context context, AttributeSet attrs) {
            super(context, attrs);
            init();
        }

        public MergeableColonView(android.content.Context context, AttributeSet attrs, int defStyleAttr) {
            super(context, attrs, defStyleAttr);
            init();
        }

        private void init() {
            dotPaint.setColor(Color.WHITE);
            dotPaint.setStyle(Paint.Style.FILL);
        }

        public void togglePulse() {
            visibleDot = !visibleDot;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (!visibleDot) {
                return;
            }
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.max(4f, Math.min(cx, cy) * 0.18f);
            float offset = radius * 2.2f;
            canvas.drawCircle(cx, cy - offset, radius, dotPaint);
            canvas.drawCircle(cx, cy + offset, radius, dotPaint);
        }
    }
}
