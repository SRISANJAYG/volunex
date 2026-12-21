package edu.sst.volunteershifthub.dto;

import java.util.Set;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record VolunteerShiftPatchRequest(
        @Size(max = 255) String title,
        @Size(max = 4096) String description,
        @Size(min = 1) Set<@NotBlank @Size(max = 255) String> tags,
        @Positive Long ownerId
) {}
