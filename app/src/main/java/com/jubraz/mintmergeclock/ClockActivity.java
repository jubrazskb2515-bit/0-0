package com.jubraz.mintmergeclock;

import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockActivity extends AppCompatActivity {

    private TextView hourText;
    private TextView minuteText;
    private TextView dateText;
    private TextView statusText;
    private MergeableColonView mergeableColon;
    private Typeface clockFont;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat hourFormat = new SimpleDateFormat("h", Locale.getDefault());
    private final SimpleDateFormat minuteFormat = new SimpleDateFormat("mm", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());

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

        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        window.setStatusBarColor(Color.BLACK);
        window.setNavigationBarColor(Color.BLACK);

        clockFont = Typeface.create("sans-serif-rounded", Typeface.BOLD);
        if (clockFont == null) {
            clockFont = Typeface.create("sans-serif", Typeface.BOLD);
        }
        if (clockFont == null) {
            clockFont = Typeface.DEFAULT_BOLD;
        }

        setContentView(buildClockView());
        hideSystemBars();
        updateClock();
    }

    private void hideSystemBars() {
        Window window = getWindow();
        View decorView = window.getDecorView();

        WindowInsetsControllerCompat controller = ViewCompat.getWindowInsetsController(decorView);
        if (controller == null) {
            controller = WindowCompat.getInsetsController(window, decorView);
        }
        if (controller != null) {
            controller.hide(WindowInsetsCompat.Type.systemBars());
            controller.setSystemBarsBehavior(
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        }

        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
    }

    private View buildClockView() {
        FrameLayout root = new FrameLayout(this);
        root.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.setBackgroundColor(Color.BLACK);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams containerParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
        );
        container.setLayoutParams(containerParams);

        LinearLayout timeRow = new LinearLayout(this);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        timeRow.setGravity(Gravity.CENTER_VERTICAL);
        timeRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        hourText = new TextView(this);
        hourText.setTextColor(Color.parseColor("#F5F7F6"));
        hourText.setTypeface(clockFont);
        hourText.setIncludeFontPadding(false);
        hourText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 148);

        mergeableColon = new MergeableColonView(this);
        int colonWidth = dp(28);
        int colonHeight = dp(120);
        LinearLayout.LayoutParams colonParams = new LinearLayout.LayoutParams(colonWidth, colonHeight);
        colonParams.setMargins(dp(4), dp(8), dp(4), 0);
        mergeableColon.setLayoutParams(colonParams);

        minuteText = new TextView(this);
        minuteText.setTextColor(Color.parseColor("#F5F7F6"));
        minuteText.setTypeface(clockFont);
        minuteText.setIncludeFontPadding(false);
        minuteText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 148);

        timeRow.addView(hourText);
        timeRow.addView(mergeableColon);
        timeRow.addView(minuteText);

        LinearLayout metaRow = new LinearLayout(this);
        metaRow.setOrientation(LinearLayout.HORIZONTAL);
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        metaParams.topMargin = dp(6);
        metaRow.setLayoutParams(metaParams);

        dateText = new TextView(this);
        dateText.setTextColor(Color.parseColor("#E6EAE8"));
        dateText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        dateText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);

        statusText = new TextView(this);
        statusText.setTextColor(Color.parseColor("#B8C0BC"));
        statusText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        statusText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        statusParams.leftMargin = dp(22);
        statusText.setLayoutParams(statusParams);

        metaRow.addView(dateText);
        metaRow.addView(statusText);

        container.addView(timeRow);
        container.addView(metaRow);
        root.addView(container);

        return root;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }

    private String getBatteryInfo() {
        Intent batteryIntent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batteryIntent == null) {
            return "";
        }
        int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level < 0 || scale <= 0) {
            return "";
        }
        int pct = Math.round((level * 100f) / scale);
        int status = batteryIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;
        return charging ? pct + "% ⚡" : pct + "%";
    }

    private void updateClock() {
        Date now = new Date();
        hourText.setText(hourFormat.format(now));
        minuteText.setText(minuteFormat.format(now));
        dateText.setText(dateFormat.format(now));
        statusText.setText(getBatteryInfo());
        mergeableColon.togglePulse();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        handler.removeCallbacks(clockRunnable);
        handler.post(clockRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockRunnable);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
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
            dotPaint.setColor(Color.parseColor("#F5F7F6"));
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
            float radius = Math.max(6f, Math.min(cx, cy) * 0.22f);
            float offset = radius * 2.5f;
            canvas.drawCircle(cx, cy - offset, radius, dotPaint);
            canvas.drawCircle(cx, cy + offset, radius, dotPaint);
        }
    }
}
