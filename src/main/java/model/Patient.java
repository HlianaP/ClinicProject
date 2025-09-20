package model;

/**
 * Κλάση που αναπαριστά έναν ασθενή, ο οποίος κληρονομεί από την κλάση Users.
 * Αντικαθιστά τα System.out με επιστρεφόμενα Strings για χρήση σε Servlet.
 */
public class Patient extends Users {
    private final String amka;  // ΑΜΚΑ - δεν μπορεί να αλλάξει

    // Constructor
    public Patient(String username, String password, String name, String surname, String amka) {
        super(username, password, name, surname);
        this.amka = amka;
    }

    public String getAmka() {
        return amka;
    }

    // Επιστρέφει μήνυμα εγγραφής
    public String register() {
        return getName() + " εγγράφηκε επιτυχώς με ΑΜΚΑ: " + amka;
    }

    // Αναζήτηση ραντεβού με συγκεκριμένο γιατρό
    public String searchAppointment(String doctorName) {
        return "Αναζήτηση διαθέσιμων ραντεβού για τον γιατρό: " + doctorName;
    }

    // Αναζήτηση ραντεβού με βάση ειδικότητα
    public String searchSpecialistAppointment(String specialty) {
        return "Αναζήτηση διαθέσιμων ραντεβού για ειδικότητα: " + specialty;
    }

    // Προβολή προγραμματισμένων ραντεβού
    public String viewScheduledAppointments() {
        return "Προγραμματισμένα ραντεβού του " + getName();
    }

    // Προβολή ιστορικού ραντεβού
    public String viewAppointmentHistory() {
        return "Ιστορικό ραντεβού του " + getName();
    }
}
