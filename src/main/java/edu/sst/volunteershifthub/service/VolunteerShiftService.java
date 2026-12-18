package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileRepository profileRepository;

    public VolunteerShiftService(VolunteerShiftRepository shiftRepository,
                                 OrganizerProfileRepository profileRepository) {
        this.shiftRepository = shiftRepository;
        this.profileRepository = profileRepository;
    }

    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        OrganizerProfile owner = getOwner(request.ownerId());
        VolunteerShift shift = new VolunteerShift(
                request.title(),
                request.description(),
                copyTags(request.tags()),
                owner
        );
        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return shiftRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift shift = getEntity(id);
        shift.setTitle(request.title());
        shift.setDescription(request.description());
        shift.setTags(copyTags(request.tags()));
        return toResponse(shift);
    }

    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift shift = getEntity(id);
        if (request.title() != null) {
            shift.setTitle(request.title());
        }
        if (request.description() != null) {
            shift.setDescription(request.description());
        }
        if (request.tags() != null) {
            shift.setTags(copyTags(request.tags()));
        }
        return toResponse(shift);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' is required");
        }
        return shiftRepository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found: " + ownerId);
        }
        return shiftRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private VolunteerShift getEntity(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Listing not found: " + id));
    }

    private OrganizerProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Owner not found: " + ownerId));
    }

    private Set<String> copyTags(Set<String> tags) {
        return tags == null ? new HashSet<>() : new HashSet<>(tags);
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                shift.getTags(),
                shift.getOwner().getId()
        );
    }
}