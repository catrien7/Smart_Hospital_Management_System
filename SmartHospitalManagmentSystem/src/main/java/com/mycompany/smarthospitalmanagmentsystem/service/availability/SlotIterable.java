package com.mycompany.smarthospitalmanagmentsystem.service.availability;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SlotIterable implements Iterable<LocalDateTime> {

    private final LocalDateTime start;
    private final LocalDateTime end;
    private final int durationMinutes;

    public SlotIterable(LocalDateTime start, LocalDateTime end, int durationMinutes) {

        if (start == null || end == null) {
            throw new NullPointerException(
                "Start and end cannot be null."
            );
        }

        if (!start.isBefore(end)) {
            throw new IllegalArgumentException(
                "Start must be before end."
            );
        }

        if (durationMinutes <= 0) {
            throw new IllegalArgumentException(
                "Duration must be positive."
            );
        }

        this.start = start;
        this.end = end;
        this.durationMinutes = durationMinutes;
    }

    @Override
    public Iterator<LocalDateTime> iterator() {

        return new Iterator<LocalDateTime>() {

            private LocalDateTime current = start;

            @Override
            public boolean hasNext() {
                return !current.plusMinutes(durationMinutes).isAfter(end);
            }

            @Override
            public LocalDateTime next() {

                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                LocalDateTime result = current;
                current = current.plusMinutes(durationMinutes);
                
                return result;
            }
        };
    }
}