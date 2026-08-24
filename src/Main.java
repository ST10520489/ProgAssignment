import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        WardManager wardManager = new WardManager();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("**************************************************");
        System.out.println("WELCOME TO MEDICARE HOSPITAL PATIENT SYSTEM");
        System.out.println("**************************************************");

        while (running) {
            System.out.println("****MAIN MENU****");
            System.out.println("1. Register Patient");
            System.out.println("2. Search Patient by ID");
            System.out.println("3. Update Patient Details");
            System.out.println("4. Delete Patient");
            System.out.println("5. Allocate Bed to Inpatient");
            System.out.println("6. Release Bed");
            System.out.println("7. View Ward Bed Layout (4x5)");
            System.out.println("8. Generate Occupancy & Ward Report");
            System.out.println("9. Sort Patients by Surname");
            System.out.println("10. Exit System");
            System.out.print("Select an option (1-10): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                        //registering a patient
                    case 1:
                        System.out.print("Enter Patient ID: ");
                        String id = scanner.nextLine();
                        System.out.print("Enter First Name: ");
                        String fName = scanner.nextLine();
                        System.out.print("Enter Last Name: ");
                        String lName = scanner.nextLine();
                        System.out.print("Enter Age: ");
                        int age = Integer.parseInt(scanner.nextLine());

                        String gender = "";
                        while (true) {
                            System.out.println("Select Gender:");
                            System.out.println("1. Male");
                            System.out.println("2. Female");
                            System.out.print("Choice: ");

                            String gChoice = scanner.nextLine().trim();
                            if (gChoice.equals("1")) {
                                gender = "Male";
                                break;
                            } else if (gChoice.equals("2")) {
                                gender = "Female";
                                break;
                            } else {
                                System.out.println("Invalid selection! Please enter 1 for Male or 2 for Female.");
                            }
                        }

                        System.out.print("Enter Medical Condition: ");
                        String condition = scanner.nextLine();

                        System.out.println("Select Patient Category:");
                        System.out.println("1. INPATIENT\n2. OUTPATIENT\n3. EMERGENCY");
                        int catChoice = Integer.parseInt(scanner.nextLine());

                        PatientCategory category;
                        if (catChoice == 1) category = PatientCategory.INPATIENT;
                        else if (catChoice == 2) category = PatientCategory.OUTPATIENT;
                        else category = PatientCategory.EMERGENCY;

                        if (category == PatientCategory.INPATIENT) {
                            Inpatient inpatient = new Inpatient(id, fName, lName, age, gender, condition, category, "Unassigned", "Unassigned");
                            wardManager.registerPatient(inpatient);
                        } else {
                            Patient patient = new Patient(id, fName, lName, age, gender, condition, category);
                            wardManager.registerPatient(patient);
                        }
                        break;

                    case 2:
                        System.out.print("Enter Patient ID to Search: ");
                        String searchId = scanner.nextLine();
                        Patient found = wardManager.searchPatientById(searchId);
                        if (found != null) {
                            found.displayDetails();
                        } else {
                            System.out.println("Patient not found.");
                        }
                        break;

                    case 3:
                        System.out.print("Enter Patient ID to Update: ");
                        String upId = scanner.nextLine();
                        System.out.print("Enter New Medical Condition: ");
                        String newCond = scanner.nextLine();
                        System.out.print("Enter New Age: ");
                        int newAge = Integer.parseInt(scanner.nextLine());
                        wardManager.updatePatient(upId, newCond, newAge);
                        break;

                    case 4:
                        System.out.print("Enter Patient ID to Delete: ");
                        String delId = scanner.nextLine();
                        wardManager.deletePatient(delId);
                        break;

                    case 5:
                        System.out.print("Enter Inpatient ID: ");
                        String allocId = scanner.nextLine();

                        Patient allocPatient = wardManager.searchPatientById(allocId);
                        if (allocPatient == null) {
                            System.out.println("Error: Patient ID not found.");
                            break;
                        }
                        if (!(allocPatient instanceof Inpatient)) {
                            System.out.println("Error: Selected patient is not an Inpatient (only Inpatients get beds).");
                            break;
                        }
                        boolean allocated = false;
                        while (!allocated) {
                            wardManager.displayWardLayout();
                            System.out.print("Enter Bed ID (B01 - B20) or type 'CANCEL' to exit: ");
                            String allocBed = scanner.nextLine().trim();

                            if (allocBed.equalsIgnoreCase("CANCEL")) {
                                System.out.println("Bed allocation cancelled.");
                                break;
                            }

                            allocated = wardManager.allocateBed(allocId, allocBed);
                        }
                        break;

                    case 6:
                        System.out.print("Enter Patient ID to Release Bed: ");
                        String relId = scanner.nextLine();
                        wardManager.releaseBedByPatientId(relId);
                        break;

                    case 7:
                        wardManager.displayWardLayout();
                        break;

                    case 8:
                        wardManager.displayOccupancyReport();
                        break;

                    case 9:
                        wardManager.sortPatientsByName();
                        break;

                    case 10:
                        running = false;
                        System.out.println("Exiting System");
                        break;

                    default:
                        System.out.println("Invalid option. Please select 1 through 10.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input error: Please enter a numeric value for menu selections and age fields.");
            }
        }
        scanner.close();
    }
}
