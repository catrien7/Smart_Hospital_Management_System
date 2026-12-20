package com.mycompany.smarthospitalmanagmentsystem.service;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.AppointmentStatus;

import com.mycompany.smarthospitalmanagmentsystem.repository.appointment.AppointmentRepository;

import com.mycompany.smarthospitalmanagmentsystem.service.availability.SlotIterable;
import com.mycompany.smarthospitalmanagmentsystem.staff.Doctor;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AvailabilityService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public AvailabilityService(
        AppointmentRepository appointmentRepository,
        DoctorRepository doctorRepository) {

        this.appointmentRepository = Objects.requireNonNull(appointmentRepository);
        this.doctorRepository = Objects.requireNonNull(doctorRepository);
    }

    // Return all available appointment slots.
    public List<LocalDateTime> getAvailableSlots(
            String doctorId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            int durationMinutes) {

        Objects.requireNonNull(doctorId);
        Objects.requireNonNull(date);
        Objects.requireNonNull(startTime);
        Objects.requireNonNull(endTime);

        LocalDateTime start = date.atTime(startTime);
        LocalDateTime end = date.atTime(endTime);

        SlotIterable slots = new SlotIterable(
            start,
            end,
            durationMinutes
        );

        List<LocalDateTime> availableSlots =
            new ArrayList<>();

        for (LocalDateTime slot : slots) {

            if (isAvailable(
                    doctorId,
                    slot,
                    durationMinutes,
                    null)) {

                availableSlots.add(slot);
            }
        }

        return availableSlots;
    }

    // Check whether a specific time is available.
    public boolean isAvailable(
            String doctorId,
            LocalDateTime start,
            int durationMinutes,
            String excludedAppointmentId) {

        Objects.requireNonNull(doctorId);
        Objects.requireNonNull(start);

        if (durationMinutes <= 0) {
            throw new IllegalArgumentException(
                "Duration must be positive."
            );
        }

        LocalDateTime end = start.plusMinutes(durationMinutes);

        Doctor doctor = doctorRepository.findById(doctorId)
        .orElseThrow(() -> new IllegalArgumentException("Doctor not found."));

        LocalTime startTime = start.toLocalTime();  
        LocalTime endTime = end.toLocalTime();  

        if (!doctor.worksAt(start.getDayOfWeek(), startTime) || !doctor.worksAt(start.getDayOfWeek(), endTime.minusNanos(1))) {  
            return false;   
        }   

        List<Appointment> appointments =
            appointmentRepository.findByDoctorId(doctorId);

        for (Appointment appointment : appointments) {

            if (appointment.getId().equals(excludedAppointmentId)) {
                continue;
            }

            if (!blocksSlot(appointment.getStatus())) {
                continue;
            }

            LocalDateTime existingStart =
                appointment.getDateTime();

            LocalDateTime existingEnd =
                existingStart.plusMinutes(
                    appointment.getDurationMinutes()
                );

            boolean overlaps =
                start.isBefore(existingEnd)
                && end.isAfter(existingStart);

            if (overlaps) {
                return false;
            }
        }

        return true;
    }

    private boolean blocksSlot(AppointmentStatus status) {

        return status != AppointmentStatus.CANCELLED
            && status != AppointmentStatus.NO_SHOW;
    }
}