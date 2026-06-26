package com.filliz.tvdaemon;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String result = HotspotManager.ensureHotspotOn(getApplicationContext());
        WifiConfigService.scheduleNextRun(getApplicationContext());

        Toast.makeText(this, result, Toast.LENGTH_LONG).show();
        finish();
    }
}