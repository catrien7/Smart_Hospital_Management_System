package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.Consultation;
import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.*;

public enum AppointmentStatus {
    BOOKED {
        @Override
        public AppointmentState createState(Appointment a) {
            return new ScheduledState(a);
        }
    }, // Appointment created and confirmed
    CHECKED_IN {
        @Override
        public AppointmentState createState(Appointment a) {
            return new ConfirmedState(a);
        }
    }, // Patient arrived and checked in
    IN_PROGRESS {
        @Override
        public AppointmentState createState(Appointment a) {
            return new InProgressState(a);
        }
    }, // Consultation started
    COMPLETED {
        @Override
        public AppointmentState createState(Appointment a) {
            return new CompletedState(a);
        }
    }, // Consultation finished
    CANCELLED {
        @Override
        public AppointmentState createState(Appointment a) {
            return new CancelledState(a);
        }
    }, //Appointment cancelled
    NO_SHOW {
        @Override
        public AppointmentState createState(Appointment a) {
            return new NoShowState(a);
        }
    }; //Patient did not attend

    public abstract AppointmentState createState(Appointment a);
}
