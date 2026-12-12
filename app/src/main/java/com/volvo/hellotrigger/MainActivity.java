package com.volvo.hellotrigger;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public class MainActivity extends Activity {

    private static final String ACTION_START = "com.volvo.FIRST_MINUTE_START";
    private static final String MACRODROID_PKG = "com.arlosoft.macrodroid";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Явен broadcast директно към MacroDroid
        Intent explicitIntent = new Intent(ACTION_START);
        explicitIntent.setPackage(MACRODROID_PKG);
        explicitIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        sendBroadcast(explicitIntent);

        // 2. Резервен стандартен broadcast
        Intent implicitIntent = new Intent(ACTION_START);
        implicitIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        sendBroadcast(implicitIntent);

        // 3. Незабавно затваряне без никакъв графичен екран
        finishAndRemoveTask();
        overridePendingTransition(0, 0);
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }
}
