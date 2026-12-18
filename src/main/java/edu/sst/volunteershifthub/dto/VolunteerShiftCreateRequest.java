package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record VolunteerShiftCreateRequest(
        @NotNull Long ownerId,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 2000) String description,
        Set<String> tags
) {
}