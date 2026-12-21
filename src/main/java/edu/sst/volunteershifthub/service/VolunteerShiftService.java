package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;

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
        var shift = new VolunteerShift();
        shift.setTitle(request.title());
        shift.setDescription(request.description());
        shift.setTags(request.tags());
        shift.setOwner(owner(request.ownerId()));
        return save(shift);
    }

    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        var shift = require(id);
        shift.setTitle(request.title());
        shift.setDescription(request.description());
        shift.setTags(request.tags());
        shift.setOwner(owner(request.ownerId()));
        return save(shift);
    }

    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        var shift = require(id);
        if (request.title() != null) {
            shift.setTitle(request.title());
        }
        if (request.description() != null) {
            shift.setDescription(request.description());
        }
        if (request.tags() != null) {
            shift.setTags(request.tags());
        }
        if (request.ownerId() != null) {
            shift.setOwner(owner(request.ownerId()));
        }
        return save(shift);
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

    private VolunteerShiftResponse save(VolunteerShift shift) {
        if (shift.getTitle() == null || shift.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title is required");
        }
        if (shift.getDescription() == null || shift.getDescription().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "description is required");
        }
        if (shift.getTags() == null || shift.getTags().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags are required");
        }
        try {
            return response(repository.saveAndFlush(shift));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflicting record", exception);
        }
    }

    private VolunteerShiftResponse response(VolunteerShift shift) {
        return new VolunteerShiftResponse(shift.getId(), shift.getTitle(), shift.getDescription(), shift.getTags(), shift.getOwner().getId());
    }
}
