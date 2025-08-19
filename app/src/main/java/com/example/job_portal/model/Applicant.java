package com.example.job_portal.model;

public class Applicant {
    public String email;
    public String status;
    public String coverLetter;

    public String name;
    public String motherName;
    public String fatherName;
    public String phone;
    public String presentAddress;
    public String permanentAddress;
    public String educationBackground;
    public String skill;
    public String workExperience;
    public String currentPosition;
    public String projectUrl;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMotherName() {
        return motherName;
    }

    public void setMotherName(String motherName) {
        this.motherName = motherName;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPresentAddress() {
        return presentAddress;
    }

    public void setPresentAddress(String presentAddress) {
        this.presentAddress = presentAddress;
    }

    public String getPermanentAddress() {
        return permanentAddress;
    }

    public void setPermanentAddress(String permanentAddress) {
        this.permanentAddress = permanentAddress;
    }

    public String getEducationBackground() {
        return educationBackground;
    }

    public void setEducationBackground(String educationBackground) {
        this.educationBackground = educationBackground;
    }

    public String getSkill() {
        return skill;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public String getWorkExperience() {
        return workExperience;
    }

    public void setWorkExperience(String workExperience) {
        this.workExperience = workExperience;
    }

    public String getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(String currentPosition) {
        this.currentPosition = currentPosition;
    }

    public String getProjectUrl() {
        return projectUrl;
    }

    public void setProjectUrl(String projectUrl) {
        this.projectUrl = projectUrl;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }

    public Applicant(String email, String status, String coverLetter,  String name, String motherName, String fatherName,
                     String phone, String presentAddress, String permanentAddress,
                     String educationBackground, String skill, String workExperience,
                     String currentPosition, String projectUrl) {
        this.email = email;
        this.status = status;
        this.coverLetter = coverLetter;
        this.name = name;
        this.motherName = motherName;
        this.fatherName = fatherName;
        this.phone = phone;
        this.presentAddress = presentAddress;
        this.permanentAddress = permanentAddress;
        this.educationBackground = educationBackground;
        this.skill = skill;
        this.workExperience = workExperience;
        this.currentPosition = currentPosition;
        this.projectUrl = projectUrl;
    }

}
