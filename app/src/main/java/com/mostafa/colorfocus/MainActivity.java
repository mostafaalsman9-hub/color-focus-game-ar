package com.mostafa.colorfocus;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final String[] namesEn = { "RED", "GREEN", "BLUE", "YELLOW" };
    final String[] namesAr = { "أحمر", "أخضر", "أزرق", "أصفر" };
    final int[] cols = { Color.parseColor("#E53935"), Color.parseColor("#43A047"), Color.parseColor("#1E88E5"), Color.parseColor("#FBC02D") };
    final Random rnd = new Random();
    TextView word, info;
    Button[] btns = new Button[4];
    Button start;
    int ink, score, total;
    boolean running;
    CountDownTimer timer;
    SharedPreferences sp;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Color Focus", "تحدي الألوان"));
        sp = getSharedPreferences("cf", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        info = new TextView(this);
        info.setTextSize(18);
        info.setGravity(Gravity.CENTER);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));
        word = new TextView(this);
        word.setTextSize(56);
        word.setGravity(Gravity.CENTER);
        word.setText("?");
        root.addView(word, new LinearLayout.LayoutParams(-1, 0, 1));
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            btns[i] = new Button(this);
            btns[i].setText(t(namesEn[i], namesAr[i]));
            btns[i].setTextSize(20);
            btns[i].setOnClickListener(new android.view.View.OnClickListener() { public void onClick(android.view.View v) { pick(idx); } });
            root.addView(btns[i], new LinearLayout.LayoutParams(-1, dp(60)));
        }
        start = new Button(this);
        start.setText(t("Start (30 s)", "ابدأ (30 ثانية)"));
        start.setOnClickListener(new android.view.View.OnClickListener() { public void onClick(android.view.View v) { begin(); } });
        root.addView(start, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
        showBest();
    }

    void showBest() {
        info.setText(t("Tap the INK color, not the word. Best: ", "اضغط على لون الحبر مش الكلمة. أفضل نتيجة: ") + sp.getInt("best", 0));
    }

    void begin() {
        score = 0;
        total = 0;
        running = true;
        start.setEnabled(false);
        next();
        timer = new CountDownTimer(30000, 250) {
            public void onTick(long ms) { info.setText(t("Time: ", "الوقت: ") + (ms / 1000 + 1) + "   " + t("Score: ", "النقاط: ") + score); }
            public void onFinish() { finish2(); }
        }.start();
    }

    void next() {
        int w = rnd.nextInt(4);
        ink = rnd.nextInt(4);
        word.setText(t(namesEn[w], namesAr[w]));
        word.setTextColor(cols[ink]);
    }

    void pick(int i) {
        if (!running) return;
        total++;
        if (i == ink) score++; else if (score > 0) score--;
        next();
    }

    void finish2() {
        running = false;
        start.setEnabled(true);
        int best = sp.getInt("best", 0);
        String extra = "";
        if (score > best) { sp.edit().putInt("best", score).apply(); extra = t("  New best!", "  رقم قياسي جديد!"); }
        word.setText(String.valueOf(score));
        word.setTextColor(Color.DKGRAY);
        info.setText(t("Time is up! Score: ", "خلص الوقت! النقاط: ") + score + extra);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (running && timer != null) { timer.cancel(); running = false; start.setEnabled(true); showBest(); }
    }
}
