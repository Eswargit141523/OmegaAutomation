package com.omega.automation.listeners;

import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Builds a flat test case report (target/testcase-report.html and .csv): one row per executed test case with
 * id, module, title, groups, status, duration and failure/skip reason. Retried attempts are not listed.
 */
final class TestCaseReport {

    private record Row(String module, String name, String description, String groups, String status, long ms, String detail) {
    }

    private static final List<Row> ROWS = new ArrayList<>();

    private TestCaseReport() {
    }

    static synchronized void add(ITestResult r, String status) {
        String name = r.getMethod().getMethodName();
        if (r.getParameters().length > 0) {
            name += Arrays.toString(r.getParameters());
        }
        String detail = r.getThrowable() == null || r.getThrowable().getMessage() == null ? ""
                : r.getThrowable().getMessage().replaceAll("\\s*\\R\\s*", " | ");
        if (detail.length() > 500) {
            detail = detail.substring(0, 500) + "...";
        }
        String desc = r.getMethod().getDescription() == null ? "" : r.getMethod().getDescription();
        ROWS.add(new Row(r.getTestClass().getRealClass().getSimpleName(), name, desc,
                String.join(",", r.getMethod().getGroups()), status, r.getEndMillis() - r.getStartMillis(), detail));
    }

    static synchronized void write() {
        try {
            Path dir = Path.of("target");
            Files.createDirectories(dir);
            List<Row> rows = new ArrayList<>(ROWS);
            rows.sort(Comparator.comparing(Row::module).thenComparing(Row::name));
            long pass = rows.stream().filter(x -> x.status.equals("PASS")).count();
            long fail = rows.stream().filter(x -> x.status.equals("FAIL")).count();
            long skip = rows.stream().filter(x -> x.status.equals("SKIP")).count();

            StringBuilder csv = new StringBuilder("id,module,test case,description,groups,status,duration_ms,details\n");
            StringBuilder html = new StringBuilder("<!DOCTYPE html><html><head><meta charset='utf-8'><title>Omega Test Case Report</title><style>"
                    + "body{font-family:Segoe UI,Arial,sans-serif;margin:24px;color:#222}h1{margin-bottom:4px}"
                    + "table{border-collapse:collapse;width:100%;font-size:13px}th,td{border:1px solid #ddd;padding:6px 8px;vertical-align:top;text-align:left}"
                    + "th{background:#f3f4f6}.PASS{color:#0a7d33;font-weight:600}.FAIL{color:#c62828;font-weight:600}.SKIP{color:#b26a00;font-weight:600}"
                    + ".sum span{display:inline-block;margin-right:18px;font-size:15px}</style></head><body>");
            html.append("<h1>Omega Moulding &mdash; Test Case Report</h1><div>Generated ")
                    .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                    .append("</div><p class='sum'><span>Total: <b>").append(rows.size()).append("</b></span><span class='PASS'>Passed: ")
                    .append(pass).append("</span><span class='FAIL'>Failed: ").append(fail).append("</span><span class='SKIP'>Skipped: ")
                    .append(skip).append("</span></p><table><tr><th>ID</th><th>Module</th><th>Test case</th><th>Description</th><th>Groups</th>"
                            + "<th>Status</th><th>Time (ms)</th><th>Details</th></tr>");
            int i = 1;
            for (Row x : rows) {
                String id = String.format("TC-%03d", i++);
                csv.append(String.join(",", q(id), q(x.module), q(x.name), q(x.description), q(x.groups), q(x.status),
                        String.valueOf(x.ms), q(x.detail))).append('\n');
                html.append("<tr><td>").append(id).append("</td><td>").append(esc(x.module)).append("</td><td>").append(esc(x.name))
                        .append("</td><td>").append(esc(x.description)).append("</td><td>").append(esc(x.groups))
                        .append("</td><td class='").append(x.status).append("'>").append(x.status).append("</td><td>").append(x.ms)
                        .append("</td><td>").append(esc(x.detail)).append("</td></tr>");
            }
            html.append("</table></body></html>");
            Files.writeString(dir.resolve("testcase-report.csv"), csv.toString());
            Files.writeString(dir.resolve("testcase-report.html"), html.toString());
        } catch (IOException ignored) {
            // reporting must never break the run
        }
    }

    private static String q(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "'")) + "\"";
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
