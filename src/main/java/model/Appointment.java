package model;

import java.time.LocalDate;

/**
 * Κλάση που αναπαριστά ένα ραντεβού μεταξύ ενός ασθενούς και ενός ιατρού.
 */
public class Appointment {
    private Patient patient;
    private Doctor doctor;
    private LocalDate appointmentDate;

    // Constructor
    public Appointment(Patient patient, Doctor doctor, LocalDate appointmentDate) {
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
    }

    // Getters
    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    /**
     * Επιστρέφει τα στοιχεία του ραντεβού σε μορφή String (για servlet ή JSP).
     */
    public String getAppointmentDetails() {
        return "Ραντεβού για τον " + patient.getName()
                + " με τον ιατρό " + doctor.getName()
                + " (" + doctor.getSpecialty() + ") στις " + appointmentDate;
    }
}
