package repository;

import exception.infrastructure.RepositoryException;
import model.Resume;
import model.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.DatabaseConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcResumeRepository implements ResumeRepository {

    private static final Logger log =
            LoggerFactory.getLogger(JdbcResumeRepository.class);

    private final DatabaseConnectionManager connectionManager;

    public JdbcResumeRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(Resume resume) {
        String sql = """
                    INSERT INTO resume (
                        id, full_name, email, experience_years, status, updated_at
                    )
                    VALUES (?, ?, ?, ?, ?::resume_status, ?)
                """;

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            fillStatement(ps, resume);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryException("Error saving resume", e);
        }
    }

    @Override
    public Optional<Resume> findById(UUID id) {
        String sql = "SELECT * FROM resume WHERE id = ?";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setObject(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RepositoryException("Error finding resume by id", e);
        }
    }

    @Override
    public List<Resume> findAll() {
        String sql = "SELECT * FROM resume";

        List<Resume> result = new ArrayList<>();

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;

        } catch (SQLException e) {
            throw new RepositoryException("Error finding all resumes", e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        // База данных просто посчитает количество строк с таким email
        String sql = "SELECT count(*) FROM resume WHERE LOWER(email) = LOWER(?)";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1); // Достаем результат подсчета
                    return count > 0;         // Если больше 0, значит такой email уже есть
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error checking email existence", e);
        }

        return false;
    }

    @Override
    public void update(Resume resume) {
        String sql = """
                    UPDATE resume
                    SET full_name = ?,
                        email = ?,
                        experience_years = ?,
                        status = ?::resume_status,
                        updated_at = ?
                    WHERE id = ?
                """;

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, resume.getFullName());
            ps.setString(2, resume.getEmail());
            ps.setInt(3, resume.getExperienceYears());
            ps.setString(4, resume.getStatus().name());
            ps.setTimestamp(5, Timestamp.valueOf(resume.getUpdatedAt()));
            ps.setObject(6, resume.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryException("Error updating resume", e);
        }
    }

    @Override
    public void deleteById(UUID id) {
        String sql = "DELETE FROM resume WHERE id = ?";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setObject(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryException("Error deleting resume", e);
        }
    }

    public void clear() {
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement("DELETE FROM resume")) {

            log.debug("Executing SQL: DELETE FROM resume");
            ps.executeUpdate();

        } catch (SQLException e) {
            log.error("SQL error during clear()", e);
            throw new RepositoryException("Failed to clear resume table", e);
        }
    }

    // ---------- helpers ----------

    private void fillStatement(PreparedStatement ps, Resume resume) throws SQLException {
        ps.setObject(1, resume.getId());
        ps.setString(2, resume.getFullName());
        ps.setString(3, resume.getEmail());
        ps.setInt(4, resume.getExperienceYears());
        ps.setString(5, resume.getStatus().name());
        ps.setTimestamp(6, Timestamp.valueOf(resume.getUpdatedAt()));
    }

    private Resume mapRow(ResultSet rs) throws SQLException {
        return Resume.restore(
                UUID.fromString(rs.getString("id")),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getInt("experience_years"),
                Status.valueOf(rs.getString("status")),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}
