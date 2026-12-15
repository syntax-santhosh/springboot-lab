package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps between Developer persistence entities and Developer DTOs.
 */
@Component
public class DeveloperMapper {

    private final SkillMapperHelper helper;

    public DeveloperMapper(SkillMapperHelper helper) {
        this.helper = helper;
    }

    public Developer toEntity(CreateDeveloperRequest request) {
        Developer developer = new Developer();
        applyProfileFields(
                developer,
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getCity(),
                request.getYearsOfExperience(),
                request.getGithubUrl(),
                request.getLinkedInUrl(),
                request.getSkills()
        );
        return developer;
    }

    public void applyFullUpdate(Developer developer, UpdateDeveloperRequest request) {
        applyProfileFields(
                developer,
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getCity(),
                request.getYearsOfExperience(),
                request.getGithubUrl(),
                request.getLinkedInUrl(),
                request.getSkills()
        );
    }

    public void applyPartialUpdate(Developer developer, PatchDeveloperRequest request) {
        if (request.isNameProvided()) {
            developer.setName(helper.requireNonBlank(request.getName(), "name"));
        }
        if (request.isEmailProvided()) {
            developer.setEmail(helper.requireNonBlank(request.getEmail(), "email"));
        }
        if (request.isPhoneNumberProvided()) {
            developer.setPhoneNumber(helper.requireNonBlank(request.getPhoneNumber(), "phoneNumber"));
        }
        if (request.isBioProvided()) {
            developer.setBio(helper.requireNonBlank(request.getBio(), "bio"));
        }
        if (request.isCityProvided()) {
            developer.setCity(helper.trimToNull(request.getCity()));
        }
        if (request.isYearsOfExperienceProvided()) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.isGithubUrlProvided()) {
            developer.setGithubInURL(helper.trimToNull(request.getGithubUrl()));
        }
        if (request.isLinkedInUrlProvided()) {
            developer.setLinkedInURL(helper.trimToNull(request.getLinkedInUrl()));
        }
        if (request.isSkillsProvided()) {
            developer.setSkills(helper.resolveSkills(request.getSkills()));
        }
    }

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<String> skillNames = developer.getSkills() == null
                ? Collections.emptyList()
                : developer.getSkills().stream().map(Skill::getName).toList();
        response.setSkills(skillNames);

        List<DeveloperResponse.OwnedProjectSummary> owned = developer.getOwnedProjects() == null
                ? Collections.emptyList()
                : developer.getOwnedProjects().stream()
                .map(this::toOwnedSummary)
                .toList();
        response.setOwnedProjects(owned);

        List<DeveloperResponse.JoinedProjectSummary> joined = developer.getJoinedProjects() == null
                ? Collections.emptyList()
                : developer.getJoinedProjects().stream()
                .map(this::toJoinedSummary)
                .toList();
        response.setJoinedProjects(joined);

        return response;
    }

    private void applyProfileFields(
            Developer developer,
            String name,
            String email,
            String phoneNumber,
            String bio,
            String city,
            Double yearsOfExperience,
            String githubUrl,
            String linkedInUrl,
            List<String> skills
    ) {
        developer.setName(helper.requireNonBlank(name, "name"));
        developer.setEmail(helper.requireNonBlank(email, "email"));
        developer.setPhoneNumber(helper.requireNonBlank(phoneNumber, "phoneNumber"));
        developer.setBio(helper.requireNonBlank(bio, "bio"));
        developer.setCity(helper.trimToNull(city));
        developer.setYearsOfExperience(yearsOfExperience);
        developer.setGithubInURL(helper.trimToNull(githubUrl));
        developer.setLinkedInURL(helper.trimToNull(linkedInUrl));
        developer.setSkills(helper.resolveSkills(skills));
    }

    private DeveloperResponse.OwnedProjectSummary toOwnedSummary(Project project) {
        return new DeveloperResponse.OwnedProjectSummary(project.getProjectId(), project.getProjectTitle());
    }

    private DeveloperResponse.JoinedProjectSummary toJoinedSummary(ProjectMember membership) {
        return new DeveloperResponse.JoinedProjectSummary(
                membership.getProject().getProjectId(),
                membership.getProject().getProjectTitle(),
                membership.getRole()
        );
    }
}
