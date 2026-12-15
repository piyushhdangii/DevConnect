package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        ensureUniqueProfile(request.email(), request.phoneNumber(), null);

        Developer developer = new Developer();
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setSkills(resolveSkills(request.skillIds()));
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setGithubInURL(request.githubUrl());
        developer.setYearsOfExperience(toExperience(request.yearsOfExperience()));
        return toResponse(developerRepository.save(developer));
    }

    @Override
    public Optional<DeveloperResponse> replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Optional<Developer> existing = developerRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Developer developer = existing.get();
        ensureUniqueProfile(request.email(), request.phoneNumber(), id);
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setSkills(resolveSkills(request.skillIds()));
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setGithubInURL(request.githubUrl());
        developer.setYearsOfExperience(toExperience(request.yearsOfExperience()));
        return Optional.of(toResponse(developerRepository.saveAndFlush(developer)));
    }

    @Override
    public Optional<DeveloperResponse> updateDeveloper(Long id, PatchDeveloperRequest request) {
        Optional<Developer> existing = developerRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Developer developer = existing.get();
        String email = request.isEmailSet() ? requireText(request.getEmail(), "email") : developer.getEmail();
        String phoneNumber = request.isPhoneNumberSet()
                ? requireText(request.getPhoneNumber(), "phoneNumber")
                : developer.getPhoneNumber();
        ensureUniqueProfile(email, phoneNumber, id);

        if (request.isNameSet()) {
            developer.setName(requireText(request.getName(), "name"));
        }
        if (request.isEmailSet()) {
            developer.setEmail(email);
        }
        if (request.isPhoneNumberSet()) {
            developer.setPhoneNumber(phoneNumber);
        }
        if (request.isBioSet()) {
            developer.setBio(requireText(request.getBio(), "bio"));
        }
        if (request.isCitySet()) {
            developer.setCity(request.getCity());
        }
        if (request.isSkillIdsSet()) {
            developer.setSkills(resolveSkills(request.getSkillIds()));
        }
        if (request.isLinkedInUrlSet()) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.isGithubUrlSet()) {
            developer.setGithubInURL(request.getGithubUrl());
        }
        if (request.isYearsOfExperienceSet()) {
            developer.setYearsOfExperience(toExperience(request.getYearsOfExperience()));
        }

        return Optional.of(toResponse(developerRepository.saveAndFlush(developer)));
    }

    private void ensureUniqueProfile(String email, String phoneNumber, Long currentId) {
        developerRepository.findByEmail(email).filter(d -> !d.getId().equals(currentId))
                .ifPresent(d -> {
                    throw new ResourceConflictException("A developer with this email already exists");
                });
        developerRepository.findByPhoneNumber(phoneNumber).filter(d -> !d.getId().equals(currentId))
                .ifPresent(d -> {
                    throw new ResourceConflictException("A developer with this phone number already exists");
                });
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        if (skillIds.stream().anyMatch(id -> id == null)) {
            throw new InvalidRequestException("skillIds must not contain null values");
        }

        List<Long> distinctIds = skillIds.stream().distinct().toList();
        Map<Long, Skill> skillsById = new HashMap<>();
        skillRepository.findAllById(distinctIds).forEach(skill -> skillsById.put(skill.getId(), skill));
        if (skillsById.size() != distinctIds.size()) {
            throw new ResourceNotFoundException("One or more skills could not be found");
        }
        return distinctIds.stream().map(skillsById::get).toList();
    }

    private DeveloperResponse toResponse(Developer developer) {
        List<Long> skillIds = developer.getSkills().stream().map(Skill::getId).toList();
        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                skillIds,
                developer.getLinkedInURL(),
                developer.getGithubInURL(),
                developer.getYearsOfExperience(),
                developer.getCreatedAt(),
                developer.getUpdatedAt());
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(field + " must not be null or blank");
        }
        return value;
    }

    private Double toExperience(Integer yearsOfExperience) {
        return yearsOfExperience == null ? null : yearsOfExperience.doubleValue();
    }
}
