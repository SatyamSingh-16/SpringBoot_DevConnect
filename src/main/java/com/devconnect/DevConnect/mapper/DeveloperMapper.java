package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps between Developer entities and Developer DTOs.
 */
@Component
public class DeveloperMapper {

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<Skill> skills = developer.getSkills();
        response.setSkills(skills == null
                ? Collections.emptyList()
                : skills.stream().map(Skill::getName).toList());

        List<Project> ownedProjects = developer.getOwnedProjects();
        response.setOwnedProjects(ownedProjects == null
                ? Collections.emptyList()
                : ownedProjects.stream()
                        .map(project -> new ProjectSummaryResponse(
                                project.getProjectId(),
                                project.getProjectTitle(),
                                project.getGitHubUrl()
                        ))
                        .toList());

        return response;
    }

    public DeveloperSummaryResponse toSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getGithubInURL()
        );
    }

    public void applyCreate(CreateDeveloperRequest request, Developer target, List<Skill> resolvedSkills) {
        applyFields(
                target,
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getCity(),
                request.getYearsOfExperience(),
                request.getGithubUrl(),
                request.getLinkedInUrl(),
                resolvedSkills
        );
    }

    public void applyReplace(ReplaceDeveloperRequest request, Developer target, List<Skill> resolvedSkills) {
        applyFields(
                target,
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getCity(),
                request.getYearsOfExperience(),
                request.getGithubUrl(),
                request.getLinkedInUrl(),
                resolvedSkills
        );
    }

    private void applyFields(
            Developer target,
            String name,
            String email,
            String phoneNumber,
            String bio,
            String city,
            Double yearsOfExperience,
            String githubUrl,
            String linkedInUrl,
            List<Skill> resolvedSkills
    ) {
        target.setName(name.trim());
        target.setEmail(email.trim());
        target.setPhoneNumber(phoneNumber.trim());
        target.setBio(bio.trim());
        target.setCity(trimOrNull(city));
        target.setYearsOfExperience(yearsOfExperience);
        target.setGithubInURL(trimOrNull(githubUrl));
        target.setLinkedInURL(trimOrNull(linkedInUrl));
        target.setSkills(resolvedSkills);
    }

    private String trimOrNull(String value) {
        return value == null ? null : value.trim();
    }
}
