package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String assetName = requireNonBlank(request.getAssetName(), "assetName");
        String description = requireNonBlank(request.getDescription(), "description");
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
    public List<EquipmentItemResponse> findAll() {
        return equipmentItemRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        return toResponse(getItemOrThrow(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        EquipmentItem existing = getItemOrThrow(id);

        String assetName = requireNonBlank(request.getAssetName(), "assetName");
        String description = requireNonBlank(request.getDescription(), "description");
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        EquipmentItem existing = getItemOrThrow(id);

        if (request.hasProvided("assetName")) {
            existing.setAssetName(requireNonBlank(request.getAssetName(), "assetName"));
        }
        if (request.hasProvided("description")) {
            existing.setDescription(requireNonBlank(request.getDescription(), "description"));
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
    public List<EquipmentItemResponse> searchByTag(String tag) {
        String cleanedTag = requireNonBlank(tag, "tag");
        return equipmentItemRepository.findDistinctByTag(cleanedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        getOwnerOrThrow(ownerId);
        return equipmentItemRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private EquipmentItem getItemOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id must be positive");
        }
        return equipmentItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Equipment item not found: " + id));
    }

    private LendingDeskProfile getOwnerOrThrow(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must be positive");
        }
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owning lending desk profile not found: " + ownerId));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "categories must not be null");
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
