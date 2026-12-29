package edu.sst.campusequipmentlending.dto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EquipmentItemPatchRequest {

    private final Set<String> providedFields = new HashSet<>();

    private String assetName;
    private String description;
    private List<String> categories;
    private Long ownerId;

    public EquipmentItemPatchRequest() {}

    public boolean hasProvided(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
        this.providedFields.add("assetName");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.providedFields.add("description");
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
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
