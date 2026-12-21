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
public class VolunteerShiftService {
    private final VolunteerShiftRepository repository;
    private final OrganizerProfileRepository profiles;
    public VolunteerShiftService(VolunteerShiftRepository repository, OrganizerProfileRepository profiles) {
        this.repository = repository;
        this.profiles = profiles;
    }

    private VolunteerShift require(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }

    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        var entity = new VolunteerShift();
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setTags(request.tags());
        entity.setOwner(owner(request.ownerId()));
        return save(entity);
    }

    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        var entity = require(id);
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setTags(request.tags());
        entity.setOwner(owner(request.ownerId()));
        return save(entity);
    }

    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        var entity = require(id);
        if (request.title() != null) {
            entity.setTitle(request.title());
        }
        if (request.description() != null) {
            entity.setDescription(request.description());
        }
        if (request.tags() != null) {
            entity.setTags(request.tags());
        }
        if (request.ownerId() != null) {
            entity.setOwner(owner(request.ownerId()));
        }
        return save(entity);
    }

    public VolunteerShiftResponse findById(Long id) {
        return response(require(id));
    }

    public List<VolunteerShiftResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    public List<VolunteerShiftResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(tag).stream().map(this::response).toList();
    }

    private OrganizerProfile owner(Long id) {
        return profiles.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
    }

    public List<VolunteerShiftResponse> findByOwnerId(Long id) {
        owner(id);
        return repository.findByOwner_Id(id).stream().map(this::response).toList();
    }

    private VolunteerShiftResponse save(VolunteerShift entity) {
        if (entity.getTitle() == null || entity.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title is required");
        }
        if (entity.getDescription() == null || entity.getDescription().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "description is required");
        }
        if (entity.getTags() == null || entity.getTags().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags are required");
        }
        try {
            return response(repository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflicting record", exception);
        }
    }

    private VolunteerShiftResponse response(VolunteerShift entity) {
        return new VolunteerShiftResponse(entity.getId(), entity.getTitle(), entity.getDescription(), entity.getTags(), entity.getOwner().getId());
    }
}
