package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request);

    ProjectResponse updateProject(Long projectId, UpdateProjectRequest request);
}
