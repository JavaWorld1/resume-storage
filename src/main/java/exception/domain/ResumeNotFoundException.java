package exception.domain;

import java.util.UUID;

public class ResumeNotFoundException extends DomainException {

    public ResumeNotFoundException(UUID id) {
        super("Resume not found: " + id);
    }
}