package com.ballclicker;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Ui.WHITE);
        w.setNavigationBarColor(Ui.WHITE);
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        w.getDecorView().setSystemUiVisibility(flags);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private int dp(float v) { return Ui.dp(this, v); }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    private boolean serviceEnabled() {
        String s = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.contains(getPackageName());
    }

    private LinearLayout card(boolean dark) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setBackground(dark ? Ui.box(this, Ui.BLACK, Ui.BLACK, 0, 22)
                             : Ui.box(this, Ui.WHITE, Ui.LINE, 1, 22));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(14);
        root.addView(c, lp);
        return c;
    }

    private TextView title(String s, boolean dark) {
        TextView t = Ui.label(this, s, 16, dark ? Ui.WHITE : Ui.BLACK, true);
        t.setTextDirection(View.TEXT_DIRECTION_LTR);
        return t;
    }

    private TextView body(String s, boolean dark) {
        TextView t = Ui.label(this, s, 13, dark ? Ui.LIGHT : Ui.GRAY, false);
        t.setLineSpacing(0, 1.25f);
        t.setPadding(0, dp(6), 0, 0);
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        t.setGravity(Gravity.RIGHT);
        return t;
    }

    private LinearLayout.LayoutParams weight(int leftMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(leftMarginDp);
        return lp;
    }

    private LinearLayout.LayoutParams full(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        return lp;
    }

    private EditText input(String hint, String text, boolean decimal) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(text);
        e.setTextColor(Ui.BLACK);
        e.setHintTextColor(Ui.LIGHT);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_NUMBER
                | (decimal ? InputType.TYPE_NUMBER_FLAG_DECIMAL : 0));
        e.setPadding(dp(14), dp(11), dp(14), dp(11));
        e.setBackground(Ui.box(this, Ui.WHITE, 0xFFCFCFCF, 1, 12));
        return e;
    }

    private void saveSettings(EditText delay, EditText repeats) {
        try {
            double s = Double.parseDouble(delay.getText().toString().trim());
            int ms = (int) Math.max(200, s * 1000);
            int rep = repeats.getText().toString().trim().isEmpty()
                    ? 0 : Integer.parseInt(repeats.getText().toString().trim());
            Store.sp(this).edit().putInt("delay_ms", ms).putInt("repeats", Math.max(0, rep)).apply();
        } catch (Exception e) {
            toast("تأكد من الأرقام");
        }
    }

    private void render() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.WHITE);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(26), dp(20), dp(34));
        sv.addView(root);

        // ---------- Header ----------
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout logo = new FrameLayout(this);
        logo.setBackground(Ui.box(this, Ui.BLACK, Ui.BLACK, 0, 18));
        View ring = new View(this);
        ring.setBackground(Ui.oval(this, 0x00000000, Ui.WHITE, 3));
        logo.addView(ring, new FrameLayout.LayoutParams(dp(30), dp(30), Gravity.CENTER));
        View dot = new View(this);
        dot.setBackground(Ui.oval(this, Ui.WHITE, Ui.WHITE, 0));
        logo.addView(dot, new FrameLayout.LayoutParams(dp(10), dp(10), Gravity.CENTER));
        head.addView(logo, new LinearLayout.LayoutParams(dp(58), dp(58)));
        LinearLayout ht = new LinearLayout(this);
        ht.setOrientation(LinearLayout.VERTICAL);
        ht.setPadding(dp(14), 0, 0, 0);
        ht.addView(Ui.label(this, "Ball Clicker", 25, Ui.BLACK, true));
        ht.addView(Ui.label(this, "Auto Tap  ·  Offline", 13, Ui.GRAY, false));
        head.addView(ht);
        root.addView(head);

        // ---------- Engine ----------
        LinearLayout engine = card(true);
        engine.addView(Ui.label(this, "ENGINE", 11, Ui.LIGHT, true));
        TextView code = Ui.label(this, "pyautogui.click(x, y)\ntime.sleep(delay)", 15, Ui.WHITE, true);
        code.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        code.setTextDirection(View.TEXT_DIRECTION_LTR);
        code.setPadding(0, dp(8), 0, 0);
        engine.addView(code);
        engine.addView(body("نفس منطق مكتبتي pyautogui و sleep (ضغط على إحداثيات ثم انتظار)، "
                + "ومبني على خدمة Accessibility عشان يشتغل على أندرويد. "
                + "بيعمل أوفلاين 100% ومفيهوش صلاحية إنترنت.", true));

        // ---------- Status ----------
        final boolean enabled = serviceEnabled();
        LinearLayout st = card(false);
        st.addView(title(enabled ? "الخدمة: مفعّلة ✓" : "الخدمة: غير مفعّلة", false));
        st.addView(body(enabled ? "تمام، تقدر تظهر النقطة وتبدأ."
                : "فعّل Ball Clicker من إعدادات الوصول عشان يقدر ينفذ الضغطات.", false));
        LinearLayout r1 = new LinearLayout(this);
        r1.addView(Ui.button(this, "إعدادات الوصول", !enabled, new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        }), weight(0));
        r1.addView(Ui.button(this, "إعدادات التطبيق", false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            }
        }), weight(8));
        st.addView(r1, full(12));
        st.addView(body("لو الخيار رمادي (أندرويد 13+): إعدادات التطبيق ← ⋮ ← "
                + "\"السماح بالإعدادات المقيّدة\"، وبعدها فعّل الخدمة.", false));

        // ---------- Floating dot ----------
        LinearLayout dc = card(false);
        final boolean on = Store.overlayOn(this);
        dc.addView(title("النقطة العائمة", false));
        dc.addView(body("نقطة بيضاء تفضل فوق كل التطبيقات حتى لو قفلت Ball Clicker. "
                + "اسحبها لأي مكان وهتشوف X و Y فوقها. اضغط عليها بخفة تظهر أزرار (حفظ / تشغيل / مسح).", false));
        dc.addView(Ui.button(this, on ? "إخفاء النقطة" : "إظهار النقطة", !on, new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (ClickerService.instance == null) {
                    toast("فعّل الخدمة الأول");
                    return;
                }
                Store.sp(MainActivity.this).edit().putBoolean("overlay_on", !on).apply();
                ClickerService.instance.setOverlayVisible(!on);
                render();
            }
        }), full(12));

        // ---------- Settings ----------
        LinearLayout sc = card(false);
        sc.addView(title("الإعدادات", false));
        sc.addView(body("الوقت بين كل ضغطة (ثواني)  ·  عدد التكرارات (0 = بلا نهاية)", false));
        final EditText delay = input("1.0", String.valueOf(Store.delayMs(this) / 1000.0), true);
        final EditText reps = input("0", String.valueOf(Store.repeats(this)), false);
        LinearLayout r2 = new LinearLayout(this);
        r2.addView(delay, weight(0));
        r2.addView(reps, weight(8));
        sc.addView(r2, full(10));
        sc.addView(Ui.button(this, "حفظ", false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                saveSettings(delay, reps);
                toast("تم الحفظ");
            }
        }), full(10));

        // ---------- Points ----------
        LinearLayout pc = card(false);
        final ArrayList<int[]> pts = Store.getPoints(this);
        pc.addView(title("النقط المحفوظة (" + pts.size() + ")", false));
        if (pts.isEmpty()) {
            pc.addView(body("لسه مفيش نقط. حرّك النقطة العائمة واضغط \"حفظ\"، أو اكتب X و Y تحت.", false));
        }
        for (int i = 0; i < pts.size(); i++) {
            final int idx = i;
            int[] p = pts.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView t = Ui.label(this, (i + 1) + "    X " + p[0] + "    Y " + p[1], 14, Ui.BLACK, true);
            t.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            t.setTextDirection(View.TEXT_DIRECTION_LTR);
            row.addView(t, weight(0));
            TextView del = Ui.button(this, "حذف", false, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    ArrayList<int[]> cur = Store.getPoints(MainActivity.this);
                    if (idx < cur.size()) cur.remove(idx);
                    Store.setPoints(MainActivity.this, cur);
                    render();
                }
            });
            del.setPadding(dp(14), dp(7), dp(14), dp(7));
            row.addView(del);
            pc.addView(row, full(10));
        }

        final EditText ex = input("X", "", false);
        final EditText ey = input("Y", "", false);
        LinearLayout r3 = new LinearLayout(this);
        r3.addView(ex, weight(0));
        r3.addView(ey, weight(8));
        r3.addView(Ui.button(this, "إضافة", true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    int x = Integer.parseInt(ex.getText().toString().trim());
                    int y = Integer.parseInt(ey.getText().toString().trim());
                    ArrayList<int[]> cur = Store.getPoints(MainActivity.this);
                    cur.add(new int[]{x, y});
                    Store.setPoints(MainActivity.this, cur);
                    render();
                } catch (Exception e) {
                    toast("اكتب X و Y كأرقام");
                }
            }
        }), weight(8));
        pc.addView(r3, full(14));

        if (!pts.isEmpty()) {
            pc.addView(Ui.button(this, "مسح كل النقط", false, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Store.setPoints(MainActivity.this, new ArrayList<int[]>());
                    render();
                }
            }), full(10));
        }

        // ---------- Run ----------
        root.addView(Ui.button(this, "▶  تشغيل الآن", true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                saveSettings(delay, reps);
                if (ClickerService.instance == null) {
                    toast("فعّل الخدمة الأول");
                    return;
                }
                if (Store.getPoints(MainActivity.this).isEmpty()) {
                    toast("سجّل نقطة الأول");
                    return;
                }
                ClickerService.instance.startRun();
                toast("اشتغل. للإيقاف اضغط زر \"إيقاف\" فوق يمين");
            }
        }), full(18));

        TextView foot = Ui.label(this, "بدون إنترنت  ·  بدون تتبّع  ·  كل البيانات على جهازك", 12, Ui.GRAY, false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(18), 0, 0);
        root.addView(foot);

        setContentView(sv);
    }
}
