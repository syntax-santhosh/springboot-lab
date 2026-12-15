package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request DTO for partial updates (PATCH) of a project.
 * Tracks field presence via setter invocations so omitted fields stay unchanged,
 * explicit nulls clear optional fields, and explicit nulls on required fields are rejected.
 */
public class PatchProjectRequest {

    private String projectTitle;
    private boolean projectTitleProvided;

    private String projectDescription;
    private boolean projectDescriptionProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    private String gitHubUrl;
    private boolean gitHubUrlProvided;

    private List<String> skills;
    private boolean skillsProvided;

    private List<String> techStack;
    private boolean techStackProvided;

    private List<ProjectMemberRequest> members;
    private boolean membersProvided;

    public PatchProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public boolean isProjectTitleProvided() {
        return projectTitleProvided;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
        this.projectDescriptionProvided = true;
    }

    public boolean isProjectDescriptionProvided() {
        return projectDescriptionProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlProvided = true;
    }

    public boolean isGitHubUrlProvided() {
        return gitHubUrlProvided;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    public boolean isSkillsProvided() {
        return skillsProvided;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackProvided = true;
    }

    public boolean isTechStackProvided() {
        return techStackProvided;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
        this.membersProvided = true;
    }

    public boolean isMembersProvided() {
        return membersProvided;
    }
}
