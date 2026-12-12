package com.volvo.hellotrigger;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class MainActivity extends Activity {

    private static final String ACTION_START = "com.volvo.FIRST_MINUTE_START";
    private static final String MACRODROID_PKG = "com.arlosoft.macrodroid";

    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        handler = new Handler(Looper.getMainLooper());

        // 1. Изстрел 1: Веднага при стартиране (0.0 сек.)
        sendMacroDroidSignal();

        // 2. Изстрел 2: След 2.5 секунди
        handler.postDelayed(this::sendMacroDroidSignal, 2500);

        // 3. Изстрел 3: След 5.0 секунди + самоизключване на приложението
        handler.postDelayed(() -> {
            sendMacroDroidSignal();
            killSelf();
        }, 5000);
    }

    private void sendMacroDroidSignal() {
        Intent explicitIntent = new Intent(ACTION_START);
        explicitIntent.setPackage(MACRODROID_PKG);
        explicitIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        sendBroadcast(explicitIntent);

        Intent implicitIntent = new Intent(ACTION_START);
        implicitIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        sendBroadcast(implicitIntent);
    }

    private void killSelf() {
        finishAndRemoveTask();
        overridePendingTransition(0, 0);
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }

    @Override
    protected void onDestroy() {
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        super.onDestroy();
    }
}
