package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.findDistinctBySkill(skill).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer " + developerId + " could not be found");
        }
        return projectRepository.findDistinctByDeveloperId(developerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        Project project = new Project();
        project.setProjectTitle(request.projectTitle());
        project.setProjectDescription(request.projectDescription());
        project.setSkills(copyStrings(request.skills()));
        project.setProjectOwner(resolveOwner(request.ownerId()));
        project.setTechStack(resolveTechStack(request.techStackIds()));
        project.setGitHubUrl(request.githubUrl());
        return toResponse(projectRepository.save(project));
    }

    @Override
    public Optional<ProjectResponse> replaceProject(Long projectId, UpdateProjectRequest request) {
        Optional<Project> existing = projectRepository.findById(projectId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Project project = existing.get();
        project.setProjectTitle(request.projectTitle());
        project.setProjectDescription(request.projectDescription());
        project.setSkills(copyStrings(request.skills()));
        project.setProjectOwner(resolveOwner(request.ownerId()));
        project.setTechStack(resolveTechStack(request.techStackIds()));
        project.setGitHubUrl(request.githubUrl());
        return Optional.of(toResponse(projectRepository.save(project)));
    }

    @Override
    public Optional<ProjectResponse> updateProject(Long projectId, PatchProjectRequest request) {
        Optional<Project> existing = projectRepository.findById(projectId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Project project = existing.get();
        if (request.isProjectTitleSet()) {
            project.setProjectTitle(requireText(request.getProjectTitle(), "projectTitle"));
        }
        if (request.isProjectDescriptionSet()) {
            project.setProjectDescription(requireText(request.getProjectDescription(), "projectDescription"));
        }
        if (request.isSkillsSet()) {
            project.setSkills(copyStrings(request.getSkills()));
        }
        if (request.isOwnerIdSet()) {
            if (request.getOwnerId() == null) {
                throw new InvalidRequestException("ownerId must not be null");
            }
            project.setProjectOwner(resolveOwner(request.getOwnerId()));
        }
        if (request.isTechStackIdsSet()) {
            project.setTechStack(resolveTechStack(request.getTechStackIds()));
        }
        if (request.isGithubUrlSet()) {
            project.setGitHubUrl(request.getGithubUrl());
        }
        return Optional.of(toResponse(projectRepository.save(project)));
    }

    private Developer resolveOwner(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer " + ownerId + " could not be found"));
    }

    private List<Skill> resolveTechStack(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        if (skillIds.stream().anyMatch(id -> id == null)) {
            throw new InvalidRequestException("techStackIds must not contain null values");
        }

        List<Long> distinctIds = skillIds.stream().distinct().toList();
        Map<Long, Skill> skillsById = new HashMap<>();
        skillRepository.findAllById(distinctIds).forEach(skill -> skillsById.put(skill.getId(), skill));
        if (skillsById.size() != distinctIds.size()) {
            throw new ResourceNotFoundException("One or more skills could not be found");
        }
        return distinctIds.stream().map(skillsById::get).toList();
    }

    private List<String> copyStrings(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(field + " must not be null or blank");
        }
        return value;
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getProjectDescription(),
                List.copyOf(project.getSkills()),
                project.getProjectOwner().getId(),
                project.getTechStack().stream().map(Skill::getId).toList(),
                project.getGitHubUrl(),
                project.getProjectCreatedAt());
    }
}
