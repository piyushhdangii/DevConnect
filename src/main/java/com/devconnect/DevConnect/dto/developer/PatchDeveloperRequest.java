package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Omitted properties are unchanged. Explicit null clears optional values and skillIds;
 * null for required profile fields is rejected.
 */
public class PatchDeveloperRequest {
    @Size(min = 2, max = 100)
    private String name;
    @Email
    @Size(max = 255)
    private String email;
    @Size(max = 255)
    private String phoneNumber;
    @Size(max = 1000)
    private String bio;
    @Size(max = 100)
    private String city;
    private List<Long> skillIds;
    @Size(max = 255)
    private String linkedInUrl;
    @Size(max = 255)
    private String githubUrl;
    @PositiveOrZero
    @Max(60)
    private Integer yearsOfExperience;

    private boolean nameSet;
    private boolean emailSet;
    private boolean phoneNumberSet;
    private boolean bioSet;
    private boolean citySet;
    private boolean skillIdsSet;
    private boolean linkedInUrlSet;
    private boolean githubUrlSet;
    private boolean yearsOfExperienceSet;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; nameSet = true; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; emailSet = true; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; phoneNumberSet = true; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; bioSet = true; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; citySet = true; }
    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; skillIdsSet = true; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; linkedInUrlSet = true; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; githubUrlSet = true; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; yearsOfExperienceSet = true; }

    public boolean isNameSet() { return nameSet; }
    public boolean isEmailSet() { return emailSet; }
    public boolean isPhoneNumberSet() { return phoneNumberSet; }
    public boolean isBioSet() { return bioSet; }
    public boolean isCitySet() { return citySet; }
    public boolean isSkillIdsSet() { return skillIdsSet; }
    public boolean isLinkedInUrlSet() { return linkedInUrlSet; }
    public boolean isGithubUrlSet() { return githubUrlSet; }
    public boolean isYearsOfExperienceSet() { return yearsOfExperienceSet; }
}
