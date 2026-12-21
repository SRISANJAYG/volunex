package edu.sst.volunteershifthub.dto;

import java.util.Set;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

public record OrganizerProfilePatchRequest(
        @Size(max = 255) String name,
        @Email @Size(max = 255) String email,
        @Size(max = 4096) String mission,
        @Size(min = 1) Set<@NotBlank @Size(max = 255) String> tags
) {}
