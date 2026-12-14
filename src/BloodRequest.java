public class BloodRequest {
    private int id;
    private String patientName;
    private String bloodGroup;
    private int units;
    private String hospital;
    private String phone;
    private String status;

    public BloodRequest(int id, String patientName, String bloodGroup, int units,
                        String hospital, String phone, String status) {
        this.id = id;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.units = units;
        this.hospital = hospital;
        this.phone = phone;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getUnits() {
        return units;
    }

    public String getHospital() {
        return hospital;
    }

    public String getPhone() {
        return phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
