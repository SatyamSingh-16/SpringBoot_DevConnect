package edu.sst.campusequipmentlending.dto;

import java.time.LocalDateTime;
import java.util.List;

public class EquipmentItemResponse {

    private Long id;
    private String assetName;
    private String description;
    private List<String> categories;
    private Long ownerId;
    private String ownerDeskName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public EquipmentItemResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getOwnerDeskName() {
        return ownerDeskName;
    }

    public void setOwnerDeskName(String ownerDeskName) {
        this.ownerDeskName = ownerDeskName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
