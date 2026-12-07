package com.rafael.groksessions;

import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class BrowserPrivacyControlsTest {
    @Test public void bundledCommercialAdvertisingHostsAreValid() throws Exception {
        java.nio.file.Path path = java.nio.file.Paths.get("src/main/res/raw/commercial_ad_hosts.txt");
        try (java.io.BufferedReader reader = java.nio.file.Files.newBufferedReader(path)) {
            java.util.Set<String> hosts = TrackerBlocklist.parseHosts(reader);
            assertTrue("Reviewed list must not be empty", hosts.size() >= 11);
            assertTrue("Reviewed list exceeds approved scope", hosts.size() <= 23);
            assertFalse(hosts.contains("samsung.com"));
            assertFalse(hosts.contains("accounts.google.com"));
        }
    }

    @Test public void cookiePreferenceIsExplicitAndAppWide() {
        Context context = RuntimeEnvironment.getApplication();
        context.getSharedPreferences("browser_privacy", Context.MODE_PRIVATE).edit().clear().commit();
        assertFalse(BrowserPrivacyControls.blocksThirdPartyCookies(context));
        BrowserPrivacyControls.setBlockThirdPartyCookies(context, true);
        assertTrue(BrowserPrivacyControls.blocksThirdPartyCookies(context.getApplicationContext()));
        BrowserPrivacyControls.setBlockThirdPartyCookies(context, false);
        assertFalse(BrowserPrivacyControls.blocksThirdPartyCookies(context));
    }
}
