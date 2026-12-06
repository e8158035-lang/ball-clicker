package com.ballclicker;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final SharedPreferences prefs = getSharedPreferences("cfg", Context.MODE_PRIVATE);

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad * 2, pad, pad);

        TextView help = new TextView(this);
        help.setTextSize(16);
        help.setTextDirection(View.TEXT_DIRECTION_RTL);
        help.setGravity(Gravity.RIGHT);
        help.setText(
            "طريقة الاستخدام:\n\n"
            + "1) اضغط الزر تحت وفعّل خدمة Ball Clicker من إعدادات الوصول.\n"
            + "2) هتظهر كرة حمرا فوق كل التطبيقات. اسحبها للمكان اللي عايزه.\n"
            + "3) اضغط \"سجّل\" عشان تحفظ مكان الكرة (وتظهر الإحداثيات تحتها).\n"
            + "4) كرر لأي عدد نقط، وبعدها اضغط \"تشغيل\".\n"
            + "5) لإيقاف الضغط التلقائي اضغط زر \"إيقاف\" الأحمر اللي بيظهر فوق يمين.\n");
        root.addView(help);

        TextView delayLabel = new TextView(this);
        delayLabel.setText("الوقت بين كل ضغطة والتانية (بالثواني):");
        delayLabel.setTextDirection(View.TEXT_DIRECTION_RTL);
        delayLabel.setGravity(Gravity.RIGHT);
        root.addView(delayLabel);

        final EditText delay = new EditText(this);
        delay.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        delay.setText(String.valueOf(prefs.getInt("delay_ms", 1000) / 1000.0));
        root.addView(delay);

        Button save = new Button(this);
        save.setText("حفظ الوقت");
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    double s = Double.parseDouble(delay.getText().toString());
                    int ms = (int) Math.max(200, s * 1000);
                    prefs.edit().putInt("delay_ms", ms).apply();
                    Toast.makeText(MainActivity.this, "تم الحفظ", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "رقم غير صحيح", Toast.LENGTH_SHORT).show();
                }
            }
        });
        root.addView(save);

        Button open = new Button(this);
        open.setText("فتح إعدادات الوصول (Accessibility)");
        open.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });
        root.addView(open);

        setContentView(root);
    }
}
