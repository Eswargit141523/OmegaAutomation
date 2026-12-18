package com.omega.automation.utils;

import com.omega.automation.config.ConfigReader;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.regex.Pattern;

/**
 * Generic defect detector run against whatever page the browser is on.
 * "defects" fail a test; "warnings" (accessibility / SEO hygiene) are reported but do not fail.
 */
public final class PageHealthChecker {

    private static final Pattern ERROR_TEXT = Pattern.compile(
            "(?i)(page not found|internal server error|whitelabel error|http status [45]\\d\\d|"
                    + "an unexpected error|stack ?trace|exception in thread|nullpointerexception|sqlexception|"
                    + "service unavailable|bad gateway)");

    private static final String SCRIPT = """
            const vis = e => !!(e.offsetWidth || e.offsetHeight || e.getClientRects().length);
            const imgs = [...document.images];
            const ids = {};
            document.querySelectorAll('[id]').forEach(e => { ids[e.id] = (ids[e.id] || 0) + 1; });
            const nav = performance.getEntriesByType('navigation')[0];
            return {
              title: document.title || '',
              lang: document.documentElement.lang || '',
              viewport: !!document.querySelector('meta[name=viewport]'),
              description: !!document.querySelector('meta[name=description]'),
              h1: document.querySelectorAll('h1').length,
              brokenImages: imgs.filter(i => i.complete && i.naturalWidth === 0 && i.src && !i.src.startsWith('data:') && vis(i)).map(i => i.src),
              noAlt: imgs.filter(i => !i.hasAttribute('alt') && vis(i)).map(i => i.src),
              dupIds: Object.keys(ids).filter(k => k && ids[k] > 1),
              unlabeled: [...document.querySelectorAll('input:not([type=hidden]):not([type=submit]):not([type=button]):not([type=image]),select,textarea')]
                  .filter(e => vis(e) && !(e.labels && e.labels.length) && !e.getAttribute('aria-label') && !e.getAttribute('title') && !e.placeholder)
                  .map(e => e.tagName + '#' + e.id + '[name=' + e.name + ']'),
              mixed: performance.getEntriesByType('resource').map(r => r.name).filter(n => n.startsWith('http:')),
              loadMs: nav ? Math.round(nav.loadEventEnd) : -1,
              body: (document.body ? document.body.innerText : '').slice(0, 8000)
            };
            """;

    private PageHealthChecker() {
    }

    public static final class Result {
        public final List<String> defects = new ArrayList<>();
        public final List<String> warnings = new ArrayList<>();
        public long loadMs;

        public boolean clean() {
            return defects.isEmpty();
        }
    }

    @SuppressWarnings("unchecked")
    public static Result check(WebDriver driver) {
        Result r = new Result();
        String url = driver.getCurrentUrl();
        Map<String, Object> m = (Map<String, Object>) ((JavascriptExecutor) driver).executeScript(SCRIPT);

        String title = str(m.get("title"));
        Object ct = ((JavascriptExecutor) driver).executeScript("return document.contentType;");
        Object pdfEmbed = ((JavascriptExecutor) driver).executeScript(
                "return !!document.querySelector('embed[type*=\"pdf\" i], embed[src*=\"pdf\" i], object[type*=\"pdf\" i]')"
                        + " || (document.body && document.body.children.length === 1 && document.body.children[0].tagName === 'EMBED');");
        if (url.toLowerCase().contains(".pdf") || String.valueOf(ct).toLowerCase().contains("pdf")
                || Boolean.TRUE.equals(pdfEmbed)) {
            // browser PDF viewer: no HTML title / DOM to validate
        } else if (title.isBlank()) {
            r.defects.add("Empty <title>");
        } else if (title.matches("(?i).*(404|not found|error).*")) {
            r.defects.add("Error-looking page title: '" + title + "'");
        }
        java.util.regex.Matcher em = ERROR_TEXT.matcher(str(m.get("body")));
        if (em.find()) {
            r.defects.add("Error text visible on page: '" + em.group() + "'");
        }
        list(m, "brokenImages").forEach(s -> r.defects.add("Broken image: " + s));
        list(m, "mixed").forEach(s -> r.defects.add("Mixed content (http resource on https page): " + s));

        Number load = (Number) m.get("loadMs");
        r.loadMs = load == null ? -1 : load.longValue();
        int threshold = ConfigReader.getInt("page.load.threshold.ms", 5000);
        if (r.loadMs > threshold) {
            r.defects.add("Slow page load: " + r.loadMs + " ms (threshold " + threshold + " ms)");
        }

        for (String e : consoleErrors()) {
            r.defects.add("Console error: " + e);
        }

        if (str(m.get("lang")).isBlank()) {
            r.warnings.add("<html> has no lang attribute");
        }
        if (!Boolean.TRUE.equals(m.get("viewport"))) {
            r.warnings.add("Missing meta viewport");
        }
        if (!Boolean.TRUE.equals(m.get("description"))) {
            r.warnings.add("Missing meta description");
        }
        Number h1 = (Number) m.get("h1");
        if (h1 != null && h1.intValue() == 0) {
            r.warnings.add("No <h1> heading");
        }
        list(m, "noAlt").forEach(s -> r.warnings.add("Image without alt attribute: " + s));
        list(m, "dupIds").forEach(s -> r.warnings.add("Duplicate element id: " + s));
        list(m, "unlabeled").forEach(s -> r.warnings.add("Form control without label/aria-label: " + s));

        if (!r.defects.isEmpty() || !r.warnings.isEmpty()) {
            r.warnings.add(0, "Checked URL: " + url);
        }
        return r;
    }

    private static List<String> consoleErrors() {
        List<String> out = new ArrayList<>();
        String[] ignore = ConfigReader.get("console.ignore").split(",");
        try {
            WebDriver d = com.omega.automation.driver.DriverFactory.get();
            for (LogEntry e : d.manage().logs().get(LogType.BROWSER)) {
                if (e.getLevel().intValue() >= Level.SEVERE.intValue()) {
                    String msg = e.getMessage();
                    boolean skip = false;
                    for (String ig : ignore) {
                        if (!ig.isBlank() && msg.toLowerCase().contains(ig.trim().toLowerCase())) {
                            skip = true;
                        }
                    }
                    if (!skip) {
                        out.add(msg.length() > 300 ? msg.substring(0, 300) + "..." : msg);
                    }
                }
            }
        } catch (Exception ignored) {
            // browser does not expose console logs (e.g. Firefox)
        }
        return out;
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString();
    }

    @SuppressWarnings("unchecked")
    private static List<String> list(Map<String, Object> m, String key) {
        Object o = m.get(key);
        return o == null ? List.of() : (List<String>) o;
    }
}
