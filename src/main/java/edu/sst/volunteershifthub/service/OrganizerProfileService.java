package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.*;
import edu.sst.volunteershifthub.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.*;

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
        var entity = new OrganizerProfile();
        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setMission(request.mission());
        entity.setTags(request.tags());
        return save(entity);
    }

    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        var entity = require(id);
        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setMission(request.mission());
        entity.setTags(request.tags());
        return save(entity);
    }

    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        var entity = require(id);
        if (request.name() != null) {
            entity.setName(request.name());
        }
        if (request.email() != null) {
            entity.setEmail(request.email());
        }
        if (request.mission() != null) {
            entity.setMission(request.mission());
        }
        if (request.tags() != null) {
            entity.setTags(request.tags());
        }
        return save(entity);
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

    private OrganizerProfileResponse save(OrganizerProfile entity) {
        if (entity.getName() == null || entity.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        if (entity.getEmail() == null || entity.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email is required");
        }
        if (entity.getMission() == null || entity.getMission().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "mission is required");
        }
        if (entity.getTags() == null || entity.getTags().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags are required");
        }
        entity.setEmail(entity.getEmail().trim().toLowerCase(Locale.ROOT));
        var existing = repository.findByEmailIgnoreCase(entity.getEmail());
        if (existing.isPresent() && !Objects.equals(existing.get().getId(), entity.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        try {
            return response(repository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflicting record", exception);
        }
    }

    private OrganizerProfileResponse response(OrganizerProfile entity) {
        return new OrganizerProfileResponse(entity.getId(), entity.getName(), entity.getEmail(), entity.getMission(), entity.getTags());
    }
}
