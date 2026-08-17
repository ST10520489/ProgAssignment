public class Bed {
        private String bedId;
        private boolean isOccupied;
        private Inpatient patient; // Null if unoccupied

        public Bed(String bedId) {
            this.bedId = bedId;
            this.isOccupied = false;
            this.patient = null;
        }

        public String getBedId() { return bedId; }
        public boolean isOccupied() { return isOccupied; }
        public Inpatient getPatient() { return patient; }
        public void allocateBed(Inpatient patient) {
            this.patient = patient;
            this.isOccupied = true;
        }

        public void releaseBed() {
            this.patient = null;
            this.isOccupied = false;
        }
    }
