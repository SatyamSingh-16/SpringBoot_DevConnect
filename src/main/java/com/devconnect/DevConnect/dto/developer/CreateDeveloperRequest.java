package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Request DTO for creating a new Developer profile (POST /api/v1/developers).
 * Generated ID and timestamps are server-controlled and excluded from the contract.
 */
public class CreateDeveloperRequest {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private List<String> skills;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedInUrl;

    public CreateDeveloperRequest() {}

    public CreateDeveloperRequest(
            String name,
            String email,
            String phoneNumber,
            String bio,
            String city,
            List<String> skills,
            Double yearsOfExperience,
            String githubUrl,
            String linkedInUrl
    ) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.city = city;
        this.skills = skills;
        this.yearsOfExperience = yearsOfExperience;
        this.githubUrl = githubUrl;
        this.linkedInUrl = linkedInUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }
}
