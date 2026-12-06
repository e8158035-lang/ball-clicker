package com.ballclicker;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class ClickerService extends AccessibilityService {

    private WindowManager wm;
    private LinearLayout panel;
    private View ball;
    private TextView info;
    private Button stopBtn;
    private WindowManager.LayoutParams panelLp;
    private WindowManager.LayoutParams stopLp;

    private final ArrayList<int[]> points = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;
    private int index = 0;

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        buildPanel();
        buildStopButton();
    }

    private void buildPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);

        ball = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(Color.argb(190, 255, 0, 0));
        g.setStroke(dp(3), Color.WHITE);
        ball.setBackground(g);
        panel.addView(ball, new LinearLayout.LayoutParams(dp(56), dp(56)));

        info = new TextView(this);
        info.setTextColor(Color.WHITE);
        info.setBackgroundColor(Color.argb(190, 0, 0, 0));
        info.setTextSize(12);
        info.setGravity(Gravity.CENTER);
        info.setPadding(dp(6), dp(2), dp(6), dp(2));
        panel.addView(info);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(makeButton("سجّل", new View.OnClickListener() {
            @Override public void onClick(View v) { recordPoint(); }
        }));
        row.addView(makeButton("تشغيل", new View.OnClickListener() {
            @Override public void onClick(View v) { startRun(); }
        }));
        row.addView(makeButton("مسح", new View.OnClickListener() {
            @Override public void onClick(View v) { clearPoints(); }
        }));
        panel.addView(row);

        panelLp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        panelLp.gravity = Gravity.TOP | Gravity.LEFT;
        panelLp.x = dp(120);
        panelLp.y = dp(250);

        ball.setOnTouchListener(new View.OnTouchListener() {
            float sx, sy;
            int ox, oy;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        sx = e.getRawX();
                        sy = e.getRawY();
                        ox = panelLp.x;
                        oy = panelLp.y;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        panelLp.x = ox + (int) (e.getRawX() - sx);
                        panelLp.y = oy + (int) (e.getRawY() - sy);
                        wm.updateViewLayout(panel, panelLp);
                        refreshInfo();
                        return true;
                    default:
                        return true;
                }
            }
        });

        wm.addView(panel, panelLp);
        refreshInfo();
    }

    private Button makeButton(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(11);
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(8), 0, dp(8), 0);
        b.setOnClickListener(l);
        return b;
    }

    private void buildStopButton() {
        stopBtn = new Button(this);
        stopBtn.setText("إيقاف");
        stopBtn.setTextColor(Color.WHITE);
        stopBtn.setBackgroundColor(Color.RED);
        stopBtn.setVisibility(View.GONE);
        stopBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { stopRun(); }
        });

        stopLp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        stopLp.gravity = Gravity.TOP | Gravity.RIGHT;
        stopLp.x = dp(8);
        stopLp.y = dp(60);
        wm.addView(stopBtn, stopLp);
    }

    private int[] ballCenter() {
        int[] loc = new int[2];
        ball.getLocationOnScreen(loc);
        return new int[]{loc[0] + ball.getWidth() / 2, loc[1] + ball.getHeight() / 2};
    }

    private void refreshInfo() {
        ball.post(new Runnable() {
            @Override
            public void run() {
                int[] c = ballCenter();
                info.setText(c[0] + " , " + c[1] + "  |  " + points.size());
            }
        });
    }

    private void recordPoint() {
        int[] c = ballCenter();
        points.add(c);
        Toast.makeText(this, "نقطة " + points.size() + ": " + c[0] + " , " + c[1],
                Toast.LENGTH_SHORT).show();
        refreshInfo();
    }

    private void clearPoints() {
        points.clear();
        Toast.makeText(this, "تم مسح النقط", Toast.LENGTH_SHORT).show();
        refreshInfo();
    }

    private void startRun() {
        if (points.isEmpty()) {
            Toast.makeText(this, "سجّل نقطة الأول", Toast.LENGTH_SHORT).show();
            return;
        }
        running = true;
        index = 0;
        panel.setVisibility(View.GONE);
        stopBtn.setVisibility(View.VISIBLE);
        handler.post(stepRunnable);
    }

    private void stopRun() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        stopBtn.setVisibility(View.GONE);
        panel.setVisibility(View.VISIBLE);
        refreshInfo();
    }

    private final Runnable stepRunnable = new Runnable() {
        @Override
        public void run() {
            if (!running || points.isEmpty()) return;
            int[] p = points.get(index % points.size());
            index++;
            tap(p[0], p[1]);
            SharedPreferences prefs = getSharedPreferences("cfg", Context.MODE_PRIVATE);
            int delay = Math.max(200, prefs.getInt("delay_ms", 1000));
            handler.postDelayed(this, delay);
        }
    };

    private void tap(int x, int y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(path, 0, 50));
        dispatchGesture(b.build(), null, null);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override
    public void onInterrupt() { }

    @Override
    public void onDestroy() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        try { if (panel != null) wm.removeView(panel); } catch (Exception ignored) { }
        try { if (stopBtn != null) wm.removeView(stopBtn); } catch (Exception ignored) { }
        super.onDestroy();
    }
}
