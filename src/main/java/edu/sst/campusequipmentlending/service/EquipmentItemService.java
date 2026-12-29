package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPageResponse;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.EquipmentItemNotFoundException;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class EquipmentItemService {

    private final EquipmentItemRepository equipmentItemRepository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(
            EquipmentItemRepository equipmentItemRepository,
            LendingDeskProfileRepository profileRepository
    ) {
        this.equipmentItemRepository = equipmentItemRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        String assetName = validateText(request.getAssetName(), "assetName", 2, 100);
        String description = validateText(request.getDescription(), "description", 5, 1000);
        List<String> categories = normalizeTags(request.getCategories());
        LendingDeskProfile owner = getOwnerOrThrow(request.getOwnerId());

        EquipmentItem item = new EquipmentItem();
        item.setAssetName(assetName);
        item.setDescription(description);
        item.setCategories(categories);
        item.setOwner(owner);

        return toResponse(equipmentItemRepository.saveAndFlush(item));
    }

    @Transactional(readOnly = true)
    public EquipmentItemPageResponse findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(equipmentItemRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        return toResponse(getItemOrThrow(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        EquipmentItem existing = getItemOrThrow(id);

        String assetName = validateText(request.getAssetName(), "assetName", 2, 100);
        String description = validateText(request.getDescription(), "description", 5, 1000);
        List<String> categories = normalizeTags(request.getCategories());
        LendingDeskProfile owner = getOwnerOrThrow(request.getOwnerId());

        existing.setAssetName(assetName);
        existing.setDescription(description);
        existing.setCategories(categories);
        existing.setOwner(owner);

        return toResponse(equipmentItemRepository.saveAndFlush(existing));
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        EquipmentItem existing = getItemOrThrow(id);

        if (request.hasProvided("assetName")) {
            existing.setAssetName(validateText(request.getAssetName(), "assetName", 2, 100));
        }
        if (request.hasProvided("description")) {
            existing.setDescription(validateText(request.getDescription(), "description", 5, 1000));
        }
        if (request.hasProvided("categories")) {
            existing.setCategories(normalizeTags(request.getCategories()));
        }
        if (request.hasProvided("ownerId")) {
            existing.setOwner(getOwnerOrThrow(request.getOwnerId()));
        }

        return toResponse(equipmentItemRepository.saveAndFlush(existing));
    }

    @Transactional(readOnly = true)
    public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
        String cleanedTag = validateText(tag, "tag", 1, 40);
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(equipmentItemRepository.findDistinctByTag(cleanedTag, pageable));
    }

    @Transactional(readOnly = true)
    public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwnerOrThrow(ownerId);
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(equipmentItemRepository.findByOwner_Id(ownerId, pageable));
    }

    private EquipmentItem getItemOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("id must be a positive integer");
        }
        return equipmentItemRepository.findById(id)
                .orElseThrow(() -> new EquipmentItemNotFoundException("Equipment item not found: " + id));
    }

    private LendingDeskProfile getOwnerOrThrow(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new InvalidRequestException("ownerId must be a positive integer");
        }
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException(
                        "Owning lending desk profile not found: " + ownerId));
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

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            throw new InvalidRequestException("categories must not be null");
        }
        if (tags.size() > 10) {
            throw new InvalidRequestException("categories must contain at most 10 tags");
        }
        Set<String> deduped = new LinkedHashSet<>();
        for (String tag : tags) {
            deduped.add(validateText(tag, "categories tag", 1, 40));
        }
        return new ArrayList<>(deduped);
    }

    private EquipmentItemPageResponse toPageResponse(Page<EquipmentItem> pageResult) {
        List<EquipmentItemResponse> content = pageResult.getContent().stream()
                .map(this::toResponse)
                .toList();
        boolean noMatches = pageResult.getTotalElements() == 0;
        return new EquipmentItemPageResponse(
                content,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                noMatches || pageResult.isFirst(),
                noMatches || pageResult.isLast()
        );
    }

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        EquipmentItemResponse response = new EquipmentItemResponse();
        response.setId(item.getId());
        response.setAssetName(item.getAssetName());
        response.setDescription(item.getDescription());
        response.setCategories(new ArrayList<>(item.getCategories()));
        response.setOwnerId(item.getOwner().getId());
        response.setOwnerDeskName(item.getOwner().getDeskName());
        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());
        return response;
    }
}
