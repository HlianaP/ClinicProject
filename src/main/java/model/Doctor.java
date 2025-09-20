package model;

/**
 * Κλάση που αναπαριστά έναν ιατρό, ο οποίος κληρονομεί από την κλάση Users.
 * Επιστρέφει Strings αντί για System.out για χρήση από servlet.
 */
public class Doctor extends Users {
    private String specialty;

    // Constructor
    public Doctor(String username, String password, String name, String surname, String specialty) {
        super(username, password, name, surname);
        this.specialty = specialty;
    }

    /**
     * Ρυθμίζει τη διαθεσιμότητα του ιατρού για ραντεβού.
     * @param month ο μήνας για τον οποίο δηλώνεται η διαθεσιμότητα
     * @return Μήνυμα με τη διαθεσιμότητα
     */
    public String setAvailability(String month) {
        return getName() + " έχει διαθέσιμα ραντεβού για τον μήνα " + month;
    }

    /**
     * Προβάλλει το πρόγραμμα ραντεβού του ιατρού.
     * @return Μήνυμα με το πρόγραμμα
     */
    public String viewSchedule() {
        return getName() + " - Πρόγραμμα ραντεβού για ειδικότητα: " + specialty;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }
}
