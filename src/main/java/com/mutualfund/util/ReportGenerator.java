package com.mutualfund.util;

import com.mutualfund.model.Report;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Exports reports to CSV (opens directly in Excel / Google Sheets)
 */
public final class ReportGenerator {

    private ReportGenerator() { }

    public static void writeCsv(Report report, File file) throws IOException {
        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8.name())) {
            out.print(toCsv(report));
        }
    }

    public static String toCsv(Report report) {
        StringBuilder sb = new StringBuilder();
        sb.append(escape(report.getTitle())).append('\n');
        sb.append(escape("Generated: " + DateUtil.formatDateTime(report.getGeneratedAt()))).append('\n');
        if (report.getSummary() != null) {
            sb.append(escape(report.getSummary())).append('\n');
        }
        sb.append('\n');
        appendRow(sb, report.getColumns());
        for (Object[] row : report.getRows()) {
            appendRow(sb, row);
        }
        return sb.toString();
    }

    private static void appendRow(StringBuilder sb, Object[] values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(values[i] == null ? "" : String.valueOf(values[i])));
        }
        sb.append('\n');
    }

    /**
     * Quote a CSV field when needed (RFC 4180)
     */
    static String escape(String value) {
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }
}
