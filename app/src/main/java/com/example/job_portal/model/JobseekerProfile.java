package com.example.job_portal.model;
public class JobseekerProfile {

    public int id;
    public String firstName;
    public String lastName;
    public String dob;
    public String gender;
    public String email;
    public String phone;
    public String address;
    public String currentPosition;
    public String academicQualification;
    public String photoPath;

    // Constructor with all fields
    public JobseekerProfile(int id, String firstName, String lastName, String dob, String gender,
                            String email, String phone, String address,
                            String currentPosition, String academicQualification, String photoPath) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
        this.gender = gender;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.currentPosition = currentPosition;
        this.academicQualification = academicQualification;
        this.photoPath = photoPath;
    }

    // Empty constructor
    public JobseekerProfile() {}

    // Getters and setters inside the class
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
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
    public String getDob() {
        return dob;
    }
    public void setDob(String dob) {
        this.dob = dob;
    }
    public String getGender() {
        return gender;
    }
    public void setGender(String gender) {
        this.gender = gender;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public String getCurrentPosition() {
        return currentPosition;
    }
    public void setCurrentPosition(String currentPosition) {
        this.currentPosition = currentPosition;
    }
    public String getAcademicQualification() {
        return academicQualification;
    }
    public void setAcademicQualification(String academicQualification) {
        this.academicQualification = academicQualification;
    }
    public String getPhotoPath() {
        return photoPath;
    }
    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
}