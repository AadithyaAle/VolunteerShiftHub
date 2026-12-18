package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class OrganizerProfileService {

    private final OrganizerProfileRepository repository;

    public OrganizerProfileService(OrganizerProfileRepository repository) {
        this.repository = repository;
    }

    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        ensureEmailAvailable(request.contactEmail(), null);
        OrganizerProfile profile = new OrganizerProfile(
                request.organizationName(),
                request.contactEmail(),
                request.mission(),
                copyTags(request.causes())
        );
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile profile = getEntity(id);
        ensureEmailAvailable(request.contactEmail(), id);
        profile.setOrganizationName(request.organizationName());
        profile.setContactEmail(request.contactEmail());
        profile.setMission(request.mission());
        profile.setCauses(copyTags(request.causes()));
        return toResponse(profile);
    }

    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile profile = getEntity(id);
        if (request.organizationName() != null) {
            profile.setOrganizationName(request.organizationName());
        }
        if (request.contactEmail() != null) {
            ensureEmailAvailable(request.contactEmail(), id);
            profile.setContactEmail(request.contactEmail());
        }
        if (request.mission() != null) {
            profile.setMission(request.mission());
        }
        if (request.causes() != null) {
            profile.setCauses(copyTags(request.causes()));
        }
        return toResponse(profile);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' is required");
        }
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private OrganizerProfile getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer profile not found: " + id));
    }

    // currentId is null on create; on update it is the profile being changed,
    // so that profile may keep its own email.
    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Contact email already in use: " + email);
            }
        });
    }

    private Set<String> copyTags(Set<String> tags) {
        return tags == null ? new HashSet<>() : new HashSet<>(tags);
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getContactEmail(),
                profile.getMission(),
                profile.getCauses()
        );
    }
}