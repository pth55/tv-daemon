package com.filliz.tvdaemon;

import android.content.Context;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.util.Log;

import java.lang.reflect.Method;

public class HotspotManager {

    private static final String TAG = "TvDaemon.Hotspot";
    private static final String TARGET_SSID = "TV_Hotspot";
    private static final String TARGET_PASSWORD = "aaaaaaaa";

    public static String ensureHotspotOn(Context context) {
        WifiManager wifiManager =
                (WifiManager) context.getSystemService(Context.WIFI_SERVICE);

        if (wifiManager == null) {
            return "FAIL: WifiManager service is null";
        }

        Boolean alreadyOn = isApEnabled(wifiManager);
        if (alreadyOn == null) {
            return "FAIL: isWifiApEnabled() reflection broke -- method missing or inaccessible on this OEM build";
        }
        if (alreadyOn) {
            return "OK: hotspot already on";
        }

        WifiConfiguration config = new WifiConfiguration();
        config.SSID = TARGET_SSID;
        config.preSharedKey = TARGET_PASSWORD;
        config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);

        return setApState(wifiManager, config, true);
    }

    private static Boolean isApEnabled(WifiManager wifiManager) {
        try {
            Method method = wifiManager.getClass().getMethod("isWifiApEnabled");
            method.setAccessible(true);
            return (Boolean) method.invoke(wifiManager);
        } catch (Exception e) {
            Log.e(TAG, "isWifiApEnabled reflection failed", e);
            return null;
        }
    }

    private static String setApState(WifiManager wifiManager,
                                       WifiConfiguration config,
                                       boolean enabled) {
        try {
            wifiManager.setWifiEnabled(false);
        } catch (Exception e) {
            Log.e(TAG, "setWifiEnabled(false) failed", e);
            return "FAIL: could not disable wifi client mode first -- " + e.getClass().getSimpleName() + ": " + e.getMessage();
        }

        try {
            Method method = wifiManager.getClass().getMethod(
                    "setWifiApEnabled", WifiConfiguration.class, boolean.class);
            method.setAccessible(true);
            boolean result = (Boolean) method.invoke(wifiManager, config, enabled);
            return result
                    ? "OK: setWifiApEnabled returned true"
                    : "FAIL: setWifiApEnabled returned false -- method ran but OS refused";
        } catch (NoSuchMethodException e) {
            return "FAIL: setWifiApEnabled method does not exist on this OEM build at all";
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            return "FAIL: " + cause.getClass().getSimpleName() + ": " + cause.getMessage();
        }
    }
}