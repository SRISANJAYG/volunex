package edu.sst.volunteershifthub.dto;

import java.util.Set;

public record OrganizerProfileResponse(
        Long id,
        String name,
        String email,
        String mission,
        Set<String> tags
) {}
