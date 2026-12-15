package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.mapper.SkillMapperHelper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillMapperHelper helper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMapper projectMapper,
            SkillMapperHelper helper
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.helper = helper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(projectMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        String trimmedSkill = helper.requireNonBlank(skill, "skill");
        return projectRepository.findProjectsBySkill(trimmedSkill).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Developer not found with id: " + developerId
            );
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = resolveDeveloperOrThrow(request.getOwnerId(), "ownerId");
        Map<Long, Developer> resolvedMembers = resolveMemberDevelopers(request.getMembers());

        Project project = projectMapper.toEntity(request, owner, resolvedMembers);
        ensureNoDuplicateProject(owner.getId(), project.getProjectTitle(), null);

        Project saved = projectRepository.saveAndFlush(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project existing = findProjectOrThrow(projectId);
        Developer owner = resolveDeveloperOrThrow(request.getOwnerId(), "ownerId");
        String candidateTitle = helper.requireNonBlank(request.getProjectTitle(), "projectTitle");
        ensureNoDuplicateProject(owner.getId(), candidateTitle, projectId);

        Map<Long, Developer> resolvedMembers = resolveMemberDevelopers(request.getMembers());
        projectMapper.applyFullUpdate(existing, request, owner, resolvedMembers);

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project existing = findProjectOrThrow(projectId);

        Developer resolvedOwner = request.isOwnerIdProvided()
                ? resolveDeveloperOrThrow(request.getOwnerId(), "ownerId")
                : null;
        Long candidateOwnerId = resolvedOwner != null
                ? resolvedOwner.getId()
                : existing.getProjectOwner().getId();
        String candidateTitle = request.isProjectTitleProvided()
                ? helper.requireNonBlank(request.getProjectTitle(), "projectTitle")
                : existing.getProjectTitle();
        ensureNoDuplicateProject(candidateOwnerId, candidateTitle, projectId);

        Map<Long, Developer> resolvedMembers = request.isMembersProvided()
                ? resolveMemberDevelopers(request.getMembers())
                : Collections.emptyMap();

        projectMapper.applyPartialUpdate(existing, request, resolvedOwner, resolvedMembers);

        Project saved = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(saved);
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId
                ));
    }

    private Developer resolveDeveloperOrThrow(Long developerId, String fieldName) {
        if (developerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId
                ));
    }

    private Map<Long, Developer> resolveMemberDevelopers(List<ProjectMemberRequest> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Developer> resolved = new HashMap<>();
        for (ProjectMemberRequest memberRequest : memberRequests) {
            Long devId = memberRequest.getDeveloperId();
            Developer dev = resolveDeveloperOrThrow(devId, "member developerId");
            resolved.put(devId, dev);
        }
        return resolved;
    }

    private void ensureNoDuplicateProject(Long ownerId, String projectTitle, Long excludedProjectId) {
        boolean duplicate = excludedProjectId == null
                ? projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCase(ownerId, projectTitle)
                : projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                        ownerId, projectTitle, excludedProjectId);

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Owner already has a project titled: " + projectTitle
            );
        }
    }
}
