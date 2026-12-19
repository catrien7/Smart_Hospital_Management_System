package com.mycompany.smarthospitalmanagmentsystem.domain.clinical;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import com.mycompany.smarthospitalmanagmentsystem.validation.Validator;
import java.io.Serializable;

public class MedicalRecord implements Serializable {

  private static final long serialVersionUID = 1L; 
private final String recordId; 
private final String patientId;
private final List<String> allergies;
private final List<String> chronicConditions;  
private final String medicalNotes;
private final LocalDateTime createdAt;
private final LocalDateTime updatedAt;

public MedicalRecord(
        String recordId,
        String patientId,
        List<String> allergies,
        List<String> chronicConditions,
        String medicalNotes,
        LocalDateTime createdAt) {

    this(recordId, patientId, allergies, chronicConditions,
            medicalNotes, createdAt, createdAt);
}



public MedicalRecord(
    String recordId,
    String patientID, 
    List<String> allergies, 
    List<String> chronicConditions, 
    String medicalNotes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {


  this.recordId =Validator.requiredText(recordId,"Record ID");
  this.patientId = Validator.requiredText(patientID,"patient ID");
  this.allergies = Validator.validatedTextList(allergies, "allergies");
  this.chronicConditions = Validator.validatedTextList(chronicConditions, "chronic conditions"); 
  this.medicalNotes = Validator.requiredText(medicalNotes,"medical notes");
  this.createdAt = Objects.requireNonNull(createdAt, "the creation date cannot be null.");
  this.updatedAt =Objects.requireNonNull(updatedAt, "the creation date cannot be null.");
  if (updatedAt.isBefore(createdAt)) {
    throw new IllegalArgumentException(
            "Update date cannot be before creation date.");
}
}









public String getRecordId() {
  return recordId;
}


public String getPatientId() {
  return patientId;
}



public List<String> getAllergies() {
  return allergies;
}



public List<String> getChronicConditions() {
  return chronicConditions;
}



public String getMedicalNotes() {
  return medicalNotes;
}


public LocalDateTime getCreatedAt() {
  return createdAt;
}


public LocalDateTime getUpdatedAt() {
  return updatedAt;
}
public MedicalRecord updateMedicalRecord(
        List<String> updatedAllergies,
        List<String> updatedChronicConditions,
        String updatedMedicalNotes,
        LocalDateTime updateDate) {

    return new MedicalRecord(
            recordId,
            patientId,
            updatedAllergies,
            updatedChronicConditions,
            updatedMedicalNotes,
            createdAt,
            updateDate
    );
}
}
