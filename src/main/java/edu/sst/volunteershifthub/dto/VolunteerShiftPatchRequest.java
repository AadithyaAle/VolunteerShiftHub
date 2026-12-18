package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Size;
import java.util.Set;

// Every field is optional. A null field means "not supplied" and is left unchanged.
public record VolunteerShiftPatchRequest(
        @Size(max = 150) String title,
        @Size(max = 2000) String description,
        Set<String> tags
) {
}