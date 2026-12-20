/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.staff;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.Map;

import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.util.WorkingHours;

/**
 *
 * @author youssra67
 */
public class Doctor extends User {

    private String departmentId;
    private String specialty;
    private BigDecimal consultationFee;
    private int slotMinutes;
    private final Map<DayOfWeek, WorkingHours> schedule = new EnumMap<>(DayOfWeek.class);

    public Doctor(String id, String fullName, String username, String passwordHash,
            String phone, String email,
            String departmentId, String specialty,
            BigDecimal consultationFee, int slotMinutes) {
        super(id, fullName, username, passwordHash, phone, email, Role.DOCTOR);
        this.departmentId = departmentId;
        this.specialty = specialty;
        this.consultationFee = consultationFee;
        this.slotMinutes = slotMinutes;
    }

    @Override
    public Doctor copy() {
        Doctor c = new Doctor(getId(), getFullName(), getUsername(), getPasswordHash(),
                getPhone(), getEmail(), departmentId, specialty, consultationFee, slotMinutes);
        schedule.forEach(c::setWorkingHours);   // WorkingHours is immutable, so sharing it is safe
        if (!isActive()) c.deactivate();
        return c;
    }

    public void setWorkingHours(DayOfWeek day, WorkingHours hours) {
        schedule.put(day, hours);
    }

    public void removeWorkingDay(DayOfWeek day) {
        schedule.remove(day);
    }

    public Map<DayOfWeek, WorkingHours> getSchedule() {
        return Map.copyOf(schedule);
    }

    /**
     * Used to reject bookings outside working hours.
     */
    public boolean worksAt(DayOfWeek day, LocalTime time) {
        WorkingHours h = schedule.get(day);
        return h != null && h.contains(time);
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getSpecialty() {
        return specialty;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public int getSlotMinutes() {
        return slotMinutes;
    }

    public void setDepartmentId(String d) {
        this.departmentId = d;
    }

    public void setSpecialty(String s) {
        this.specialty = s;
    }

    public void setConsultationFee(BigDecimal f) {
        this.consultationFee = f;
    }

    public void setSlotMinutes(int m) {
        this.slotMinutes = m;
    }
}
