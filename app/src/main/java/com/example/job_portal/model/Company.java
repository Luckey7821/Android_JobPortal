package com.example.job_portal.model;

public class Company {
    private String email;
    private String companyName;
    private String phone;
    private String website;
    private String industry;
    private String companySize;
    private String location;
    private String description;
    private String linkedIn;
    private String facebook;
    private String registrationNumber;
    private String establishedYear;
    private float rating;
    private int ratingCount;
    private boolean isBlocked; // NEW

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(int ratingCount) {
        this.ratingCount = ratingCount;
    }




    // Default constructor
    public Company() {}

    // Parameterized constructor (optional)
    public Company(String email, String companyName, String phone, String website, String industry,
                   String companySize, String location, String description, String linkedIn,
                   String facebook, String registrationNumber, String  establishedYear, float rating,  int ratingCount) {
        this.email = email;
        this.companyName = companyName;
        this.phone = phone;
        this.website = website;
        this.industry = industry;
        this.companySize = companySize;
        this.location = location;
        this.description = description;
        this.linkedIn = linkedIn;
        this.facebook = facebook;
        this.registrationNumber = registrationNumber;
        this.establishedYear = establishedYear;
        this.rating = rating;
        this.ratingCount = ratingCount;
    }


    // Getters and setters for all fields

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getEstablishedYear() {
        return establishedYear;
    }

    public void setEstablishedYear(String establishedYear) {
        this.establishedYear = establishedYear;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getWebsite() {
        return website;
    }
    public void setWebsite(String website) {
        this.website = website;
    }

    public String getIndustry() {
        return industry;
    }
    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getCompanySize() {
        return companySize;
    }
    public void setCompanySize(String companySize) {
        this.companySize = companySize;
    }

    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getLinkedIn() {
        return linkedIn;
    }
    public void setLinkedIn(String linkedIn) {
        this.linkedIn = linkedIn;
    }

    public String getFacebook() {
        return facebook;
    }
    public void setFacebook(String facebook) {
        this.facebook = facebook;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }
    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }



    public float getRating() {
        return rating;
    }
    public void setRating(float rating) {
        this.rating = rating;
    }
}
