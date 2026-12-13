package com.volvo.hellotrigger;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class MainActivity extends Activity {

    private static final String ACTION_START = "com.volvo.FIRST_MINUTE_START";
    private static final String MACRODROID_PKG = "com.arlosoft.macrodroid";

    private Handler handler;
    private boolean isScheduled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Преместваме прозореца на заден план веднага, за да не блокира докосванията по екрана
        moveTaskToBack(true);

        if (!isScheduled) {
            isScheduled = true;
            final Context appContext = getApplicationContext();
            handler = new Handler(Looper.getMainLooper());

            // 1. Изстрел 1: Веднага при стартиране (0.0 сек.)
            sendMacroDroidSignal(appContext);

            // 2. Изстрел 2: След 2.5 секунди
            handler.postDelayed(() -> sendMacroDroidSignal(appContext), 2500L);

            // 3. Изстрел 3: След 5.0 секунди и чисто затваряне
            handler.postDelayed(() -> {
                sendMacroDroidSignal(appContext);
                closeCleanly();
            }, 5000L);
        }
    }

    private void sendMacroDroidSignal(Context context) {
        try {
            Intent explicitIntent = new Intent(ACTION_START);
            explicitIntent.setPackage(MACRODROID_PKG);
            explicitIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
            context.sendBroadcast(explicitIntent);

            Intent implicitIntent = new Intent(ACTION_START);
            implicitIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
            context.sendBroadcast(implicitIntent);
        } catch (Throwable ignored) {
            // Защита при ранна фаза на събуждане на системата
        }
    }

    private void closeCleanly() {
        try {
            if (!isFinishing() && !isDestroyed()) {
                finishAndRemoveTask();
                overridePendingTransition(0, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        super.onDestroy();
    }
}
