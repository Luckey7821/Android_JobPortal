package com.example.job_portal.model;

public class CompanyProfile {
    private String name;
    private String email; // Read-only
    private String phone;
    private String location;
    private String imageUri; // Local image path or URI

    public CompanyProfile() {}

    public CompanyProfile(String name, String email, String phone, String location, String imageUri) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.location = location;
        this.imageUri = imageUri;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
}
