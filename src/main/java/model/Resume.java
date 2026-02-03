package model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Resume {

    private final UUID id;

    private String fullName;
    private String email;
    private int experienceYears;
    private Status status;
    private LocalDateTime updatedAt;

    // ===== FACTORY: create new =====

    public static Resume create(
            String fullName,
            String email,
            int experienceYears,
            Status status
    ) {
        return new Resume(
                UUID.randomUUID(),
                fullName,
                email,
                experienceYears,
                status,
                LocalDateTime.now()
        );
    }

    // ===== FACTORY: restore =====

    public static Resume restore(
            UUID id,
            String fullName,
            String email,
            int experienceYears,
            Status status,
            LocalDateTime updatedAt
    ) {
        return new Resume(
                id,
                fullName,
                email,
                experienceYears,
                status,
                updatedAt
        );
    }

    // ===== private constructor =====

    private Resume(
            UUID id,
            String fullName,
            String email,
            int experienceYears,
            Status status,
            LocalDateTime updatedAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.fullName = requireNotBlank(fullName, "fullName");
        this.email = requireNotBlank(email, "email");
        this.experienceYears = validateExperience(experienceYears);
        this.status = Objects.requireNonNull(status);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    // ===== domain behavior =====

    public void update(
            String fullName,
            String email,
            int experienceYears,
            Status status
    ) {
        this.fullName = requireNotBlank(fullName, "fullName");
        this.email = requireNotBlank(email, "email");
        this.experienceYears = validateExperience(experienceYears);
        this.status = Objects.requireNonNull(status);
        this.updatedAt = LocalDateTime.now();
    }

    // ===== getters =====

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // ===== invariants =====

    private static int validateExperience(int experienceYears) {
        if (experienceYears < 0) {
            throw new IllegalArgumentException("Experience cannot be negative");
        }
        return experienceYears;
    }

    private static String requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
        return value;
    }

    // ===== identity =====

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Resume)) return false;
        Resume resume = (Resume) o;
        return id.equals(resume.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
