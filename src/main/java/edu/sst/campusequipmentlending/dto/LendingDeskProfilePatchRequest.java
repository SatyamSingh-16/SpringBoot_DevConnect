package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LendingDeskProfilePatchRequest {

    private final Set<String> providedFields = new HashSet<>();

    @Size(min = 2, max = 100, message = "deskName must be between 2 and 100 characters")
    private String deskName;

    @Email(message = "email must be a valid email address")
    @Size(min = 1, max = 254, message = "email must be at most 254 characters")
    private String email;

    @Size(min = 5, max = 1000, message = "equipmentSummary must be between 5 and 1000 characters")
    private String equipmentSummary;

    @Size(max = 10, message = "supportedCategories must contain at most 10 tags")
    private List<@NotBlank(message = "Category tag must not be blank")
            @Size(min = 1, max = 40, message = "Category tag must be between 1 and 40 characters") String> supportedCategories;

    public LendingDeskProfilePatchRequest() {}

    public boolean hasProvided(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName == null ? null : deskName.trim();
        this.providedFields.add("deskName");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
        this.providedFields.add("email");
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary == null ? null : equipmentSummary.trim();
        this.providedFields.add("equipmentSummary");
    }

    public List<String> getSupportedCategories() {
        return supportedCategories;
    }

    public void setSupportedCategories(List<String> supportedCategories) {
        if (supportedCategories == null) {
            this.supportedCategories = null;
        } else {
            List<String> trimmed = new ArrayList<>();
            for (String tag : supportedCategories) {
                trimmed.add(tag == null ? null : tag.trim());
            }
            this.supportedCategories = trimmed;
        }
        this.providedFields.add("supportedCategories");
    }
}
