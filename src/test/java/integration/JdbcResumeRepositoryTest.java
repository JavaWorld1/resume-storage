package integration;

import model.Resume;
import model.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.JdbcResumeRepository;
import repository.ResumeRepository;
import util.DatabaseConnectionManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcResumeRepositoryTest {

    private ResumeRepository repository;

    @BeforeEach
    void setUp() {
        DatabaseConnectionManager connectionManager =
                new DatabaseConnectionManager(
                        "jdbc:postgresql://localhost:5432/resume_storage",
                        "postgres",
                        "123"
                );

        repository = new JdbcResumeRepository(connectionManager);

        // очищаем таблицу перед каждым тестом
        repository.clear();
    }

    // ===================== SAVE =====================

    @Test
    void save_and_find_by_id() {
        Resume resume = Resume.create(
                "Ivan Ivanov",
                "ivan@test.com",
                5,
                Status.ACTIVE
        );

        repository.save(resume);

        Optional<Resume> found = repository.findById(resume.getId());

        assertTrue(found.isPresent());
        assertEquals("Ivan Ivanov", found.get().getFullName());
        assertEquals("ivan@test.com", found.get().getEmail());
    }

    // ===================== FIND =====================

    @Test
    void find_by_id_returns_empty_if_not_found() {
        Optional<Resume> result =
                repository.findById(UUID.randomUUID());

        assertTrue(result.isEmpty());
    }

    @Test
    void find_all_returns_all_saved_resumes() {
        Resume r1 = Resume.create(
                "A",
                "a@test.com",
                1,
                Status.ACTIVE
        );
        Resume r2 = Resume.create(
                "B",
                "b@test.com",
                2,
                Status.INACTIVE
        );

        repository.save(r1);
        repository.save(r2);

        List<Resume> all = repository.findAll();

        assertEquals(2, all.size());
    }

    // ===================== UPDATE =====================

    @Test
    void update_existing_resume() {
        Resume resume = Resume.create(
                "Old Name",
                "update@test.com",
                2,
                Status.ACTIVE
        );
        repository.save(resume);

        resume.update(
                "New Name",
                "update@test.com",
                5,
                Status.INACTIVE
        );

        repository.update(resume);

        Resume updated =
                repository.findById(resume.getId()).orElseThrow();

        assertEquals("New Name", updated.getFullName());
        assertEquals(5, updated.getExperienceYears());
        assertEquals(Status.INACTIVE, updated.getStatus());
    }

    // ===================== DELETE =====================

    @Test
    void delete_by_id_removes_resume() {
        Resume resume = Resume.create(
                "Delete Me",
                "delete@test.com",
                1,
                Status.ACTIVE
        );
        repository.save(resume);

        repository.deleteById(resume.getId());

        assertTrue(
                repository.findById(resume.getId()).isEmpty()
        );
    }

    // ===================== CLEAR =====================

    @Test
    void clear_removes_all_resumes() {
        repository.save(
                Resume.create("A", "a@test.com", 1, Status.ACTIVE)
        );
        repository.save(
                Resume.create("B", "b@test.com", 2, Status.ACTIVE)
        );

        repository.clear();

        assertTrue(repository.findAll().isEmpty());
    }
}
