package com.devconnect.DevConnect.dto.developer;

/**
 * Bounded summary DTO representing a Developer inside related responses (e.g., ProjectResponse).
 */
public class DeveloperSummaryResponse {

    private Long id;
    private String name;
    private String email;
    private String githubUrl;

    public DeveloperSummaryResponse() {}

    public DeveloperSummaryResponse(Long id, String name, String email, String githubUrl) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.githubUrl = githubUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }
}
