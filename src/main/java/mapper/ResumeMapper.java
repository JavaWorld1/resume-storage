package mapper;

import dto.ResumeDto;
import model.Resume;

/**
 * Mapper переводит Domain → DTO
 */
public class ResumeMapper {

    /**
     * Domain → DTO
     */
    public static ResumeDto toDto(Resume resume) {

        return new ResumeDto(
                resume.getId().toString(),              // ← ВАЖНО
                resume.getFullName(),
                resume.getEmail(),
                resume.getExperienceYears(),
                resume.getStatus().name(),               // enum → String
                resume.getUpdatedAt().toString()         // LocalDateTime → String
        );
    }
}
