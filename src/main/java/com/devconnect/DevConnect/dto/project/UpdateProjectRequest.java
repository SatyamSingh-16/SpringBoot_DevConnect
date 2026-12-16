package com.devconnect.DevConnect.dto.project;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Request DTO for partial updates to a Project (PATCH /api/v1/projects/{projectId}).
 * Omitted fields are not present in {@code providedFields} and remain unchanged.
 * Explicit null values:
 * - Required non-nullable fields (projectTitle, projectDescription, ownerId): rejected with 400 Bad Request.
 * - Optional nullable field (gitHubUrl): cleared to null.
 * - techStack / members: explicit null or empty list clears the collection.
 */
public class UpdateProjectRequest {

    private final Set<String> providedFields = new HashSet<>();

    private String projectTitle;
    private String projectDescription;
    private Long ownerId;
    private List<String> techStack;
    private String gitHubUrl;
    private List<ProjectMemberRequest> members;

    public UpdateProjectRequest() {}

    public boolean hasProvided(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.providedFields.add("projectTitle");
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
        this.providedFields.add("projectDescription");
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.providedFields.add("ownerId");
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.providedFields.add("techStack");
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.providedFields.add("gitHubUrl");
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
        this.providedFields.add("members");
    }
}
