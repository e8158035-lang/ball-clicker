package com.ballclicker;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class ClickerService extends AccessibilityService {

    static ClickerService instance;

    private WindowManager wm;
    private LinearLayout dotRoot;
    private LinearLayout bar;
    private FrameLayout dot;
    private TextView coords;
    private TextView stopPill;
    private WindowManager.LayoutParams dotLp;
    private WindowManager.LayoutParams stopLp;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;
    private int index = 0;
    private int cycles = 0;
    private ArrayList<int[]> runPoints = new ArrayList<>();

    private int dp(float v) { return Ui.dp(this, v); }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        buildDot();
        buildStopPill();
        setOverlayVisible(Store.overlayOn(this));
    }

    // ---------------------------------------------------------------- UI

    private void buildDot() {
        dotRoot = new LinearLayout(this);
        dotRoot.setOrientation(LinearLayout.VERTICAL);
        dotRoot.setGravity(Gravity.CENTER_HORIZONTAL);

        coords = Ui.label(this, "", 11, Ui.WHITE, true);
        coords.setBackground(Ui.box(this, Ui.BLACK, Ui.WHITE, 1, 10));
        coords.setPadding(dp(9), dp(3), dp(9), dp(3));
        dotRoot.addView(coords);

        dot = new FrameLayout(this);
        dot.setBackground(Ui.oval(this, Ui.WHITE, Ui.BLACK, 2));
        View center = new View(this);
        center.setBackground(Ui.oval(this, Ui.BLACK, Ui.BLACK, 0));
        dot.addView(center, new FrameLayout.LayoutParams(dp(6), dp(6), Gravity.CENTER));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(48), dp(48));
        dlp.topMargin = dp(4);
        dotRoot.addView(dot, dlp);

        bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(Ui.box(this, Ui.BLACK, Ui.WHITE, 1, 20));
        bar.setPadding(dp(6), dp(2), dp(6), dp(2));
        bar.addView(barButton("حفظ", new View.OnClickListener() {
            @Override public void onClick(View v) { recordPoint(); }
        }));
        bar.addView(barButton("تشغيل", new View.OnClickListener() {
            @Override public void onClick(View v) { startRun(); }
        }));
        bar.addView(barButton("مسح", new View.OnClickListener() {
            @Override public void onClick(View v) { clearPoints(); }
        }));
        bar.setVisibility(View.GONE);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(6);
        dotRoot.addView(bar, blp);

        dotLp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        dotLp.gravity = Gravity.TOP | Gravity.LEFT;
        dotLp.x = Store.sp(this).getInt("dot_x", dp(120));
        dotLp.y = Store.sp(this).getInt("dot_y", dp(300));

        dot.setOnTouchListener(new View.OnTouchListener() {
            float sx, sy;
            int ox, oy;
            boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                float dx = e.getRawX() - sx;
                float dy = e.getRawY() - sy;
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        sx = e.getRawX();
                        sy = e.getRawY();
                        ox = dotLp.x;
                        oy = dotLp.y;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (!moved && Math.abs(dx) + Math.abs(dy) > dp(6)) moved = true;
                        if (moved) {
                            dotLp.x = ox + (int) dx;
                            dotLp.y = oy + (int) dy;
                            wm.updateViewLayout(dotRoot, dotLp);
                            refreshInfo();
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (moved) {
                            Store.sp(ClickerService.this).edit()
                                    .putInt("dot_x", dotLp.x).putInt("dot_y", dotLp.y).apply();
                        } else {
                            bar.setVisibility(bar.getVisibility() == View.VISIBLE
                                    ? View.GONE : View.VISIBLE);
                        }
                        return true;
                    default:
                        return true;
                }
            }
        });

        wm.addView(dotRoot, dotLp);
        refreshInfo();
    }

    private TextView barButton(String text, View.OnClickListener l) {
        TextView t = Ui.label(this, text, 13, Ui.WHITE, true);
        t.setPadding(dp(12), dp(9), dp(12), dp(9));
        t.setClickable(true);
        t.setOnClickListener(l);
        t.setOnTouchListener(Ui.PRESS);
        return t;
    }

    private void buildStopPill() {
        stopPill = Ui.label(this, "■  إيقاف", 14, Ui.WHITE, true);
        stopPill.setBackground(Ui.box(this, Ui.BLACK, Ui.WHITE, 2, 22));
        stopPill.setPadding(dp(20), dp(11), dp(20), dp(11));
        stopPill.setVisibility(View.GONE);
        stopPill.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { stopRun(); }
        });

        stopLp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        stopLp.gravity = Gravity.TOP | Gravity.RIGHT;
        stopLp.x = dp(12);
        stopLp.y = dp(70);
        wm.addView(stopPill, stopLp);
    }

    // ------------------------------------------------------------ logic

    private int[] dotCenter() {
        int[] loc = new int[2];
        dot.getLocationOnScreen(loc);
        return new int[]{loc[0] + dot.getWidth() / 2, loc[1] + dot.getHeight() / 2};
    }

    private void refreshInfo() {
        dot.postDelayed(new Runnable() {
            @Override
            public void run() {
                int[] c = dotCenter();
                coords.setText("X " + c[0] + "   Y " + c[1]);
            }
        }, 40);
    }

    void setOverlayVisible(boolean on) {
        if (dotRoot == null) return;
        dotRoot.setVisibility(on && !running ? View.VISIBLE : View.GONE);
        if (on) refreshInfo();
    }

    private void recordPoint() {
        int[] c = dotCenter();
        ArrayList<int[]> pts = Store.getPoints(this);
        pts.add(c);
        Store.setPoints(this, pts);
        Toast.makeText(this, "نقطة " + pts.size() + ":  X " + c[0] + "  Y " + c[1],
                Toast.LENGTH_SHORT).show();
    }

    private void clearPoints() {
        Store.setPoints(this, new ArrayList<int[]>());
        Toast.makeText(this, "تم مسح كل النقط", Toast.LENGTH_SHORT).show();
    }

    void startRun() {
        runPoints = Store.getPoints(this);
        if (runPoints.isEmpty()) {
            Toast.makeText(this, "سجّل نقطة الأول", Toast.LENGTH_SHORT).show();
            return;
        }
        running = true;
        index = 0;
        cycles = 0;
        bar.setVisibility(View.GONE);
        dotRoot.setVisibility(View.GONE);
        stopPill.setVisibility(View.VISIBLE);
        handler.post(stepRunnable);
    }

    void stopRun() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        stopPill.setVisibility(View.GONE);
        setOverlayVisible(Store.overlayOn(this));
    }

    private final Runnable stepRunnable = new Runnable() {
        @Override
        public void run() {
            if (!running || runPoints.isEmpty()) return;
            int[] p = runPoints.get(index);
            tap(p[0], p[1]);
            index++;
            if (index >= runPoints.size()) {
                index = 0;
                cycles++;
                int rep = Store.repeats(ClickerService.this);
                if (rep > 0 && cycles >= rep) {
                    handler.postDelayed(new Runnable() {
                        @Override public void run() { stopRun(); }
                    }, 400);
                    return;
                }
            }
            handler.postDelayed(this, Store.delayMs(ClickerService.this));
        }
    };

    private void tap(int x, int y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(path, 0, 60));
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
        instance = null;
        try { if (dotRoot != null) wm.removeView(dotRoot); } catch (Exception ignored) { }
        try { if (stopPill != null) wm.removeView(stopPill); } catch (Exception ignored) { }
        super.onDestroy();
    }
}
