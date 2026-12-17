package com.mycompany.smarthospitalmanagmentsystem.memento.originator;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.*;


public class MedicalRecordOriginator implements Originator<MedicalRecord> {

    private MedicalRecord currentRecord;

    public MedicalRecordOriginator(MedicalRecord record) {
        this.currentRecord = record;
    }

    @Override
    public MedicalRecord saveState() {
        return currentRecord;
    }

    @Override
    public void restoreState(MedicalRecord savedState) {
        currentRecord = savedState;
    }
}