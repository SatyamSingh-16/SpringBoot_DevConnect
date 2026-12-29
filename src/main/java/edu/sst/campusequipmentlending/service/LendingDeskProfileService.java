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
        String email = request.getEmail().trim();
        ensureEmailAvailable(email, null);

        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(request.getDeskName().trim());
        profile.setEmail(email);
        profile.setEquipmentSummary(request.getEquipmentSummary().trim());
        profile.setSupportedCategories(cleanTags(request.getSupportedCategories()));

        return mapToResponse(saveProfile(profile));
    }

    @Transactional(readOnly = true)
    public LendingDeskProfilePageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return mapToPageResponse(profileRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        return mapToResponse(findProfileOrThrow(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = findProfileOrThrow(id);
        String email = request.getEmail().trim();
        ensureEmailAvailable(email, id);

        profile.setDeskName(request.getDeskName().trim());
        profile.setEmail(email);
        profile.setEquipmentSummary(request.getEquipmentSummary().trim());
        profile.setSupportedCategories(cleanTags(request.getSupportedCategories()));

        return mapToResponse(saveProfile(profile));
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = findProfileOrThrow(id);

        // PATCH only updates fields that were actually sent in the JSON body
        if (request.hasProvided("deskName")) {
            if (request.getDeskName() == null) {
                throw new InvalidRequestException("deskName must not be null");
            }
            profile.setDeskName(request.getDeskName().trim());
        }
        if (request.hasProvided("email")) {
            if (request.getEmail() == null) {
                throw new InvalidRequestException("email must not be null");
            }
            String email = request.getEmail().trim();
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.hasProvided("equipmentSummary")) {
            if (request.getEquipmentSummary() == null) {
                throw new InvalidRequestException("equipmentSummary must not be null");
            }
            profile.setEquipmentSummary(request.getEquipmentSummary().trim());
        }
        if (request.hasProvided("supportedCategories")) {
            if (request.getSupportedCategories() == null) {
                throw new InvalidRequestException("supportedCategories must not be null");
            }
            profile.setSupportedCategories(cleanTags(request.getSupportedCategories()));
        }

        return mapToResponse(saveProfile(profile));
    }

    @Transactional(readOnly = true)
    public LendingDeskProfilePageResponse searchByTag(String tag, int page, int size) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new InvalidRequestException("tag must not be blank");
        }
        String trimmedTag = tag.trim();
        if (trimmedTag.length() > 40) {
            throw new InvalidRequestException("tag must be at most 40 characters");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return mapToPageResponse(profileRepository.findDistinctByTag(trimmedTag, pageable));
    }

    private LendingDeskProfile findProfileOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("Lending desk profile not found: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        Optional<LendingDeskProfile> existing = profileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentProfileId)) {
            throw new DuplicateLendingDeskProfileEmailException("Contact email already belongs to another profile");
        }
    }

    private LendingDeskProfile saveProfile(LendingDeskProfile profile) {
        try {
            return profileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateLendingDeskProfileEmailException("Contact email already belongs to another profile");
        }
    }

    // keep tag order and drop duplicates
    private List<String> cleanTags(List<String> tags) {
        Set<String> unique = new LinkedHashSet<>();
        for (String tag : tags) {
            unique.add(tag.trim());
        }
        return new ArrayList<>(unique);
    }

    private LendingDeskProfilePageResponse mapToPageResponse(Page<LendingDeskProfile> pageResult) {
        List<LendingDeskProfileResponse> items = new ArrayList<>();
        for (LendingDeskProfile profile : pageResult.getContent()) {
            items.add(mapToResponse(profile));
        }

        // both first and last should be true when there are 0 matching records
        boolean emptyResult = pageResult.getTotalElements() == 0;
        return new LendingDeskProfilePageResponse(
                items,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                emptyResult || pageResult.isFirst(),
                emptyResult || pageResult.isLast()
        );
    }

    private LendingDeskProfileResponse mapToResponse(LendingDeskProfile profile) {
        LendingDeskProfileResponse res = new LendingDeskProfileResponse();
        res.setId(profile.getId());
        res.setDeskName(profile.getDeskName());
        res.setEmail(profile.getEmail());
        res.setEquipmentSummary(profile.getEquipmentSummary());
        res.setSupportedCategories(new ArrayList<>(profile.getSupportedCategories()));
        res.setCreatedAt(profile.getCreatedAt());
        res.setUpdatedAt(profile.getUpdatedAt());
        return res;
    }
}
