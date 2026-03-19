package service;

import exception.ServiceException;
import exception.domain.DuplicateEmailException;
import exception.domain.ResumeNotFoundException;
import exception.domain.ValidationException;
import exception.infrastructure.RepositoryException;
import model.Resume;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.ResumeRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);

    // Regex который:
    // 1. Отклоняет дефис в начале/конце домена
    // 2. Требует буквы в зоне (отклоняет цифры)
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9]+(?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9]+" +
                    "(?:[A-Za-z0-9-]*[A-Za-z0-9])?)*\\.[A-Za-z]{2,}$");

    private final ResumeRepository repository;

    public ResumeService(ResumeRepository repository) {
        this.repository = repository;
    }

    // ===================== ВАЛИДАЦИЯ =====================

    private void validateNotNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new ValidationException(fieldName + " cannot be null");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ValidationException("Email is required");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Invalid email format: " + email);
        }
    }

    // ===================== READ =====================

    public Resume getById(UUID id) {
        validateNotNull(id, "Resume ID");

        try {
            return repository.findById(id)
                    .orElseThrow(() -> new ResumeNotFoundException(id));
        } catch (RepositoryException e) {
            throw new ServiceException("Failed to get resume by ID", e);
        }
    }

    public List<Resume> getAll() {
        try {
            return repository.findAll();
        } catch (RepositoryException e) {
            throw new ServiceException("Failed to get all resumes", e);
        }
    }

    // ===================== CREATE =====================

    public void create(Resume resume) {
        validateNotNull(resume, "Resume");
        validateEmail(resume.getEmail());

        // Проверка дубликата email
        checkDuplicateEmail(resume.getEmail());

        try {
            repository.save(resume);
            log.info("Created resume: {} ({})", resume.getFullName(), resume.getEmail());
        } catch (RepositoryException e) {
            if (isDuplicateEmail(e)) {
                throw new DuplicateEmailException(resume.getEmail());
            }
            throw new ServiceException("Failed to create resume", e);
        }
    }

    private void checkDuplicateEmail(String email) {
        // Обращаемся напрямую к базе данных, это сработает мгновенно
        boolean emailExists = repository.existsByEmail(email);

        if (emailExists) {
            throw new DuplicateEmailException(email);
        }
    }

    // ===================== UPDATE =====================

    public void update(UUID id, Resume updatedResume) {
        validateNotNull(id, "Resume ID");
        validateNotNull(updatedResume, "Updated resume");
        validateEmail(updatedResume.getEmail());

        try {
            Resume existing = getById(id);

            // Если email меняется - проверяем на дубликат
            if (!existing.getEmail().equals(updatedResume.getEmail())) {
                checkDuplicateEmail(updatedResume.getEmail());
            }

            existing.update(
                    updatedResume.getFullName(),
                    updatedResume.getEmail(),
                    updatedResume.getExperienceYears(),
                    updatedResume.getStatus()
            );

            repository.update(existing);
            log.info("Updated resume with ID: {}", id);

        } catch (RepositoryException e) {
            if (isDuplicateEmail(e)) {
                throw new DuplicateEmailException(updatedResume.getEmail());
            }
            throw new ServiceException("Failed to update resume", e);
        }
    }

    // ===================== DELETE =====================

    public void delete(UUID id) {
        validateNotNull(id, "Resume ID");

        try {
            // Проверяем существование
            getById(id);

            repository.deleteById(id);
            log.info("Deleted resume with ID: {}", id);

        } catch (RepositoryException e) {
            throw new ServiceException("Failed to delete resume", e);
        }
    }

    // ===================== CLEAR ALL =====================

    public void clearAll() {
        log.warn("Clearing ALL resumes from database");

        try {
            repository.clear();
            log.info("Database cleared successfully");
        } catch (RepositoryException e) {
            throw new ServiceException("Failed to clear database", e);
        }
    }

    // ===================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ =====================

    private boolean isDuplicateEmail(RepositoryException e) {
        if (e.getCause() instanceof SQLException sqlEx) {
            return "23505".equals(sqlEx.getSQLState()); // PostgreSQL unique violation
        }
        return false;
    }
}