package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared helper for normalizing text inputs and resolving Skill entities by name.
 */
@Component
public class SkillMapperHelper {

    private final SkillRepository skillRepository;

    public SkillMapperHelper(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Resolves a list of skill names into persisted Skill entities,
     * trimming whitespace and deduplicating case-insensitively.
     */
    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String rawName : skillNames) {
            if (rawName != null && !rawName.isBlank()) {
                String trimmed = rawName.trim();
                uniqueNames.putIfAbsent(trimmed.toLowerCase(), trimmed);
            }
        }

        List<Skill> resolved = new ArrayList<>();
        for (String skillName : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                    .orElseGet(() -> skillRepository.save(new Skill(skillName)));
            resolved.add(skill);
        }
        return resolved;
    }

    /**
     * Normalizes a list of string skill tags by trimming and deduplicating case-insensitively.
     */
    public List<String> normalizeSkillNames(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String rawName : skillNames) {
            if (rawName != null && !rawName.isBlank()) {
                String trimmed = rawName.trim();
                uniqueNames.putIfAbsent(trimmed.toLowerCase(), trimmed);
            }
        }
        return new ArrayList<>(uniqueNames.values());
    }

    /**
     * Validates that a required string field is non-null and non-blank, returning its trimmed value.
     */
    public String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required and must not be blank");
        }
        return value.trim();
    }

    /**
     * Trims an optional string, converting blank values to null.
     */
    public String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
