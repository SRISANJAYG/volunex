package edu.sst.volunteershifthub.dto;

import java.util.Set;
import jakarta.validation.constraints.*;

public record OrganizerProfileResponse(
        Long id,
        @Size(max = 255) String name,
        @Email @Size(max = 255) String email,
        @Size(max = 4096) String mission,
        Set<@NotBlank @Size(max = 255) String> tags
) {}
