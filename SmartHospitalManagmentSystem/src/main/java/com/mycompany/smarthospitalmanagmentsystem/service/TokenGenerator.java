package com.mycompany.smarthospitalmanagmentsystem.service;

//import com.mycompany.smarthospitalmanagmentsystem.service.QueueService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TokenGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private LocalDate currentDate;
    private int counter;

    public TokenGenerator() {
        currentDate = LocalDate.now();
        counter = 0;
    }

    public synchronized String generateToken() {

        LocalDate today = LocalDate.now();

        // Reset the counter when a new day starts.
        if (!today.equals(currentDate)) {
            currentDate = today;
            counter = 0;
        }

        counter++;

        return "Q-" +
                today.format(DATE_FORMAT) +
                "-" +
                String.format("%03d", counter);
    }
}
