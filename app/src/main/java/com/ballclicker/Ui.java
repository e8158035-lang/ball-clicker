package com.ballclicker;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

/** أدوات تصميم: أبيض وأسود + حواف دائرية. */
public class Ui {

    static final int BLACK = Color.BLACK;
    static final int WHITE = Color.WHITE;
    static final int GRAY = 0xFF6B6B6B;
    static final int LIGHT = 0xFFB5B5B5;
    static final int LINE = 0xFFE2E2E2;

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable box(Context c, int fill, int stroke, int strokeDp, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (strokeDp > 0) g.setStroke(dp(c, strokeDp), stroke);
        return g;
    }

    static GradientDrawable oval(Context c, int fill, int stroke, int strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(fill);
        if (strokeDp > 0) g.setStroke(dp(c, strokeDp), stroke);
        return g;
    }

    static TextView label(Context c, String text, float sp, int color, boolean bold) {
        TextView v = new TextView(c);
        v.setText(text);
        v.setTextSize(sp);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    static final View.OnTouchListener PRESS = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View v, MotionEvent e) {
            int a = e.getAction();
            if (a == MotionEvent.ACTION_DOWN) v.setAlpha(0.6f);
            else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) v.setAlpha(1f);
            return false;
        }
    };

    /** زر: filled = أسود بخط أبيض، وإلا أبيض بإطار أسود. */
    static TextView button(Context c, String text, boolean filled, View.OnClickListener l) {
        TextView b = label(c, text, 14, filled ? WHITE : BLACK, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(c, 14), dp(c, 13), dp(c, 14), dp(c, 13));
        b.setBackground(box(c, filled ? BLACK : WHITE, BLACK, 2, 14));
        b.setClickable(true);
        b.setOnClickListener(l);
        b.setOnTouchListener(PRESS);
        return b;
    }
}
