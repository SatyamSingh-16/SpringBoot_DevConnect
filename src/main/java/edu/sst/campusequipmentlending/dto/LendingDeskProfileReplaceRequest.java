package edu.sst.campusequipmentlending.dto;

import java.util.List;

public class LendingDeskProfileReplaceRequest {

    private String deskName;
    private String email;
    private String equipmentSummary;
    private List<String> supportedCategories;

    public LendingDeskProfileReplaceRequest() {}

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary;
    }

    public List<String> getSupportedCategories() {
        return supportedCategories;
    }

    public void setSupportedCategories(List<String> supportedCategories) {
        this.supportedCategories = supportedCategories;
    }
}
