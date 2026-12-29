package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String deskName = requireNonBlank(request.getDeskName(), "deskName");
        String email = requireValidEmail(request.getEmail());
        String summary = requireNonBlank(request.getEquipmentSummary(), "equipmentSummary");
        List<String> categories = normalizeTags(request.getSupportedCategories(), true);

        checkEmailUnique(email, null);

        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(deskName);
        profile.setEmail(email);
        profile.setEquipmentSummary(summary);
        profile.setSupportedCategories(categories);

        return toResponse(profileRepository.saveAndFlush(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() {
        return profileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(getProfileOrThrow(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        LendingDeskProfile existing = getProfileOrThrow(id);

        String deskName = requireNonBlank(request.getDeskName(), "deskName");
        String email = requireValidEmail(request.getEmail());
        String summary = requireNonBlank(request.getEquipmentSummary(), "equipmentSummary");
        List<String> categories = normalizeTags(request.getSupportedCategories(), true);

        checkEmailUnique(email, id);

        existing.setDeskName(deskName);
        existing.setEmail(email);
        existing.setEquipmentSummary(summary);
        existing.setSupportedCategories(categories);

        return toResponse(profileRepository.saveAndFlush(existing));
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        LendingDeskProfile existing = getProfileOrThrow(id);

        if (request.hasProvided("deskName")) {
            existing.setDeskName(requireNonBlank(request.getDeskName(), "deskName"));
        }
        if (request.hasProvided("email")) {
            String email = requireValidEmail(request.getEmail());
            checkEmailUnique(email, id);
            existing.setEmail(email);
        }
        if (request.hasProvided("equipmentSummary")) {
            existing.setEquipmentSummary(requireNonBlank(request.getEquipmentSummary(), "equipmentSummary"));
        }
        if (request.hasProvided("supportedCategories")) {
            existing.setSupportedCategories(normalizeTags(request.getSupportedCategories(), true));
        }

        return toResponse(profileRepository.saveAndFlush(existing));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        String cleanedTag = requireNonBlank(tag, "tag");
        return profileRepository.findDistinctByTag(cleanedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private LendingDeskProfile getProfileOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id must be positive");
        }
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lending desk profile not found: " + id));
    }

    private void checkEmailUnique(String email, Long currentId) {
        Optional<LendingDeskProfile> existing = profileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Contact email already belongs to another profile");
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    private String requireValidEmail(String email) {
        String cleaned = requireNonBlank(email, "email");
        if (!cleaned.contains("@") || cleaned.startsWith("@") || cleaned.endsWith("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email must be a valid email address");
        }
        return cleaned;
    }

    private List<String> normalizeTags(List<String> tags, boolean required) {
        if (tags == null) {
            if (required) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "supportedCategories must not be null");
            }
            return new ArrayList<>();
        }
        Set<String> deduped = new LinkedHashSet<>();
        for (String tag : tags) {
            if (tag == null || tag.trim().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category tags must not be blank");
            }
            deduped.add(tag.trim());
        }
        return new ArrayList<>(deduped);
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
