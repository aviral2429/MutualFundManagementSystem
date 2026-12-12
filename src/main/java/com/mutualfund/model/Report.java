package com.mutualfund.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * A generated tabular report (title, column headers, rows) that can be shown
 * in a table or exported to CSV.
 */
public class Report {
    private final String title;
    private final String[] columns;
    private final List<Object[]> rows = new ArrayList<>();
    private final Date generatedAt = new Date();
    private String summary;

    public Report(String title, String... columns) {
        this.title = title;
        this.columns = columns;
    }

    public void addRow(Object... values) {
        if (values.length != columns.length) {
            throw new IllegalArgumentException("Expected " + columns.length + " values, got " + values.length);
        }
        rows.add(values);
    }

    public String getTitle() { return title; }
    public String[] getColumns() { return columns; }
    public List<Object[]> getRows() { return rows; }
    public Date getGeneratedAt() { return generatedAt; }
    public int getRowCount() { return rows.size(); }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    @Override
    public String toString() {
        return title + " (" + rows.size() + " rows)";
    }
}
