package com.mycompany.smarthospitalmanagmentsystem.memento.originator;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.*;;

public class MedicationOriginator implements Originator<Medication>{
private Medication current;

    public MedicationOriginator(Medication medication) {
        this.current = medication;
    }

    @Override
    public Medication saveState() {
        return current;
    }

    @Override
    public void restoreState(Medication savedState) {
        current = savedState;
    }

}
