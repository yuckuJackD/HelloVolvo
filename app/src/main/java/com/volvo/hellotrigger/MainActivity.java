package com.volvo.hellotrigger;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final String ACTION_START = "com.volvo.FIRST_MINUTE_START";
    private static final String ACTION_END = "com.volvo.FIRST_MINUTE_END";
    private static final String MACRODROID_PKG = "com.arlosoft.macrodroid";

    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Позиционира прозореца горе в центъра и не блокира докосванията отдолу към Waze
        WindowManager.LayoutParams params = getWindow().getAttributes();
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = 60;
        params.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        getWindow().setAttributes(params);

        // Минималистичен интерфейс с ясен текст за Screen Content
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.parseColor("#CC111827"));
        layout.setPadding(48, 24, 48, 24);

        TextView label = new TextView(this);
        label.setText("Hello Volvo: 60s");
        label.setTextColor(Color.WHITE);
        label.setTextSize(22f);
        label.setGravity(Gravity.CENTER);
        layout.addView(label);

        setContentView(layout);

        // 1. Изпращане на явен Broadcast Intent към MacroDroid при старт
        sendMacroDroidSignal(ACTION_START);

        // 2. Обратно броене 60 секунди и самоизключване
        timer = new CountDownTimer(60_000, 1_000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long sec = (millisUntilFinished / 1000) + 1;
                label.setText("Hello Volvo: " + sec + "s");
            }

            @Override
            public void onFinish() {
                label.setText("Hello Volvo: 0s");
                sendMacroDroidSignal(ACTION_END);
                killSelf();
            }
        }.start();
    }

    private void sendMacroDroidSignal(String action) {
        // Явен broadcast директно към пакета на MacroDroid (заобикаля Android 13 ограниченията)
        Intent explicitIntent = new Intent(action);
        explicitIntent.setPackage(MACRODROID_PKG);
        explicitIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        sendBroadcast(explicitIntent);

        // Резервен стандартен broadcast
        Intent implicitIntent = new Intent(action);
        implicitIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        sendBroadcast(implicitIntent);
    }

    private void killSelf() {
        if (timer != null) {
            timer.cancel();
        }
        finishAndRemoveTask();
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }

    @Override
    protected void onDestroy() {
        if (timer != null) {
            timer.cancel();
        }
        super.onDestroy();
    }
}
