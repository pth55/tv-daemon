package com.filliz.tvdaemon;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.IntentService;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

/**
 * Reconciliation service. Wakes up, checks hotspot state, fixes it if
 * needed, then dies. Re-armed by AlarmManager every CHECK_INTERVAL_MS.
 *
 * This is the closest Android equivalent to a systemd timer unit --
 * there is no persistent always-resident process here, by design.
 */
public class WifiConfigService extends IntentService {

    private static final String TAG = "TvDaemon.Service";
    private static final long CHECK_INTERVAL_MS = 5 * 60 * 1000; // 5 min

    public WifiConfigService() {
        super("WifiConfigService");
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        Log.i(TAG, "Reconciliation tick.");
        String result = HotspotManager.ensureHotspotOn(getApplicationContext());
        Log.i(TAG, result);
        scheduleNextRun(getApplicationContext());
    }

    public static void scheduleNextRun(Context context) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent serviceIntent = new Intent(context, WifiConfigService.class);
        PendingIntent pendingIntent = PendingIntent.getService(
                context, 0, serviceIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        long triggerAt = SystemClock.elapsedRealtime() + CHECK_INTERVAL_MS;
        alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent);
    }
}
