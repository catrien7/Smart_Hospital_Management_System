/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package staff;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.Map;
import util.*;

/**
 *
 * @author youssra67
 */
public class Doctor extends User {

    private String departmentId;
    private Department department;
    private String specialty;
    private BigDecimal consultationFee;
    private int slotMinutes;
    private final Map<DayOfWeek, WorkingHours> schedule = new EnumMap<>(DayOfWeek.class);

    public Doctor(String id, String fullName, String username, String passwordHash,
            String phone, String email,
            Department department, String specialty,
            BigDecimal consultationFee, int slotMinutes) {
        super(id, fullName, username, passwordHash, phone, email, Role.DOCTOR);
        this.department = department;
        this.specialty = specialty;
        this.consultationFee = consultationFee;
        this.slotMinutes = slotMinutes;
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
