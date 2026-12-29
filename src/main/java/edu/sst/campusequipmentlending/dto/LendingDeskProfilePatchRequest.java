package edu.sst.campusequipmentlending.dto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LendingDeskProfilePatchRequest {

    private final Set<String> providedFields = new HashSet<>();

    private String deskName;
    private String email;
    private String equipmentSummary;
    private List<String> supportedCategories;

    public LendingDeskProfilePatchRequest() {}

    public boolean hasProvided(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName;
        this.providedFields.add("deskName");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.providedFields.add("email");
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary;
        this.providedFields.add("equipmentSummary");
    }

    public List<String> getSupportedCategories() {
        return supportedCategories;
    }

    public void setSupportedCategories(List<String> supportedCategories) {
        this.supportedCategories = supportedCategories;
        this.providedFields.add("supportedCategories");
    }
}
