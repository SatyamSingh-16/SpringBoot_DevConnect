package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class LendingDeskProfileReplaceRequest {

    @NotBlank(message = "deskName is required")
    @Size(min = 2, max = 100, message = "deskName must be between 2 and 100 characters")
    private String deskName;

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 254, message = "email must be at most 254 characters")
    private String email;

    @NotBlank(message = "equipmentSummary is required")
    @Size(min = 5, max = 1000, message = "equipmentSummary must be between 5 and 1000 characters")
    private String equipmentSummary;

    @NotNull(message = "supportedCategories is required")
    @Size(max = 10, message = "supportedCategories must contain at most 10 tags")
    private List<@NotBlank(message = "Category tag must not be blank")
            @Size(min = 1, max = 40, message = "Category tag must be between 1 and 40 characters") String> supportedCategories;

    public LendingDeskProfileReplaceRequest() {}

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName == null ? null : deskName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary == null ? null : equipmentSummary.trim();
    }

    public List<String> getSupportedCategories() {
        return supportedCategories;
    }

    public void setSupportedCategories(List<String> supportedCategories) {
        if (supportedCategories == null) {
            this.supportedCategories = null;
            return;
        }
        List<String> trimmed = new ArrayList<>();
        for (String tag : supportedCategories) {
            trimmed.add(tag == null ? null : tag.trim());
        }
        this.supportedCategories = trimmed;
    }
}
