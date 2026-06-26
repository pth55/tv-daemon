package com.filliz.tvdaemon;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "TvDaemon.Boot";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.i(TAG, "BOOT_COMPLETED received, starting service.");
        Intent serviceIntent = new Intent(context, WifiConfigService.class);
        context.startService(serviceIntent);
        WifiConfigService.scheduleNextRun(context);
    }
}
