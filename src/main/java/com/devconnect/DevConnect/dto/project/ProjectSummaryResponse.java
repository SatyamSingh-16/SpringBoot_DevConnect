package com.devconnect.DevConnect.dto.project;

/**
 * Bounded summary DTO representing a Project inside DeveloperResponse.
 */
public class ProjectSummaryResponse {

    private Long projectId;
    private String projectTitle;
    private String gitHubUrl;

    public ProjectSummaryResponse() {}

    public ProjectSummaryResponse(Long projectId, String projectTitle, String gitHubUrl) {
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.gitHubUrl = gitHubUrl;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }
}
