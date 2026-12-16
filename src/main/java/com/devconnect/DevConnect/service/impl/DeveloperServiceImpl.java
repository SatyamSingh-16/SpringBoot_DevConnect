package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillResolutionHelper skillResolutionHelper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            DeveloperMapper developerMapper,
            SkillResolutionHelper skillResolutionHelper
    ) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillResolutionHelper = skillResolutionHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .map(developerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        if (skill == null || skill.trim().isEmpty()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body must not be null");
        }
        validateRequiredFields(
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getYearsOfExperience()
        );
        validateUniqueConstraintsForCreate(request.getEmail().trim(), request.getPhoneNumber().trim());

        List<Skill> resolvedSkills = skillResolutionHelper.resolveSkills(request.getSkills());
        Developer developer = new Developer();
        developerMapper.applyCreate(request, developer, resolvedSkills);

        Developer saved = developerRepository.saveAndFlush(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body must not be null");
        }
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));

        validateRequiredFields(
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getYearsOfExperience()
        );
        validateUniqueConstraintsForUpdate(id, request.getEmail().trim(), request.getPhoneNumber().trim());

        List<Skill> resolvedSkills = skillResolutionHelper.resolveSkills(request.getSkills());
        developerMapper.applyReplace(request, existing, resolvedSkills);

        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body must not be null");
        }
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));

        if (request.hasProvided("name")) {
            existing.setName(requireNonBlank(request.getName(), "name"));
        }
        if (request.hasProvided("email")) {
            String email = requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new DuplicateResourceException("Developer already exists with email: " + email);
            }
            existing.setEmail(email);
        }
        if (request.hasProvided("phoneNumber")) {
            String phoneNumber = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
                throw new DuplicateResourceException("Developer already exists with phoneNumber: " + phoneNumber);
            }
            existing.setPhoneNumber(phoneNumber);
        }
        if (request.hasProvided("bio")) {
            existing.setBio(requireNonBlank(request.getBio(), "bio"));
        }
        if (request.hasProvided("city")) {
            existing.setCity(trimOrNull(request.getCity()));
        }
        if (request.hasProvided("githubUrl")) {
            existing.setGithubInURL(trimOrNull(request.getGithubUrl()));
        }
        if (request.hasProvided("linkedInUrl")) {
            existing.setLinkedInURL(trimOrNull(request.getLinkedInUrl()));
        }
        if (request.hasProvided("yearsOfExperience")) {
            Double yoe = request.getYearsOfExperience();
            validateYearsOfExperience(yoe);
            existing.setYearsOfExperience(yoe);
        }
        if (request.hasProvided("skills")) {
            existing.setSkills(skillResolutionHelper.resolveSkills(request.getSkills()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    private void validateRequiredFields(
            String name,
            String email,
            String phoneNumber,
            String bio,
            Double yearsOfExperience
    ) {
        requireNonBlank(name, "name");
        requireNonBlank(email, "email");
        requireNonBlank(phoneNumber, "phoneNumber");
        requireNonBlank(bio, "bio");
        validateYearsOfExperience(yearsOfExperience);
    }

    private void validateUniqueConstraintsForCreate(String email, String phoneNumber) {
        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Developer already exists with email: " + email);
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateResourceException("Developer already exists with phoneNumber: " + phoneNumber);
        }
    }

    private void validateUniqueConstraintsForUpdate(Long id, String email, String phoneNumber) {
        if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Developer already exists with email: " + email);
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new DuplicateResourceException("Developer already exists with phoneNumber: " + phoneNumber);
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException(fieldName + " is required and must not be blank");
        }
        return value.trim();
    }

    private void validateYearsOfExperience(Double yearsOfExperience) {
        if (yearsOfExperience != null && (yearsOfExperience < 0 || yearsOfExperience > 60)) {
            throw new BadRequestException("yearsOfExperience must be between 0 and 60");
        }
    }

    private String trimOrNull(String value) {
        return value == null ? null : value.trim();
    }
}
