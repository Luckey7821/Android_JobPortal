package com.example.job_portal.model;

public class JobPost {
    public int id;
    public String title;
    public String description;
    public String company;
    public String location;
    public String category;
    public String education;
    public String salary;
    public String skills;
    public String experience;
    public String deadline;

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSalary() {
        return salary;
    }

    public void setSalary(String salary) {
        this.salary = salary;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public String postedBy;


    public JobPost() {
        // Default constructor
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPostedBy() {
        return postedBy;
    }

    public void setPostedBy(String postedBy) {
        this.postedBy = postedBy;
    }

    public JobPost(int id, String title, String description, String company, String location,  String category, String education, String salary, String skills, String experience, String deadline, String postedBy) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.company = company;
        this.location = location;
        this.category = category;
        this.education = education;
        this.salary = salary;
        this.skills = skills;
        this.experience = experience;
        this.deadline = deadline;
        this.postedBy = postedBy;
    }

    @Override
    public String toString() {
        return "📌 " + title + "\n🏢 " + company + "\n📍 " + location + "\n\uD83D\uDCD1 " + description + "\n🗂️ " + category  + "\n💰 " + salary +
                "\n🎓 " + education +
                "\n🛠️ " + skills +
                "\n⌛ " + experience  + "\n🕒 " + deadline ;
    }
}
