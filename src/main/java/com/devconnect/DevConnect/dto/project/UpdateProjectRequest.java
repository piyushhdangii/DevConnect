package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateProjectRequest(
        @NotBlank @Size(max = 255) String projectTitle,
        @NotBlank String projectDescription,
        @NotNull List<String> skills,
        @NotNull Long ownerId,
        @NotNull List<Long> techStackIds,
        @Size(max = 255) String githubUrl) {
}
