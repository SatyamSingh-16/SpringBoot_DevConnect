package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePageResponse;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateLendingDeskProfileEmailException;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profileRepository;

    public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        String deskName = validateText(request.getDeskName(), "deskName", 2, 100);
        String email = validateEmail(request.getEmail());
        String summary = validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000);
        List<String> categories = normalizeTags(request.getSupportedCategories());

        checkEmailUnique(email, null);

        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(deskName);
        profile.setEmail(email);
        profile.setEquipmentSummary(summary);
        profile.setSupportedCategories(categories);

        return toResponse(saveProfileTranslatingConflict(profile));
    }

    @Transactional(readOnly = true)
    public LendingDeskProfilePageResponse findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(profileRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(getProfileOrThrow(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        LendingDeskProfile existing = getProfileOrThrow(id);

        String deskName = validateText(request.getDeskName(), "deskName", 2, 100);
        String email = validateEmail(request.getEmail());
        String summary = validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000);
        List<String> categories = normalizeTags(request.getSupportedCategories());

        checkEmailUnique(email, id);

        existing.setDeskName(deskName);
        existing.setEmail(email);
        existing.setEquipmentSummary(summary);
        existing.setSupportedCategories(categories);

        return toResponse(saveProfileTranslatingConflict(existing));
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        LendingDeskProfile existing = getProfileOrThrow(id);

        if (request.hasProvided("deskName")) {
            existing.setDeskName(validateText(request.getDeskName(), "deskName", 2, 100));
        }
        if (request.hasProvided("email")) {
            String email = validateEmail(request.getEmail());
            checkEmailUnique(email, id);
            existing.setEmail(email);
        }
        if (request.hasProvided("equipmentSummary")) {
            existing.setEquipmentSummary(validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000));
        }
        if (request.hasProvided("supportedCategories")) {
            existing.setSupportedCategories(normalizeTags(request.getSupportedCategories()));
        }

        return toResponse(saveProfileTranslatingConflict(existing));
    }

    @Transactional(readOnly = true)
    public LendingDeskProfilePageResponse searchByTag(String tag, int page, int size) {
        String cleanedTag = validateText(tag, "tag", 1, 40);
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(profileRepository.findDistinctByTag(cleanedTag, pageable));
    }

    private LendingDeskProfile saveProfileTranslatingConflict(LendingDeskProfile profile) {
        try {
            return profileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateLendingDeskProfileEmailException(
                    "Contact email already belongs to another profile");
        }
    }

    private LendingDeskProfile getProfileOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("id must be a positive integer");
        }
        return profileRepository.findById(id)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException(
                        "Lending desk profile not found: " + id));
    }

    private void checkEmailUnique(String email, Long currentId) {
        Optional<LendingDeskProfile> existing = profileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new DuplicateLendingDeskProfileEmailException(
                    "Contact email already belongs to another profile");
        }
    }

    private Pageable buildPageable(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("page must be at least 0");
        }
        if (size < 1 || size > 100) {
            throw new InvalidRequestException("size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private String validateText(String value, String fieldName, int min, int max) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidRequestException(fieldName + " must not be null or blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new InvalidRequestException(
                    fieldName + " must be between " + min + " and " + max + " characters");
        }
        return trimmed;
    }

    private String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidRequestException("email must not be null or blank");
        }
        String trimmed = email.trim();
        if (trimmed.length() > 254 || !trimmed.contains("@") || trimmed.startsWith("@") || trimmed.endsWith("@")) {
            throw new InvalidRequestException("email must be a valid email address");
        }
        return trimmed;
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            throw new InvalidRequestException("supportedCategories must not be null");
        }
        if (tags.size() > 10) {
            throw new InvalidRequestException("supportedCategories must contain at most 10 tags");
        }
        Set<String> deduped = new LinkedHashSet<>();
        for (String tag : tags) {
            deduped.add(validateText(tag, "supportedCategories tag", 1, 40));
        }
        return new ArrayList<>(deduped);
    }

    private LendingDeskProfilePageResponse toPageResponse(Page<LendingDeskProfile> pageResult) {
        List<LendingDeskProfileResponse> content = pageResult.getContent().stream()
                .map(this::toResponse)
                .toList();
        boolean noMatches = pageResult.getTotalElements() == 0;
        return new LendingDeskProfilePageResponse(
                content,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                noMatches || pageResult.isFirst(),
                noMatches || pageResult.isLast()
        );
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse();
        response.setId(profile.getId());
        response.setDeskName(profile.getDeskName());
        response.setEmail(profile.getEmail());
        response.setEquipmentSummary(profile.getEquipmentSummary());
        response.setSupportedCategories(new ArrayList<>(profile.getSupportedCategories()));
        response.setCreatedAt(profile.getCreatedAt());
        response.setUpdatedAt(profile.getUpdatedAt());
        return response;
    }
}
