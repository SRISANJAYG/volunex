package edu.sst.volunteershifthub.dto;

import java.util.Set;
import jakarta.validation.constraints.*;

public record VolunteerShiftResponse(
        Long id,
        @Size(max = 255) String title,
        @Size(max = 4096) String description,
        Set<@NotBlank @Size(max = 255) String> tags,
        Long ownerId
) {}
