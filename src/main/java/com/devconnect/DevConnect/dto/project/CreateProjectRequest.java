package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request DTO for creating a new Project (POST /api/v1/projects).
 * Generated ID and creation timestamp are server-controlled.
 * Related developer records are referenced by ID (ownerId and members[].developerId).
 */
public class CreateProjectRequest {

    private String projectTitle;
    private String projectDescription;
    private Long ownerId;
    private List<String> techStack;
    private String gitHubUrl;
    private List<ProjectMemberRequest> members;

    public CreateProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
    }
}
