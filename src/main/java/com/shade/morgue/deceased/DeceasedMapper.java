package com.shade.morgue.deceased;

import com.shade.morgue.deceased.dto.DeceasedResponse;
import org.springframework.stereotype.Component;

@Component
public class DeceasedMapper {

    DeceasedResponse toResponse(Deceased deceased) {
        return new DeceasedResponse(
                deceased.getId(),
                deceased.getDeceasedId(),
                deceased.isDeletionRequested(),
                deceased.getCreatedAt(),
                deceased.getLastModifiedAt()
        );
    }
}
