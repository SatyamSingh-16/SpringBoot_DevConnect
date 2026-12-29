package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EquipmentItemPatchRequest {

    private final Set<String> providedFields = new HashSet<>();

    @Size(min = 2, max = 100, message = "assetName must be between 2 and 100 characters")
    private String assetName;

    @Size(min = 5, max = 1000, message = "description must be between 5 and 1000 characters")
    private String description;

    @Size(max = 10, message = "categories must contain at most 10 tags")
    private List<@NotBlank(message = "Category tag must not be blank")
            @Size(min = 1, max = 40, message = "Category tag must be between 1 and 40 characters") String> categories;

    @Positive(message = "ownerId must be a positive integer")
    private Long ownerId;

    public EquipmentItemPatchRequest() {}

    public boolean hasProvided(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName == null ? null : assetName.trim();
        this.providedFields.add("assetName");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.trim();
        this.providedFields.add("description");
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        if (categories == null) {
            this.categories = null;
        } else {
            List<String> trimmed = new ArrayList<>();
            for (String tag : categories) {
                trimmed.add(tag == null ? null : tag.trim());
            }
            this.categories = trimmed;
        }
        this.providedFields.add("categories");
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.providedFields.add("ownerId");
    }
}
