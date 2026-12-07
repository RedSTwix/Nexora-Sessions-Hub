package com.rafael.groksessions;

import org.junit.Test;
import static org.junit.Assert.*;

public class TrackerBlocklistTest {
    @Test public void parsesOnlyValidHosts() throws Exception {
        String input = "# attribution\n ADS.Example.com \nads.example.com\n||example.org^\nhttps://example.org/path\n-bad.example.org\nexample.org/path\n";
        java.util.Set<String> hosts = TrackerBlocklist.parseHosts(new java.io.BufferedReader(new java.io.StringReader(input)));
        assertEquals(java.util.Collections.singleton("ads.example.com"), hosts);
    }

    @Test public void blocksOnlyKnownAdvertisingAndAnalyticsSubresourcesWhenEnabled() {
        assertTrue(TrackerBlocklist.shouldBlock(true,false,"https","GET","www.google-analytics.com"));
        assertTrue(TrackerBlocklist.shouldBlock(true,false,"https","HEAD","DOUBLECLICK.NET."));
        assertFalse(TrackerBlocklist.shouldBlock(false,false,"https","GET","doubleclick.net"));
        assertFalse(TrackerBlocklist.shouldBlock(true,true,"https","GET","doubleclick.net"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"https","POST","doubleclick.net"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"file","GET","doubleclick.net"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"https","GET","notdoubleclick.net"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"https","GET","doubleclick.net.example.org"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"https","GET","accounts.google.com"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"https","GET","example.org"));
        assertFalse(TrackerBlocklist.shouldBlock(true,false,"https","GET",null));
    }
}
