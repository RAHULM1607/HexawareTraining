package com.example.entity;




public class Rider {

    private int riderID;
    private String firstName;
    private String lastName;
    private String phone;

    // Default constructor
    public Rider() {
    }

    // Parameterized constructor
    public Rider(int riderID, String firstName,
                 String lastName, String phone) {
        this.riderID = riderID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }

    // Getters and Setters
    public int getRiderID() {
        return riderID;
    }

    public void setRiderID(int riderID) {
        this.riderID = riderID;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
