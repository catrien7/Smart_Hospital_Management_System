
package com.mycompany.smarthospitalmanagmentsystem.domain.clinical;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import com.mycompany.smarthospitalmanagmentsystem.validation.*;

public class Consultation implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String consultationId;
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final LocalDateTime consultationDate;
    private final String chiefComplaint;
    private final String notes;
    private final VitalSigns vitalSigns;
    private final ConsultationStatus status;
    
    public Consultation(
            String consultationId,
            String appointmentId,
            String patientId,
            String doctorId,
            LocalDateTime consultationDate,
            String chiefComplaint,
            String notes,
            VitalSigns vitalSigns,
            ConsultationStatus status) {

        this.consultationId =
                Validator.requiredText(consultationId, "Consultation ID");

        this.appointmentId =
                 Validator.requiredText(appointmentId, "Appointment ID");

        this.patientId =
                 Validator.requiredText(patientId, "Patient ID");

        this.doctorId =
                 Validator.requiredText(doctorId, "Doctor ID");

        this.consultationDate = Objects.requireNonNull(
                consultationDate, "Consultation date cannot be null.");

        this.chiefComplaint =
                 Validator.requiredText(chiefComplaint, "Chief complaint");

        this.notes = notes == null ? "" : notes.trim();

        this.vitalSigns = vitalSigns;
        this.status = Objects.requireNonNull(
        status, "Consultation status cannot be null.");
    }


    public String getConsultationId() {
      return consultationId;
    }

    public String getAppointmentId() {
      return appointmentId;
    }

    public String getPatientId() {
      return patientId;
    }

    public String getDoctorId() {
      return doctorId;
    }

    public LocalDateTime getConsultationDate() {
      return consultationDate;
    }

    public String getChiefComplaint() {
      return chiefComplaint;
    }

    public String getNotes() {
      return notes;
    }

    public VitalSigns getVitalSigns() {
      return vitalSigns;
    }

    public ConsultationStatus getStatus() {
    return status;
    }
    public Consultation withStatus(ConsultationStatus newStatus) {
    return new Consultation(
            consultationId,
            appointmentId,
            patientId,
            doctorId,
            consultationDate,
            chiefComplaint,
            notes,
            vitalSigns,
            newStatus
    );
}

    
}
