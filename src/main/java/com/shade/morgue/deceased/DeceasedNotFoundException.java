package com.shade.morgue.deceased;

import java.util.UUID;

public class DeceasedNotFoundException extends RuntimeException {
    public DeceasedNotFoundException(UUID id) {
        super("Deceased with ID " + id + " was not found");
    }
}
