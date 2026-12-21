package edu.sst.volunteershifthub.dto;

import java.util.Set;
import jakarta.validation.constraints.*;

public record OrganizerProfileReplaceRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 4096) String mission,
        @NotEmpty Set<@NotBlank @Size(max = 255) String> tags
) {}
