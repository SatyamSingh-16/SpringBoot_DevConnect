package edu.sst.campusequipmentlending.dto;

import java.util.List;

public class EquipmentItemReplaceRequest {

    private String assetName;
    private String description;
    private List<String> categories;
    private Long ownerId;

    public EquipmentItemReplaceRequest() {}

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
