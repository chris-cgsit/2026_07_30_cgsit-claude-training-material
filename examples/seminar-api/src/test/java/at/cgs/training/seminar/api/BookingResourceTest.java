package at.cgs.training.seminar.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class BookingResourceTest {

    private Integer seminarId(String title) {
        return given()
                .when().get("/api/seminare")
                .then().statusCode(200)
                .extract().path("find { it.title == '" + title + "' }.id");
    }

    @Test
    void listsSeededBookings() {
        given()
                .when().get("/api/buchungen")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(8))
                .body("[0].seminarTitle", notNullValue());
    }

    @Test
    void booksASeat() {
        Integer id = seminarId("Container und Cloud Basics");

        String body = """
                {
                  "seminarId": %d,
                  "participantName": "Iris Wagner",
                  "participantEmail": "iris.wagner@example.com"
                }
                """.formatted(id);

        given()
                .contentType("application/json")
                .body(body)
                .when().post("/api/buchungen")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("seminarId", equalTo(id))
                .body("seminarTitle", equalTo("Container und Cloud Basics"))
                .body("status", equalTo("RESERVED"))
                .body("bookedAt", notNullValue());
    }

    @Test
    void listsBookingsOfOneSeminar() {
        Integer id = seminarId("Modern Java in Practice");

        given()
                .when().get("/api/seminare/{id}/buchungen", id)
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(2))
                .body("seminarId", org.hamcrest.Matchers.everyItem(equalTo(id)));
    }

    @Test
    void rejectsBookingWithoutParticipantName() {
        Integer id = seminarId("Testing Legacy Systems");

        String body = """
                {
                  "seminarId": %d,
                  "participantName": "",
                  "participantEmail": "someone@example.com"
                }
                """.formatted(id);

        given()
                .contentType("application/json")
                .body(body)
                .when().post("/api/buchungen")
                .then()
                .statusCode(400);
    }

    @Test
    void returns404WhenSeminarDoesNotExist() {
        String body = """
                {
                  "seminarId": 999999,
                  "participantName": "Ghost Booker",
                  "participantEmail": "ghost@example.com"
                }
                """;

        given()
                .contentType("application/json")
                .body(body)
                .when().post("/api/buchungen")
                .then()
                .statusCode(404)
                .body("error", equalTo("seminar_not_found"));
    }

    @Test
    @DisplayName("An invalid e-mail address is rejected at the boundary, not at persist time")
    void invalidEmailIsRejectedWith400() {
        // Regression: Kunde.email carries @Email. Without the same constraint on the request,
        // the violation only surfaced when Hibernate flushed — as a 500 with a stack trace.
        // Found on 2026-07-26 by the seminar-mcp audit tool, not by these tests.
        given().contentType("application/json")
                .body("""
                      {"seminarId": 1,
                       "participantName": "Probe",
                       "participantEmail": "keine-mail"}
                      """)
                .when().post("/api/buchungen")
                .then().statusCode(400);
    }
}
