package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request DTO for full replacement of an existing Project (PUT /api/v1/projects/{projectId}).
 * Required fields (projectTitle, projectDescription, ownerId) must be provided.
 * Optional fields (techStack, gitHubUrl, members) replace existing values;
 * omitted or null optional fields clear the stored values.
 */
public class ReplaceProjectRequest {

    private String projectTitle;
    private String projectDescription;
    private Long ownerId;
    private List<String> techStack;
    private String gitHubUrl;
    private List<ProjectMemberRequest> members;

    public ReplaceProjectRequest() {}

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
