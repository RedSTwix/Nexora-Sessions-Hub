package com.rafael.groksessions;

import android.annotation.SuppressLint;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.webkit.ProfileStore;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import org.junit.Test;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

@SuppressLint({"RequiresFeature","SetJavaScriptEnabled"})
public class SessionIsolationInstrumentedTest {
    @Test public void bundledAdvertisingListLoadsOnAndroid() {
        TrackerBlocklist.loadCommercialHosts(InstrumentationRegistry.getInstrumentation().getTargetContext());
        assertTrue(TrackerBlocklist.hostCount() >= 15);
        assertTrue(TrackerBlocklist.hostCount() <= 27);
        assertTrue(TrackerBlocklist.shouldBlock(true,false,"https","GET","doubleclick.net"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"https","GET","samsung.com"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"https","GET","accounts.google.com"));
        assertFalse(TrackerBlocklist.shouldBlock(true,true,"https","GET","ads.samsung.com"));
        assertFalse(TrackerBlocklist.shouldBlock(false,false,"https","GET","ads.samsung.com"));
    }

}
