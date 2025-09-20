package model;

/** Κλάση που αναπαριστά έναν διαχειριστή, ο οποίος κληρονομεί από την κλάση Users. */

public class Admin extends Users {

    // Constructor
    public Admin(String username, String password, String name, String surname) {
        super(username, password, name, surname);
    }

    public String addDoctor(String username, String password, String name, String surname, String specialty) {
        Doctor doctor = new Doctor(username, password, name, surname, specialty);
        return "Ο ιατρός " + doctor.getName() + " προστέθηκε στο σύστημα με ειδικότητα: " + doctor.getSpecialty();
    }
}
