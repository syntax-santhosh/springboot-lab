package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO representing a project with bounded owner and member summaries.
 */
public class ProjectResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private String gitHubUrl;
    private OwnerSummary owner;
    private List<String> skills;
    private List<String> techStack;
    private List<MemberSummary> members;
    private LocalDateTime projectCreatedAt;

    public ProjectResponse() {}

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public OwnerSummary getOwner() {
        return owner;
    }

    public void setOwner(OwnerSummary owner) {
        this.owner = owner;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public List<MemberSummary> getMembers() {
        return members;
    }

    public void setMembers(List<MemberSummary> members) {
        this.members = members;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }

    /**
     * Bounded summary of the project owner.
     */
    public static class OwnerSummary {
        private Long id;
        private String name;
        private String email;

        public OwnerSummary() {}

        public OwnerSummary(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    /**
     * Bounded summary of a project member.
     */
    public static class MemberSummary {
        private Long developerId;
        private String developerName;
        private ProjectMemberRole role;
        private LocalDateTime joinedAt;

        public MemberSummary() {}

        public MemberSummary(Long developerId, String developerName, ProjectMemberRole role, LocalDateTime joinedAt) {
            this.developerId = developerId;
            this.developerName = developerName;
            this.role = role;
            this.joinedAt = joinedAt;
        }

        public Long getDeveloperId() {
            return developerId;
        }

        public void setDeveloperId(Long developerId) {
            this.developerId = developerId;
        }

        public String getDeveloperName() {
            return developerName;
        }

        public void setDeveloperName(String developerName) {
            this.developerName = developerName;
        }

        public ProjectMemberRole getRole() {
            return role;
        }

        public void setRole(ProjectMemberRole role) {
            this.role = role;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }

        public void setJoinedAt(LocalDateTime joinedAt) {
            this.joinedAt = joinedAt;
        }
    }
}
