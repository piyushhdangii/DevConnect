package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Omitted properties are unchanged. Explicit null clears optional values and collections;
 * null for the title, description, or owner is rejected.
 */
public class PatchProjectRequest {
    @Size(max = 255)
    private String projectTitle;
    private String projectDescription;
    private List<String> skills;
    private Long ownerId;
    private List<Long> techStackIds;
    @Size(max = 255)
    private String githubUrl;

    private boolean projectTitleSet;
    private boolean projectDescriptionSet;
    private boolean skillsSet;
    private boolean ownerIdSet;
    private boolean techStackIdsSet;
    private boolean githubUrlSet;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; projectTitleSet = true; }
    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; projectDescriptionSet = true; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; skillsSet = true; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; ownerIdSet = true; }
    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> techStackIds) { this.techStackIds = techStackIds; techStackIdsSet = true; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; githubUrlSet = true; }

    public boolean isProjectTitleSet() { return projectTitleSet; }
    public boolean isProjectDescriptionSet() { return projectDescriptionSet; }
    public boolean isSkillsSet() { return skillsSet; }
    public boolean isOwnerIdSet() { return ownerIdSet; }
    public boolean isTechStackIdsSet() { return techStackIdsSet; }
    public boolean isGithubUrlSet() { return githubUrlSet; }
}
