package edu.sst.volunteershifthub.dto;

import java.util.Set;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

public record OrganizerProfileReplaceRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 4096) String mission,
        @NotEmpty Set<@NotBlank @Size(max = 255) String> tags
) {}
