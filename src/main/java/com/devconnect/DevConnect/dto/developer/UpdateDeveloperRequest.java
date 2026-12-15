package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateDeveloperRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 255) String phoneNumber,
        @NotBlank @Size(max = 1000) String bio,
        @Size(max = 100) String city,
        @NotNull List<Long> skillIds,
        @Size(max = 255) String linkedInUrl,
        @Size(max = 255) String githubUrl,
        @PositiveOrZero @Max(60) Integer yearsOfExperience) {
}
