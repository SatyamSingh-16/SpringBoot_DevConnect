package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Maps between Project entities and Project DTOs.
 */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        response.setOwner(developerMapper.toSummary(project.getProjectOwner()));

        List<Skill> techStack = project.getTechStack();
        response.setTechStack(techStack == null
                ? Collections.emptyList()
                : techStack.stream().map(Skill::getName).toList());

        List<ProjectMember> members = project.getMembers();
        response.setMembers(members == null
                ? Collections.emptyList()
                : members.stream()
                        .map(member -> new ProjectMemberResponse(
                                member.getDeveloper().getId(),
                                member.getDeveloper().getName(),
                                member.getRole(),
                                member.getJoinedAt()
                        ))
                        .toList());

        return response;
    }

    public void applyCreate(
            CreateProjectRequest request,
            Project target,
            Developer owner,
            List<Skill> resolvedTechStack
    ) {
        applyFields(
                target,
                request.getProjectTitle(),
                request.getProjectDescription(),
                request.getGitHubUrl(),
                owner,
                resolvedTechStack
        );
    }

    public void applyReplace(
            ReplaceProjectRequest request,
            Project target,
            Developer owner,
            List<Skill> resolvedTechStack
    ) {
        applyFields(
                target,
                request.getProjectTitle(),
                request.getProjectDescription(),
                request.getGitHubUrl(),
                owner,
                resolvedTechStack
        );
    }

    private void applyFields(
            Project target,
            String title,
            String description,
            String gitHubUrl,
            Developer owner,
            List<Skill> resolvedTechStack
    ) {
        target.setProjectTitle(title.trim());
        target.setProjectDescription(description.trim());
        target.setGitHubUrl(gitHubUrl == null ? null : gitHubUrl.trim());
        target.setProjectOwner(owner);
        target.setTechStack(new ArrayList<>(resolvedTechStack));
        target.setSkills(resolvedTechStack.stream().map(Skill::getName).collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
    }
}
