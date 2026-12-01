package com.shade.morgue.deceased;

import com.shade.morgue.deceased.dto.UpdateDeceasedRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeceasedService {

    private final DeceasedRepository deceasedRepository;

    private DeceasedService(DeceasedRepository deceasedRepository) {
        this.deceasedRepository = deceasedRepository;
    }

    public Deceased update(UUID id, UpdateDeceasedRequest request) {
        Deceased deceased = deceasedRepository.findById(id)
                .orElseThrow(() -> new DeceasedNotFoundException(id));

        if (request.deceasedId() != null) {
            deceased.setDeceasedId(request.deceasedId());
        }

        if (request.deletionRequested() != null) {
            deceased.setDeletionRequested(request.deletionRequested());
        }

        return deceasedRepository.save(deceased);
    }
}
