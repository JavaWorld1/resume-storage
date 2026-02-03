package exception.domain;

public class DuplicateEmailException extends DomainException {

    public DuplicateEmailException(String email) {
        super("Resume with email already exists: " + email);
    }
}