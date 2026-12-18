package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.Set;

// Every field is optional. A null field means "not supplied" and is left unchanged.
public record OrganizerProfilePatchRequest(
        @Size(max = 150) String organizationName,
        @Email @Size(max = 254) String contactEmail,
        @Size(max = 1000) String mission,
        Set<String> causes
) {
}