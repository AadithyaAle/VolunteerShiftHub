package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record OrganizerProfileReplaceRequest(
        @NotBlank @Size(max = 150) String organizationName,
        @NotBlank @Email @Size(max = 254) String contactEmail,
        @Size(max = 1000) String mission,
        Set<String> causes
) {
}