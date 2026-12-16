package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared helper for resolving skill names into persisted Skill entities without duplicates.
 */
@Component
public class SkillResolutionHelper {

    private final SkillRepository skillRepository;

    public SkillResolutionHelper(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        // Deduplicate skill names case-insensitively while preserving input order.
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String rawName : skillNames) {
            if (rawName == null) {
                continue;
            }
            String trimmed = rawName.trim();
            if (!trimmed.isEmpty()) {
                uniqueNames.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            }
        }

        List<Skill> resolved = new ArrayList<>();
        for (String normalizedName : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(normalizedName)
                    .orElseGet(() -> skillRepository.save(new Skill(normalizedName)));
            resolved.add(skill);
        }
        return resolved;
    }
}
