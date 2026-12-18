/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.report.reportGUI;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
/**
 *
 * @author youssra67
 */
//A table: column names plus rows, The GUI turns it into a JTable or a chart
public final class ReportResult {
    private final String title;
    private final List<String> columns;
    private final List<List<Object>> rows;
    private final String summary;

    public ReportResult(String title, List<String> columns, List<List<Object>> rows, String summary) {
        this.title = title;
        this.columns = List.copyOf(columns);
        List<List<Object>> copy = new ArrayList<>();
        for (List<Object> r : rows) copy.add(Collections.unmodifiableList(new ArrayList<>(r)));
        this.rows = Collections.unmodifiableList(copy);
        this.summary = summary == null ? "" : summary;
    }

    public String getTitle()               { return title; }
    public List<String> getColumns()       { return columns; }
    public List<List<Object>> getRows()    { return rows; }
    public String getSummary()             { return summary; }
    public boolean isEmpty()               { return rows.isEmpty(); }   // for the GUI's empty state

    // Returns a new result sorted by one column. 
    public ReportResult sortedBy(int column, boolean ascending) {
        if (column < 0 || column >= columns.size()) return this;
        List<List<Object>> sorted = new ArrayList<>(rows);
        Comparator<List<Object>> cmp = (a, b) -> compareCells(a.get(column), b.get(column));
        sorted.sort(ascending ? cmp : cmp.reversed());
        return new ReportResult(title, columns, sorted, summary);
    }

    //Returns a new result keeping only rows where any cell contains the text. 
    public ReportResult filtered(String text) {
        if (text == null || text.isBlank()) return this;
        String needle = text.trim().toLowerCase();
        List<List<Object>> kept = rows.stream()
                .filter(r -> r.stream().anyMatch(c -> String.valueOf(c).toLowerCase().contains(needle)))
                .toList();
        return new ReportResult(title, columns, kept, summary);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int compareCells(Object a, Object b) {
        if (a instanceof Comparable ca && b != null && a.getClass() == b.getClass())
            return ca.compareTo(b);
        return String.valueOf(a).compareToIgnoreCase(String.valueOf(b));
    }
}
