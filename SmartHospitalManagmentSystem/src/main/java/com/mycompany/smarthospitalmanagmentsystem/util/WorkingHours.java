/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util;
import java.time.LocalTime;
import java.io.Serializable;
/**
 *
 * @author youssra67
 */


public record WorkingHours(LocalTime start, LocalTime end) implements Serializable {
    public WorkingHours {
        if (!start.isBefore(end))
            throw new IllegalArgumentException("start of WorkingHours must be before end");
    }
    public boolean contains(LocalTime t) {
        return !t.isBefore(start) && t.isBefore(end);
    }
}

