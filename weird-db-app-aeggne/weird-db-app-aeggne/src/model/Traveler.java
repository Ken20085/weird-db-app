package model;

public class Traveler {
    private int travelerId;
    private String firstName;
    private String lastName;
    private String contactNumber;
    private String email;
    private String emergencyContactNumber;

    public Traveler() {}

    public Traveler(int travelerId, String firstName, String lastName,
                    String contactNumber, String email, String emergencyContactNumber) {
        this.travelerId = travelerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.contactNumber = contactNumber;
        this.email = email;
        this.emergencyContactNumber = emergencyContactNumber;
    }

    public int getTravelerId() { return travelerId; }
    public void setTravelerId(int travelerId) { this.travelerId = travelerId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getEmergencyContactNumber() { return emergencyContactNumber; }
    public void setEmergencyContactNumber(String emergencyContactNumber) { this.emergencyContactNumber = emergencyContactNumber; }

    @Override
    public String toString() {
        return String.format("Traveler [ID=%d, Name=%s %s, Email=%s]", travelerId, firstName, lastName, email);
    }
}
