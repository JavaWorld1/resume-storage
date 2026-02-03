package api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

class ResumeApiTest extends BaseApiTest {

    // ===================== CREATE + GET =====================

    @Test
    void create_and_get_resume_by_id() {

        given()
                .contentType("application/json")
                .body(validResumeJson(
                        "Ivan Ivanov",
                        "ivan@test.com",
                        5
                ))
                .when()
                .post("/resumes")
                .then()
                .statusCode(201);

        String id =
                get("/resumes")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("[0].id");

        get("/resumes/{id}", id)
                .then()
                .statusCode(200)
                .body("fullName", equalTo("Ivan Ivanov"))
                .body("email", equalTo("ivan@test.com"))
                .body("experienceYears", equalTo(5));
    }

    // ===================== VALIDATION (POST) =====================

    @ParameterizedTest(name = "[{index}] invalid body → {1}")
    @MethodSource("invalidResumeBodies")
    void return_400_on_invalid_create(String body, String description) {

        given()
                .contentType("application/json")
                .body(body)
                .when()
                .post("/resumes")
                .then()
                .statusCode(400);
    }

    static Stream<Arguments> invalidResumeBodies() {
        return Stream.of(
                Arguments.arguments(
                        validResumeJson("", "a@mail.com", 3),
                        "empty fullName"
                ),
                Arguments.arguments(
                        validResumeJson("Ivan", "bad-email", 3),
                        "invalid email"
                ),
                Arguments.arguments(
                        validResumeJson("Ivan", "a@mail.com", -1),
                        "negative experience"
                ),
                Arguments.arguments(
                        """
                        {
                          "email": "a@mail.com",
                          "experienceYears": 3,
                          "status": "ACTIVE"
                        }
                        """,
                        "missing fullName"
                )
        );
    }

    // ===================== UPDATE (PUT) =====================

    @Test
    void update_existing_resume() {

        given()
                .contentType("application/json")
                .body(validResumeJson("Old Name", "upd@test.com", 1))
                .when()
                .post("/resumes")
                .then()
                .statusCode(201);

        String id =
                get("/resumes")
                        .then()
                        .extract()
                        .path("[0].id");

        given()
                .contentType("application/json")
                .body(validResumeJson("New Name", "upd@test.com", 10))
                .when()
                .put("/resumes/{id}", id)
                .then()
                .statusCode(204);

        get("/resumes/{id}", id)
                .then()
                .statusCode(200)
                .body("fullName", equalTo("New Name"))
                .body("experienceYears", equalTo(10));
    }

    // ===================== DELETE ONE =====================

    @Test
    void delete_resume_by_id() {

        given()
                .contentType("application/json")
                .body(validResumeJson("Delete Me", "del@test.com", 2))
                .when()
                .post("/resumes")
                .then()
                .statusCode(201);

        String id =
                get("/resumes")
                        .then()
                        .extract()
                        .path("[0].id");

        delete("/resumes/{id}", id)
                .then()
                .statusCode(204);

        get("/resumes/{id}", id)
                .then()
                .statusCode(404);
    }

    // ===================== DELETE ALL =====================

    @Test
    void delete_all_resumes() {

        given()
                .contentType("application/json")
                .body(validResumeJson("A", "a@test.com", 1))
                .when()
                .post("/resumes");

        given()
                .contentType("application/json")
                .body(validResumeJson("B", "b@test.com", 2))
                .when()
                .post("/resumes");

        delete("/resumes")
                .then()
                .statusCode(204);

        get("/resumes")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }

    // ===================== CONFLICT =====================

    @Test
    void return_409_on_duplicate_email() {

        String body = validResumeJson(
                "Ivan",
                "duplicate@test.com",
                3
        );

        given()
                .contentType("application/json")
                .body(body)
                .when()
                .post("/resumes")
                .then()
                .statusCode(201);

        given()
                .contentType("application/json")
                .body(body)
                .when()
                .post("/resumes")
                .then()
                .statusCode(409);
    }
}
