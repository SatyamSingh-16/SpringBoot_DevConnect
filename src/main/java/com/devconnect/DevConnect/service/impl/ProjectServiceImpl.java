package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillResolutionHelper skillResolutionHelper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMapper projectMapper,
            SkillResolutionHelper skillResolutionHelper
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillResolutionHelper = skillResolutionHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.trim().isEmpty()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return projectRepository.findBySkillIgnoreCase(skill.trim()).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body must not be null");
        }
        String title = requireNonBlank(request.getProjectTitle(), "projectTitle");
        requireNonBlank(request.getProjectDescription(), "projectDescription");
        Developer owner = resolveDeveloper(request.getOwnerId(), "ownerId");

        validateProjectConflictsForCreate(title, owner.getId(), request.getGitHubUrl());

        List<Skill> resolvedTechStack = skillResolutionHelper.resolveSkills(request.getTechStack());
        Project project = new Project();
        projectMapper.applyCreate(request, project, owner, resolvedTechStack);
        syncMembers(project, request.getMembers());

        Project saved = projectRepository.saveAndFlush(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body must not be null");
        }
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        String title = requireNonBlank(request.getProjectTitle(), "projectTitle");
        requireNonBlank(request.getProjectDescription(), "projectDescription");
        Developer owner = resolveDeveloper(request.getOwnerId(), "ownerId");

        validateProjectConflictsForUpdate(projectId, title, owner.getId(), request.getGitHubUrl());

        List<Skill> resolvedTechStack = skillResolutionHelper.resolveSkills(request.getTechStack());
        projectMapper.applyReplace(request, existing, owner, resolvedTechStack);
        syncMembers(existing, request.getMembers());

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, UpdateProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body must not be null");
        }
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        String effectiveTitle = existing.getProjectTitle();
        if (request.hasProvided("projectTitle")) {
            effectiveTitle = requireNonBlank(request.getProjectTitle(), "projectTitle");
            existing.setProjectTitle(effectiveTitle);
        }

        if (request.hasProvided("projectDescription")) {
            existing.setProjectDescription(requireNonBlank(request.getProjectDescription(), "projectDescription"));
        }

        Developer effectiveOwner = existing.getProjectOwner();
        if (request.hasProvided("ownerId")) {
            effectiveOwner = resolveDeveloper(request.getOwnerId(), "ownerId");
            existing.setProjectOwner(effectiveOwner);
        }

        if (request.hasProvided("projectTitle") || request.hasProvided("ownerId")) {
            if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(
                    effectiveTitle, effectiveOwner.getId(), projectId)) {
                throw new DuplicateResourceException(
                        "Developer " + effectiveOwner.getId() + " already owns a project titled: " + effectiveTitle);
            }
        }

        if (request.hasProvided("gitHubUrl")) {
            String gitHubUrl = request.getGitHubUrl() == null ? null : request.getGitHubUrl().trim();
            if (gitHubUrl != null && !gitHubUrl.isEmpty()
                    && projectRepository.existsByGitHubUrlIgnoreCaseAndProjectIdNot(gitHubUrl, projectId)) {
                throw new DuplicateResourceException("Project already exists with gitHubUrl: " + gitHubUrl);
            }
            existing.setGitHubUrl(gitHubUrl == null || gitHubUrl.isEmpty() ? null : gitHubUrl);
        }

        if (request.hasProvided("techStack")) {
            List<Skill> resolvedTechStack = skillResolutionHelper.resolveSkills(request.getTechStack());
            existing.setTechStack(resolvedTechStack);
            existing.setSkills(resolvedTechStack.stream()
                    .map(Skill::getName)
                    .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new)));
        }

        if (request.hasProvided("members")) {
            syncMembers(existing, request.getMembers());
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved);
    }

    private void syncMembers(Project project, List<ProjectMemberRequest> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            project.getMembers().clear();
            return;
        }

        // Validate member developer IDs and ensure no duplicate developer entries in the payload.
        Set<Long> seenDeveloperIds = new HashSet<>();
        Map<Long, ProjectMember> existingByDeveloperId = new HashMap<>();
        for (ProjectMember existingMember : project.getMembers()) {
            existingByDeveloperId.put(existingMember.getDeveloper().getId(), existingMember);
        }

        Set<Long> desiredDeveloperIds = new HashSet<>();
        for (ProjectMemberRequest memberReq : memberRequests) {
            if (memberReq == null || memberReq.getDeveloperId() == null) {
                throw new BadRequestException("Each project member must specify developerId");
            }
            Long devId = memberReq.getDeveloperId();
            if (!seenDeveloperIds.add(devId)) {
                throw new DuplicateResourceException("Duplicate developerId in members list: " + devId);
            }
            desiredDeveloperIds.add(devId);
        }

        // Remove members no longer present first so orphanRemoval deletes them cleanly.
        project.getMembers().removeIf(m -> !desiredDeveloperIds.contains(m.getDeveloper().getId()));

        for (ProjectMemberRequest memberReq : memberRequests) {
            Long devId = memberReq.getDeveloperId();
            ProjectMemberRole role = memberReq.getRole() != null ? memberReq.getRole() : ProjectMemberRole.MEMBER;
            ProjectMember existingMember = existingByDeveloperId.get(devId);
            if (existingMember != null) {
                existingMember.setRole(role);
            } else {
                Developer memberDev = resolveDeveloper(devId, "members.developerId");
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(memberDev);
                newMember.setRole(role);
                project.getMembers().add(newMember);
            }
        }
    }

    private void validateProjectConflictsForCreate(String title, Long ownerId, String gitHubUrl) {
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(title, ownerId)) {
            throw new DuplicateResourceException(
                    "Developer " + ownerId + " already owns a project titled: " + title);
        }
        if (gitHubUrl != null && !gitHubUrl.trim().isEmpty()
                && projectRepository.existsByGitHubUrlIgnoreCase(gitHubUrl.trim())) {
            throw new DuplicateResourceException("Project already exists with gitHubUrl: " + gitHubUrl.trim());
        }
    }

    private void validateProjectConflictsForUpdate(Long projectId, String title, Long ownerId, String gitHubUrl) {
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(
                title, ownerId, projectId)) {
            throw new DuplicateResourceException(
                    "Developer " + ownerId + " already owns a project titled: " + title);
        }
        if (gitHubUrl != null && !gitHubUrl.trim().isEmpty()
                && projectRepository.existsByGitHubUrlIgnoreCaseAndProjectIdNot(gitHubUrl.trim(), projectId)) {
            throw new DuplicateResourceException("Project already exists with gitHubUrl: " + gitHubUrl.trim());
        }
    }

    private Developer resolveDeveloper(Long developerId, String fieldName) {
        if (developerId == null) {
            throw new BadRequestException(fieldName + " is required and must not be null");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException(fieldName + " is required and must not be blank");
        }
        return value.trim();
    }
}
