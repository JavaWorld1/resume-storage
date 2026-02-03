package dto;

/**
 * DTO для передачи данных резюме наружу (API / UI).
 * Без логики
 */
public class ResumeDto {

    private String id;              // ← ВАЖНО
    private String fullName;
    private String email;
    private int experienceYears;
    private String status;
    private String updatedAt;

    public ResumeDto(
            String id,
            String fullName,
            String email,
            int experienceYears,
            String status,
            String updatedAt
    ) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.experienceYears = experienceYears;
        this.status = status;
        this.updatedAt = updatedAt;
    }

    // ===== getters =====

    public String getId() {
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

    public String getStatus() {
        return status;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
