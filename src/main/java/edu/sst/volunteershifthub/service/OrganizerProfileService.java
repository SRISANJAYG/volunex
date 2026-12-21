package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@Transactional
public class OrganizerProfileService {
    private final OrganizerProfileRepository repository;

    public OrganizerProfileService(OrganizerProfileRepository repository) {
        this.repository = repository;
    }

    private OrganizerProfile require(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }

    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        var profile = new OrganizerProfile();
        profile.setName(request.name());
        profile.setEmail(request.email());
        profile.setMission(request.mission());
        profile.setTags(request.tags());
        return save(profile);
    }

    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        var profile = require(id);
        profile.setName(request.name());
        profile.setEmail(request.email());
        profile.setMission(request.mission());
        profile.setTags(request.tags());
        return save(profile);
    }

    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        var profile = require(id);
        if (request.name() != null) {
            profile.setName(request.name());
        }
        if (request.email() != null) {
            profile.setEmail(request.email());
        }
        if (request.mission() != null) {
            profile.setMission(request.mission());
        }
        if (request.tags() != null) {
            profile.setTags(request.tags());
        }
        return save(profile);
    }

    public OrganizerProfileResponse findById(Long id) {
        return response(require(id));
    }

    public List<OrganizerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    public List<OrganizerProfileResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(tag).stream().map(this::response).toList();
    }

    private OrganizerProfileResponse save(OrganizerProfile profile) {
        if (profile.getName() == null || profile.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        if (profile.getEmail() == null || profile.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email is required");
        }
        if (profile.getMission() == null || profile.getMission().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "mission is required");
        }
        if (profile.getTags() == null || profile.getTags().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags are required");
        }
        profile.setEmail(profile.getEmail().trim().toLowerCase(Locale.ROOT));
        var existing = repository.findByEmailIgnoreCase(profile.getEmail());
        if (existing.isPresent() && !Objects.equals(existing.get().getId(), profile.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        try {
            return response(repository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflicting record", exception);
        }
    }

    private OrganizerProfileResponse response(OrganizerProfile profile) {
        return new OrganizerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(), profile.getMission(), profile.getTags());
    }
}
