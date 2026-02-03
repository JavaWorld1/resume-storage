package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.CreateResumeRequest;
import dto.ResumeDto;
import exception.domain.DuplicateEmailException;
import exception.domain.ResumeNotFoundException;
import exception.domain.ValidationException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mapper.ResumeMapper;
import model.Resume;
import repository.JdbcResumeRepository;
import repository.ResumeRepository;
import service.ResumeService;
import util.DatabaseConnectionManager;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@WebServlet({"/resumes", "/resumes/*"})
public class ResumeServlet extends HttpServlet {

    private ObjectMapper objectMapper;
    private ResumeService resumeService;

    @Override
    public void init() {
        this.objectMapper = new ObjectMapper();

        DatabaseConnectionManager connectionManager =
                new DatabaseConnectionManager(
                        "jdbc:postgresql://localhost:5432/resume_storage",
                        "postgres",
                        "123"
                );

        ResumeRepository repository =
                new JdbcResumeRepository(connectionManager);

        this.resumeService = new ResumeService(repository);
    }

    // ===================== GET =====================

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {
            String path = normalizePath(req.getPathInfo());

            if (path == null) {
                List<ResumeDto> resumes = resumeService.getAll()
                        .stream()
                        .map(ResumeMapper::toDto)
                        .toList();

                writeJson(resp, resumes, HttpServletResponse.SC_OK);
                return;
            }

            UUID id = UUID.fromString(path);
            Resume resume = resumeService.getById(id);

            writeJson(resp, ResumeMapper.toDto(resume), HttpServletResponse.SC_OK);

        } catch (ResumeNotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid id format");
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    // ===================== POST =====================

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {
            if (normalizePath(req.getPathInfo()) != null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            CreateResumeRequest request =
                    objectMapper.readValue(req.getInputStream(), CreateResumeRequest.class);

            Resume resume = Resume.create(
                    request.fullName(),
                    request.email(),
                    request.experienceYears(),
                    request.status()
            );

            resumeService.create(resume);

            writeJson(
                    resp,
                    ResumeMapper.toDto(resume),
                    HttpServletResponse.SC_CREATED
            );

        } catch (DuplicateEmailException e) {
            resp.sendError(HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (ValidationException | IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }



    // ===================== PUT =====================

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {
            String path = normalizePath(req.getPathInfo());
            UUID id = UUID.fromString(path);

            CreateResumeRequest request =
                    objectMapper.readValue(req.getInputStream(), CreateResumeRequest.class);

            Resume updated = Resume.create(
                    request.fullName(),
                    request.email(),
                    request.experienceYears(),
                    request.status()
            );

            resumeService.update(id, updated);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (ResumeNotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ValidationException | IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    // ===================== DELETE =====================

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {
            String path = normalizePath(req.getPathInfo());

            if (path == null) {
                resumeService.clearAll();
                resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
                return;
            }

            UUID id = UUID.fromString(path);
            resumeService.delete(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (ResumeNotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid id format");
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    // ===================== helpers =====================

    private String normalizePath(String path) {
        if (path == null || path.isBlank() || path.equals("/")) {
            return null;
        }
        return path.startsWith("/") ? path.substring(1) : path;
    }

    private void writeJson(HttpServletResponse resp, Object body, int status)
            throws IOException {

        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
