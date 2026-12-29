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
        LendingDeskProfile owner = findOwnerOrThrow(request.getOwnerId());

        EquipmentItem item = new EquipmentItem();
        item.setAssetName(request.getAssetName().trim());
        item.setDescription(request.getDescription().trim());
        item.setCategories(cleanTags(request.getCategories()));
        item.setOwner(owner);

        return mapToResponse(equipmentItemRepository.saveAndFlush(item));
    }

    @Transactional(readOnly = true)
    public EquipmentItemPageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return mapToPageResponse(equipmentItemRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        return mapToResponse(findItemOrThrow(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = findItemOrThrow(id);
        LendingDeskProfile owner = findOwnerOrThrow(request.getOwnerId());

        item.setAssetName(request.getAssetName().trim());
        item.setDescription(request.getDescription().trim());
        item.setCategories(cleanTags(request.getCategories()));
        item.setOwner(owner);

        return mapToResponse(equipmentItemRepository.saveAndFlush(item));
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = findItemOrThrow(id);

        if (request.hasProvided("assetName")) {
            if (request.getAssetName() == null) {
                throw new InvalidRequestException("assetName must not be null");
            }
            item.setAssetName(request.getAssetName().trim());
        }
        if (request.hasProvided("description")) {
            if (request.getDescription() == null) {
                throw new InvalidRequestException("description must not be null");
            }
            item.setDescription(request.getDescription().trim());
        }
        if (request.hasProvided("categories")) {
            if (request.getCategories() == null) {
                throw new InvalidRequestException("categories must not be null");
            }
            item.setCategories(cleanTags(request.getCategories()));
        }
        if (request.hasProvided("ownerId")) {
            if (request.getOwnerId() == null) {
                throw new InvalidRequestException("ownerId must not be null");
            }
            item.setOwner(findOwnerOrThrow(request.getOwnerId()));
        }

        return mapToResponse(equipmentItemRepository.saveAndFlush(item));
    }

    @Transactional(readOnly = true)
    public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new InvalidRequestException("tag must not be blank");
        }
        String trimmedTag = tag.trim();
        if (trimmedTag.length() > 40) {
            throw new InvalidRequestException("tag must be at most 40 characters");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return mapToPageResponse(equipmentItemRepository.findDistinctByTag(trimmedTag, pageable));
    }

    @Transactional(readOnly = true)
    public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
        // verify the desk exists so unknown ownerId gives 404 instead of an empty page
        findOwnerOrThrow(ownerId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return mapToPageResponse(equipmentItemRepository.findByOwner_Id(ownerId, pageable));
    }

    private EquipmentItem findItemOrThrow(Long id) {
        return equipmentItemRepository.findById(id)
                .orElseThrow(() -> new EquipmentItemNotFoundException("Equipment item not found: " + id));
    }

    private LendingDeskProfile findOwnerOrThrow(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("Lending desk profile not found: " + ownerId));
    }

    private List<String> cleanTags(List<String> tags) {
        Set<String> unique = new LinkedHashSet<>();
        for (String tag : tags) {
            unique.add(tag.trim());
        }
        return new ArrayList<>(unique);
    }

    private EquipmentItemPageResponse mapToPageResponse(Page<EquipmentItem> pageResult) {
        List<EquipmentItemResponse> items = new ArrayList<>();
        for (EquipmentItem item : pageResult.getContent()) {
            items.add(mapToResponse(item));
        }

        boolean emptyResult = pageResult.getTotalElements() == 0;
        return new EquipmentItemPageResponse(
                items,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                emptyResult || pageResult.isFirst(),
                emptyResult || pageResult.isLast()
        );
    }

    private EquipmentItemResponse mapToResponse(EquipmentItem item) {
        EquipmentItemResponse res = new EquipmentItemResponse();
        res.setId(item.getId());
        res.setAssetName(item.getAssetName());
        res.setDescription(item.getDescription());
        res.setCategories(new ArrayList<>(item.getCategories()));
        res.setOwnerId(item.getOwner().getId());
        res.setOwnerDeskName(item.getOwner().getDeskName());
        res.setCreatedAt(item.getCreatedAt());
        res.setUpdatedAt(item.getUpdatedAt());
        return res;
    }
}
