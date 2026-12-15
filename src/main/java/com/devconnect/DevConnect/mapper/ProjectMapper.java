package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Maps between Project persistence entities and Project DTOs.
 */
@Component
public class ProjectMapper {

    private final SkillMapperHelper helper;

    public ProjectMapper(SkillMapperHelper helper) {
        this.helper = helper;
    }

    public Project toEntity(
            CreateProjectRequest request,
            Developer owner,
            Map<Long, Developer> resolvedMembers
    ) {
        Project project = new Project();
        applyProjectFields(
                project,
                request.getProjectTitle(),
                request.getProjectDescription(),
                request.getGitHubUrl(),
                request.getSkills(),
                request.getTechStack(),
                owner,
                request.getMembers(),
                resolvedMembers
        );
        return project;
    }

    public void applyFullUpdate(
            Project project,
            UpdateProjectRequest request,
            Developer owner,
            Map<Long, Developer> resolvedMembers
    ) {
        applyProjectFields(
                project,
                request.getProjectTitle(),
                request.getProjectDescription(),
                request.getGitHubUrl(),
                request.getSkills(),
                request.getTechStack(),
                owner,
                request.getMembers(),
                resolvedMembers
        );
    }

    public void applyPartialUpdate(
            Project project,
            PatchProjectRequest request,
            Developer resolvedOwner,
            Map<Long, Developer> resolvedMembers
    ) {
        if (request.isProjectTitleProvided()) {
            project.setProjectTitle(helper.requireNonBlank(request.getProjectTitle(), "projectTitle"));
        }
        if (request.isProjectDescriptionProvided()) {
            project.setProjectDescription(helper.requireNonBlank(request.getProjectDescription(), "projectDescription"));
        }
        if (request.isOwnerIdProvided()) {
            project.setProjectOwner(resolvedOwner);
        }
        if (request.isGitHubUrlProvided()) {
            project.setGitHubUrl(helper.trimToNull(request.getGitHubUrl()));
        }
        if (request.isSkillsProvided()) {
            project.setSkills(helper.normalizeSkillNames(request.getSkills()));
        }
        if (request.isTechStackProvided()) {
            project.setTechStack(helper.resolveSkills(request.getTechStack()));
        }
        if (request.isMembersProvided()) {
            applyMembers(project, request.getMembers(), resolvedMembers);
        }
    }

    private void applyProjectFields(
            Project project,
            String projectTitle,
            String projectDescription,
            String gitHubUrl,
            List<String> skills,
            List<String> techStack,
            Developer owner,
            List<ProjectMemberRequest> memberRequests,
            Map<Long, Developer> resolvedMembers
    ) {
        project.setProjectTitle(helper.requireNonBlank(projectTitle, "projectTitle"));
        project.setProjectDescription(helper.requireNonBlank(projectDescription, "projectDescription"));
        project.setGitHubUrl(helper.trimToNull(gitHubUrl));
        project.setProjectOwner(owner);
        project.setSkills(helper.normalizeSkillNames(skills));
        project.setTechStack(helper.resolveSkills(techStack));
        applyMembers(project, memberRequests, resolvedMembers);
    }

    /**
     * Synchronizes a project's member collection with the requested member list,
     * preserving existing ProjectMember rows where possible to avoid delete/insert ordering conflicts.
     */
    private void applyMembers(
            Project project,
            List<ProjectMemberRequest> memberRequests,
            Map<Long, Developer> resolvedDevelopers
    ) {
        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        if (memberRequests == null || memberRequests.isEmpty()) {
            project.getMembers().clear();
            return;
        }

        Map<Long, ProjectMember> existingByDevId = new HashMap<>();
        for (ProjectMember existing : project.getMembers()) {
            existingByDevId.put(existing.getDeveloper().getId(), existing);
        }

        Set<Long> requestedDevIds = new HashSet<>();
        List<ProjectMember> updatedMembers = new ArrayList<>();

        for (ProjectMemberRequest req : memberRequests) {
            if (req.getDeveloperId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "member developerId is required");
            }
            if (!requestedDevIds.add(req.getDeveloperId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate developerId in project members: " + req.getDeveloperId()
                );
            }

            Developer developer = resolvedDevelopers.get(req.getDeveloperId());
            ProjectMemberRole role = req.getRole() != null ? req.getRole() : ProjectMemberRole.MEMBER;

            ProjectMember member = existingByDevId.get(req.getDeveloperId());
            if (member == null) {
                member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(developer);
            }
            member.setRole(role);
            updatedMembers.add(member);
        }

        project.getMembers().clear();
        project.getMembers().addAll(updatedMembers);
    }

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());

        Developer owner = project.getProjectOwner();
        if (owner != null) {
            response.setOwner(new ProjectResponse.OwnerSummary(
                    owner.getId(),
                    owner.getName(),
                    owner.getEmail()
            ));
        }

        response.setSkills(project.getSkills() == null
                ? Collections.emptyList()
                : new ArrayList<>(project.getSkills()));

        response.setTechStack(project.getTechStack() == null
                ? Collections.emptyList()
                : project.getTechStack().stream().map(Skill::getName).toList());

        response.setMembers(project.getMembers() == null
                ? Collections.emptyList()
                : project.getMembers().stream().map(this::toMemberSummary).toList());

        return response;
    }

    private ProjectResponse.MemberSummary toMemberSummary(ProjectMember member) {
        return new ProjectResponse.MemberSummary(
                member.getDeveloper().getId(),
                member.getDeveloper().getName(),
                member.getRole(),
                member.getJoinedAt()
        );
    }
}
