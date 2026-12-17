package com.mycompany.smarthospitalmanagmentsystem.memento.originator;

public interface Originator<M> {

    M saveState();

    void restoreState(M savedState);
}