package dto;

import model.Status;
import java.util.ArrayList;
import java.util.List;

// Проверяет: пустые поля, формат email, диапазон опыта
public record CreateResumeRequest(
        String fullName,
        String email,
        int experienceYears,
        Status status
) {
    // метод валидации
    public List<String> validate() {
        List<String> errors = new ArrayList<>();

        // Проверка имени
        if (fullName == null || fullName.trim().isEmpty()) {
            errors.add("Full name is required");
        } else if (fullName.trim().length() < 2) {
            errors.add("Name must be at least 2 characters");
        } else if (fullName.length() > 100) {
            errors.add("Name cannot exceed 100 characters");
        }

        // Проверка email
        if (email == null || email.trim().isEmpty()) {
            errors.add("Email is required");
        } else if (!isValidEmail(email)) {
            errors.add("Invalid email format");
        }

        // Проверка опыта
        if (experienceYears < 0) {
            errors.add("Experience cannot be negative");
        } else if (experienceYears > 50) {
            errors.add("Experience seems unrealistic (max 50 years)");
        }

        // Проверка статуса
        if (status == null) {
            errors.add("Status is required. Use ACTIVE or INACTIVE");
        }

        return errors;
    }

    // Простая проверка email
    private boolean isValidEmail(String email) {
        return email != null &&
                email.contains("@") &&
                email.contains(".") &&
                email.indexOf("@") < email.lastIndexOf(".");
    }

    // метод для быстрой проверки
    public boolean isValid() {
        return validate().isEmpty();
    }
}