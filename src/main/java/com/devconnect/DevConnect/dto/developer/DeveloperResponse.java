package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO representing a developer profile with bounded project summaries.
 */
public class DeveloperResponse {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedInUrl;
    private List<String> skills;
    private List<OwnedProjectSummary> ownedProjects;
    private List<JoinedProjectSummary> joinedProjects;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponse() {}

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<OwnedProjectSummary> getOwnedProjects() {
        return ownedProjects;
    }

    public void setOwnedProjects(List<OwnedProjectSummary> ownedProjects) {
        this.ownedProjects = ownedProjects;
    }

    public List<JoinedProjectSummary> getJoinedProjects() {
        return joinedProjects;
    }

    public void setJoinedProjects(List<JoinedProjectSummary> joinedProjects) {
        this.joinedProjects = joinedProjects;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Bounded summary of a project owned by the developer.
     */
    public static class OwnedProjectSummary {
        private Long projectId;
        private String projectTitle;

        public OwnedProjectSummary() {}

        public OwnedProjectSummary(Long projectId, String projectTitle) {
            this.projectId = projectId;
            this.projectTitle = projectTitle;
        }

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
    }

    /**
     * Bounded summary of a project joined by the developer.
     */
    public static class JoinedProjectSummary {
        private Long projectId;
        private String projectTitle;
        private ProjectMemberRole role;

        public JoinedProjectSummary() {}

        public JoinedProjectSummary(Long projectId, String projectTitle, ProjectMemberRole role) {
            this.projectId = projectId;
            this.projectTitle = projectTitle;
            this.role = role;
        }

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

        public ProjectMemberRole getRole() {
            return role;
        }

        public void setRole(ProjectMemberRole role) {
            this.role = role;
        }
    }
}
