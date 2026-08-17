import java.util.ArrayList;
import java.util.Comparator;

public class WardManager {
        private ArrayList<Patient> patientList;
        private Bed[][] wardGrid; // 4x5 2D Array for 20 beds

        public WardManager() {
            patientList = new ArrayList<>();
            wardGrid = new Bed[4][5];
            initializeWard();
        }
        private void initializeWard() {
            int bedCounter = 1;
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 5; j++) {
                    String bedId = String.format("B%02d", bedCounter++);
                    wardGrid[i][j] = new Bed(bedId);
                }
            }
        }
        public boolean registerPatient(Patient patient) {
            // Prevents duplication of Patient IDs
            if (searchPatientById(patient.getPatientId()) != null) {
                System.out.println("Error: Patient ID " + patient.getPatientId() + " already exists!");
                return false;
            }
            patientList.add(patient);
            System.out.println("Patient registered successfully.");
            return true;
        }
        public Patient searchPatientById(String patientId) {
            for (Patient p : patientList) {
                if (p.getPatientId().equalsIgnoreCase(patientId)) {
                    return p;
                }
            }
            return null;
        }
        public boolean updatePatient(String patientId, String newCondition, int newAge) {
            Patient p = searchPatientById(patientId);
            if (p != null) {
                p.setMedicalCondition(newCondition);
                p.setAge(newAge);
                System.out.println("Patient details updated successfully.");
                return true;
            }
            System.out.println("Patient not found.");
            return false;
        }
        public boolean deletePatient(String patientId) {
            Patient p = searchPatientById(patientId);
            if (p != null) {
                // If patient is in a bed, release bed first
                if (p instanceof Inpatient) {
                    releaseBedByPatientId(patientId);
                }
                patientList.remove(p);
                System.out.println("Patient removed from system.");
                return true;
            }
            System.out.println("Patient not found.");
            return false;
        }

    public boolean allocateBed(String patientId, String bedId) {
        Patient p = searchPatientById(patientId);

        if (p == null) {
            System.out.println("Error: Patient ID not found.");
            return false;
        }

        if (!(p instanceof Inpatient)) {
            System.out.println("Error: Only Inpatients can be allocated a bed!");
            return false;
        }
        Inpatient inpatient = (Inpatient) p;

        if (inpatient.getBedNumber() != null &&
                !inpatient.getBedNumber().equalsIgnoreCase("Unassigned")) {
            System.out.println("Error: Patient " + inpatient.getFirstName() + " " + inpatient.getLastName() +
                    " already has Bed " + inpatient.getBedNumber() + " allocated!");
            System.out.println("Please release their current bed first before re-allocating.");
            return false;
        }

        if (getOccupiedBedCount() >= 20) {
            System.out.println("Error: Ward is at full capacity (20/20 beds allocated).");
            return false;
        }

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                Bed bed = wardGrid[i][j];
                if (bed.getBedId().equalsIgnoreCase(bedId)) {
                    if (bed.isOccupied()) {
                        System.out.println("Error: Bed " + bedId + " is already occupied by another patient!");
                        return false;
                    }
                    bed.allocateBed(inpatient);
                    inpatient.setBedNumber(bed.getBedId());
                    inpatient.setWardNumber("Ward A");
                    System.out.println("Success: Bed " + bed.getBedId() + " allocated to " +
                            inpatient.getFirstName() + " " + inpatient.getLastName() + ".");
                    return true;
                }
            }
        }

        System.out.println("Error: Bed ID '" + bedId + "' does not exist (valid options: B01 - B20).");
        return false;
    }
    public boolean releaseBedByPatientId(String patientId) {
        Patient p = searchPatientById(patientId);
        if (p == null) {
            System.out.println("Error: Patient not found.");
            return false;
        }
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                Bed bed = wardGrid[i][j];
                if (bed.isOccupied() && bed.getPatient().getPatientId().equalsIgnoreCase(patientId)) {
                    bed.releaseBed();

                    if (p instanceof Inpatient) {
                        Inpatient inpatient = (Inpatient) p;
                        inpatient.setBedNumber("Unassigned");
                        inpatient.setWardNumber("Unassigned");
                    }
                    System.out.println("Success: Bed released for patient ID: " + patientId);
                    return true;
                }
            }
        }
        System.out.println("Error: No allocated bed found for patient ID: " + patientId);
        return false;
    }
        public void displayWardLayout() {
            System.out.println("****4x5 WARD BED LAYOUT****");
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 5; j++) {
                    Bed bed = wardGrid[i][j];
                    String status = bed.isOccupied() ? "[X " + bed.getBedId() + "]" : "[  " + bed.getBedId() + "]";
                    System.out.print(status + "  ");
                }
                System.out.println();
            }
        }
        public int getOccupiedBedCount() {
            int count = 0;
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 5; j++) {
                    if (wardGrid[i][j].isOccupied()) count++;
                }
            }
            return count;
        }
        public double calculateOccupancyPercentage() {
            return ((double) getOccupiedBedCount() / 20.0) * 100.0;
        }
    public void sortPatientsByName() {
        if (patientList.isEmpty()) {
            System.out.println("No registered patients found to sort.");
            return;
        }
        patientList.sort(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER));

        System.out.println("****************************************************************************************");
        System.out.println("REGISTERED PATIENTS (SORTED BY SURNAME)");
        System.out.println("****************************************************************************************");

        for (Patient p : patientList) {
            p.displayDetails();
            System.out.println("************************************************************************************");
        }
    }

        public void displayOccupancyReport() {
            System.out.println("****WARD OCCUPANCY REPORT****");
            System.out.println("Total Beds: 20");
            System.out.println("Occupied Beds: " + getOccupiedBedCount());
            System.out.println("Available Beds: " + (20 - getOccupiedBedCount()));
            System.out.printf("Occupancy Percentage: %.2f%%\n", calculateOccupancyPercentage());
        }
        public ArrayList<Patient> getPatientList() { return patientList; }
    }

