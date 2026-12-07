package com.rafael.groksessions;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Small, conservative opt-in list of advertising and analytics hosts. */
final class TrackerBlocklist {
    private static final Set<String> HOSTS = new HashSet<>(Arrays.asList(
            "google-analytics.com",
            "googlesyndication.com",
            "doubleclick.net",
            "scorecardresearch.com"
    ));

    private static volatile Set<String> commercialHosts = java.util.Collections.emptySet();

    private TrackerBlocklist() {}

    static synchronized void loadCommercialHosts(android.content.Context context) {
        if (!commercialHosts.isEmpty()) return;
        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(context.getResources().openRawResource(R.raw.commercial_ad_hosts),
                        java.nio.charset.StandardCharsets.UTF_8))) {
            Set<String> parsed = parseHosts(reader);
            if (!parsed.isEmpty()) commercialHosts = java.util.Collections.unmodifiableSet(parsed);
        } catch (java.io.IOException | android.content.res.Resources.NotFoundException ignored) {
            // Original curated list remains available.
        }
    }

    static Set<String> parseHosts(java.io.BufferedReader reader) throws java.io.IOException {
        Set<String> hosts = new HashSet<>();
        String line;
        while ((line = reader.readLine()) != null) {
            String host = line.trim().toLowerCase(Locale.ROOT);
            if (host.length() <= 253 && host.matches("(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,63}")) {
                hosts.add(host);
            }
        }
        return hosts;
    }

    static int hostCount() {
        Set<String> total = new HashSet<>(HOSTS);
        total.addAll(commercialHosts);
        return total.size();
    }

    static boolean shouldBlock(boolean enabled, boolean mainFrame, String scheme, String method, String host) {
        if (!enabled || mainFrame || host == null || scheme == null || method == null) return false;
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return false;
        if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) return false;
        String normalized = host.toLowerCase(Locale.ROOT);
        if (normalized.endsWith(".")) normalized = normalized.substring(0, normalized.length() - 1);
        String candidate = normalized;
        while (!candidate.isEmpty()) {
            if (HOSTS.contains(candidate) || commercialHosts.contains(candidate)) return true;
            int dot = candidate.indexOf('.');
            if (dot < 0) break;
            candidate = candidate.substring(dot + 1);
        }
        return false;
    }
}
