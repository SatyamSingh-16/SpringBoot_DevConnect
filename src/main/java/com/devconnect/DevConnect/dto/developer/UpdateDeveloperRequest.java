package com.devconnect.DevConnect.dto.developer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Request DTO for partial updates to a Developer profile (PATCH /api/v1/developers/{id}).
 * Omitted fields are not present in {@code providedFields} and remain unchanged.
 * Explicit null values:
 * - Required non-nullable fields (name, email, phoneNumber, bio): rejected with 400 Bad Request.
 * - Optional nullable fields (city, yearsOfExperience, githubUrl, linkedInUrl): cleared to null.
 * - skills: explicit null or empty list clears the developer's skills.
 */
public class UpdateDeveloperRequest {

    private final Set<String> providedFields = new HashSet<>();

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private List<String> skills;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedInUrl;

    public UpdateDeveloperRequest() {}

    public boolean hasProvided(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.providedFields.add("name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.providedFields.add("email");
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.providedFields.add("phoneNumber");
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.providedFields.add("bio");
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.providedFields.add("city");
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.providedFields.add("skills");
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.providedFields.add("yearsOfExperience");
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.providedFields.add("githubUrl");
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.providedFields.add("linkedInUrl");
    }
}
