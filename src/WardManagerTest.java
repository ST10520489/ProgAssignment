import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WardManagerTest {
    private WardManager manager;
    private Inpatient inpatient1;
    private Patient outpatient1;

    @BeforeEach
     void setUp() {
        manager = new WardManager();
        inpatient1 = new Inpatient("P001", "John", "Doe", 30, "Male", "Flu", PatientCategory.INPATIENT, "Unassigned", "Unassigned");
        outpatient1 = new Patient("P002", "Jane", "Smith", 25, "Female", "Routine Checkup", PatientCategory.OUTPATIENT);
    }
    @Test
    void testRegisterPatient() {
        assertTrue(manager.registerPatient(inpatient1));
        assertEquals(1, manager.getPatientList().size());
    }
    @Test
    void testSearchPatient() {
        manager.registerPatient(inpatient1);
        Patient found = manager.searchPatientById("P001");
        assertNotNull(found);
        assertEquals("John", found.getFirstName());
    }
    @Test
    void testUpdatePatient() {
        manager.registerPatient(inpatient1);
        boolean updated = manager.updatePatient("P001", "Recovered", 31);
        assertTrue(updated);
        assertEquals("Recovered", inpatient1.getMedicalCondition());
        assertEquals(31, inpatient1.getAge());
    }
    @Test
    void testDeletePatient() {
        manager.registerPatient(inpatient1);
        assertTrue(manager.deletePatient("P001"));
        assertNull(manager.searchPatientById("P001"));
    }
    @Test
    void testAllocateBed() {
        manager.registerPatient(inpatient1);
        assertTrue(manager.allocateBed("P001", "B01"));
        assertEquals(1, manager.getOccupiedBedCount());
    }
    @Test
    void testReleaseBed() {
        manager.registerPatient(inpatient1);
        manager.allocateBed("P001", "B01");
        assertTrue(manager.releaseBedByPatientId("P001"));
        assertEquals(0, manager.getOccupiedBedCount());
    }
    @Test
    void testPreventDuplicatePatientId() {
        manager.registerPatient(inpatient1);
        Inpatient duplicate = new Inpatient("P001", "Duplicate", "User", 40, "Male", "Cold", PatientCategory.INPATIENT, "Unassigned", "Unassigned");
        assertFalse(manager.registerPatient(duplicate));
    }
    @Test
    void testPreventAllocatingOccupiedBed() {
        Inpatient inpatient2 = new Inpatient("P003", "Alice", "Brown", 28, "Female", "Fever", PatientCategory.INPATIENT, "Unassigned", "Unassigned");
        manager.registerPatient(inpatient1);
        manager.registerPatient(inpatient2);
        manager.allocateBed("P001", "B01");
        assertFalse(manager.allocateBed("P003", "B01"));
    }
    @Test
    void testPreventMultipleBedsForSamePatient() {
        manager.registerPatient(inpatient1);
        manager.allocateBed("P001", "B01");
        assertFalse(manager.allocateBed("P001", "B02"));
    }
    @Test
    void testPreventOutpatientBedAllocation() {
        manager.registerPatient(outpatient1);
        assertFalse(manager.allocateBed("P002", "B01"));
    }
    @Test
    void testFullWardCapacity() {
        for (int i = 1; i <= 20; i++) {
            String id = "P" + String.format("%03d", i);
            Inpatient p = new Inpatient(id, "Patient", "Num" + i, 20 + i, "Male", "Condition", PatientCategory.INPATIENT, "Unassigned", "Unassigned");
            manager.registerPatient(p);
            String bedId = String.format("B%02d", i);
            manager.allocateBed(id, bedId);
        }
        Inpatient extra = new Inpatient("P021", "Extra", "Patient", 30, "Female", "Condition", PatientCategory.INPATIENT, "Unassigned", "Unassigned");
        manager.registerPatient(extra);
        assertFalse(manager.allocateBed("P021", "B01"));
    }
    @Test
    void testSortPatientsBySurname() {
        Inpatient zPatient = new Inpatient("P003", "Adam", "Zebra", 22, "Male", "None", PatientCategory.INPATIENT, "Unassigned", "Unassigned");
        manager.registerPatient(zPatient);
        manager.registerPatient(inpatient1);
        manager.sortPatientsByName();

        assertEquals("Doe", manager.getPatientList().get(0).getLastName());
        assertEquals("Zebra", manager.getPatientList().get(1).getLastName());
    }
}