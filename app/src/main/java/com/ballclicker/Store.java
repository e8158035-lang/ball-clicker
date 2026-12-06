package com.ballclicker;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;

/** تخزين محلي بالكامل (أوفلاين). */
public class Store {

    static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("cfg", Context.MODE_PRIVATE);
    }

    static ArrayList<int[]> getPoints(Context c) {
        ArrayList<int[]> list = new ArrayList<>();
        String s = sp(c).getString("points", "");
        if (s.isEmpty()) return list;
        for (String part : s.split(";")) {
            String[] xy = part.split(",");
            if (xy.length == 2) {
                try {
                    list.add(new int[]{Integer.parseInt(xy[0]), Integer.parseInt(xy[1])});
                } catch (NumberFormatException ignored) { }
            }
        }
        return list;
    }

    static void setPoints(Context c, ArrayList<int[]> pts) {
        StringBuilder sb = new StringBuilder();
        for (int[] p : pts) {
            if (sb.length() > 0) sb.append(';');
            sb.append(p[0]).append(',').append(p[1]);
        }
        sp(c).edit().putString("points", sb.toString()).apply();
    }

    static int delayMs(Context c) {
        return Math.max(200, sp(c).getInt("delay_ms", 1000));
    }

    /** 0 = تكرار لانهائي */
    static int repeats(Context c) {
        return Math.max(0, sp(c).getInt("repeats", 0));
    }

    static boolean overlayOn(Context c) {
        return sp(c).getBoolean("overlay_on", true);
    }
}
