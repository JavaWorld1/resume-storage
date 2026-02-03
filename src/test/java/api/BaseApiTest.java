package api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static io.restassured.RestAssured.given;

public abstract class BaseApiTest {

    @BeforeAll
    static void setupRestAssured() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 8080;
        RestAssured.basePath = "/resume-storage";
    }

    @BeforeEach
    void clearDatabase() {
        // DELETE /resumes — очистка всей БД перед каждым тестом
        given()
                .when()
                .delete("/resumes")
                .then()
                .statusCode(204);
    }

    protected static String validResumeJson(
            String fullName,
            String email,
            int experienceYears
    ) {
        return """
            {
              "fullName": "%s",
              "email": "%s",
              "experienceYears": %d,
              "status": "ACTIVE"
            }
        """.formatted(fullName, email, experienceYears);
    }
}
