package com.mycompany.smarthospitalmanagmentsystem.memento.originator;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Prescription;

public class PrescriptionOriginator implements Originator<Prescription>{
private Prescription current;

    public PrescriptionOriginator(Prescription prescription) {
        this.current = prescription;
    }

    @Override
    public Prescription saveState() {
        return current;
    }

    @Override
    public void restoreState(Prescription savedState) {
        current = savedState;
    }

}

