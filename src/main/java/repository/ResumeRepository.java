package repository;

import model.Resume;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResumeRepository {

    // CREATE
    void save(Resume resume);

    // READ
    Optional<Resume> findById(UUID id);
    List<Resume> findAll();

    // ДОБАВЛЯЕМ НОВЫЙ МЕТОД:
    boolean existsByEmail(String email);

    // UPDATE
    void update(Resume resume);

    // DELETE
    void deleteById(UUID id);
    void clear();
}
