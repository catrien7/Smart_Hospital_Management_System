/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.report.reportGUI;

/**
 *
 * @author youssra67
 */
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;


public record DateRange(LocalDate start, LocalDate end) {
    public DateRange {
        if (start == null || end == null || start.isAfter(end))
            throw new IllegalArgumentException("start must not be after end");
    }

    public boolean contains(LocalDate d)         { return !d.isBefore(start) && !d.isAfter(end); }
    public boolean contains(LocalDateTime dt)    { return contains(dt.toLocalDate()); }

    public static DateRange today(Clock clock) {
        LocalDate t = LocalDate.now(clock);
        return new DateRange(t, t);
    }
    public static DateRange lastDays(int days, Clock clock) {
        LocalDate t = LocalDate.now(clock);
        return new DateRange(t.minusDays(days - 1L), t);
    }
}
