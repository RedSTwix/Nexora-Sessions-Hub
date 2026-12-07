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

    private static final String URL = "https://nexora-isolation.invalid/";
    private void ui(Runnable r) { InstrumentationRegistry.getInstrumentation().runOnMainSync(r); }
    private void await(CountDownLatch l) throws InterruptedException {
        assertTrue("WebView callback timeout",l.await(15,TimeUnit.SECONDS));
    }
    private WebView open(String name) throws InterruptedException {
        AtomicReference<WebView> ref = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        ui(() -> {
            WebView v = new WebView(InstrumentationRegistry.getInstrumentation().getTargetContext());
            WebViewCompat.setProfile(v,name);
            v.getSettings().setJavaScriptEnabled(true);
            v.getSettings().setDomStorageEnabled(true);
            v.setWebViewClient(new WebViewClient() {
                @Override public void onPageFinished(WebView view,String url) { done.countDown(); }
            });
            ref.set(v);
            v.loadDataWithBaseURL(URL,"<html><body>Test</body></html>","text/html","UTF-8",null);
        });
        try { await(done); return ref.get(); }
        catch (InterruptedException | AssertionError e) { close(ref.get()); throw e; }
    }
    private String eval(WebView v,String js) throws InterruptedException {
        AtomicReference<String> ref = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        ui(() -> v.evaluateJavascript(js,value -> { ref.set(value); done.countDown(); }));
        await(done); return ref.get();
    }
    private void close(WebView v) { if(v!=null) ui(v::destroy); }
    @Test public void profilesKeepDataSeparate() throws Exception {
        assertTrue(WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE));
        String a="test_"+UUID.randomUUID(), b="test_"+UUID.randomUUID();
        WebView x=null,y=null,z=null;
        try {
            x=open(a); y=open(b);
            eval(x,"document.cookie='nexora_test=A; path=/; secure'; localStorage.setItem('test','A')");
            assertEquals("\"nexora_test=A\"",eval(x,"document.cookie"));
            assertEquals("\"\"",eval(y,"document.cookie"));
            assertEquals("null",eval(y,"localStorage.getItem('test')"));
            eval(y,"document.cookie='nexora_test=B; path=/; secure'; localStorage.setItem('test','B')");
            assertEquals("\"nexora_test=A\"",eval(x,"document.cookie"));
            assertEquals("\"nexora_test=B\"",eval(y,"document.cookie"));
            assertEquals("\"A\"",eval(x,"localStorage.getItem('test')"));
            assertEquals("\"B\"",eval(y,"localStorage.getItem('test')"));
            z=open(a);
            assertEquals("\"A\"",eval(z,"localStorage.getItem('test')"));
        } finally {
            close(z); close(y); close(x);
            ui(() -> { ProfileStore.getInstance().deleteProfile(a); ProfileStore.getInstance().deleteProfile(b); });
        }
    }
}
