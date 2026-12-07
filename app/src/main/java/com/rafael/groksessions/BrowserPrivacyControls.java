package com.rafael.groksessions;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.os.Build;

/** App-wide privacy preferences. These controls never change device identity. */
final class BrowserPrivacyControls {
    private static final String PREFS = "browser_privacy";
    private static final String BLOCK_THIRD_PARTY = "block_third_party_cookies";
    private BrowserPrivacyControls() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean blocksThirdPartyCookies(Context context) {
        // Keep existing login behavior until the user chooses stricter privacy.
        return prefs(context).getBoolean(BLOCK_THIRD_PARTY, false);
    }

    static void setBlockThirdPartyCookies(Context context, boolean blocked) {
        prefs(context).edit().putBoolean(BLOCK_THIRD_PARTY, blocked).apply();
    }

    static boolean blocksAdvertisingTrackers(Context context) {
        return prefs(context).getBoolean("block_advertising_trackers", false);
    }

    static void setBlockAdvertisingTrackers(Context context, boolean blocked) {
        prefs(context).edit().putBoolean("block_advertising_trackers", blocked).apply();
    }

    static void configurePermissions(WebSettings settings) {
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setGeolocationEnabled(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }
    }

    static void configureCookies(Context context, CookieManager manager, WebView view) {
        manager.setAcceptCookie(true);
        manager.setAcceptThirdPartyCookies(view, !blocksThirdPartyCookies(context));
    }
}
