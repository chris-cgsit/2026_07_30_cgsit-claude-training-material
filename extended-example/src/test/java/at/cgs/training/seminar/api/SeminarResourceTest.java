package at.cgs.training.seminar.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class SeminarResourceTest {

    @Test
    void listsSeededSeminars() {
        given()
                .when().get("/api/seminare")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(4))
                .body("title", hasItem("Clean Architecture kompakt"));
    }

    @Test
    void returnsSingleSeminarWithSeatInformation() {
        Integer id = given()
                .when().get("/api/seminare")
                .then().statusCode(200)
                .extract().path("find { it.title == 'Clean Architecture kompakt' }.id");

        given()
                .when().get("/api/seminare/{id}", id)
                .then()
                .statusCode(200)
                .body("title", equalTo("Clean Architecture kompakt"))
                .body("maxParticipants", equalTo(6))
                .body("durationInDays", equalTo(2))
                .body("bookedSeats", notNullValue())
                .body("freeSeats", notNullValue());
    }

    @Test
    void returns404ForUnknownSeminar() {
        given()
                .when().get("/api/seminare/{id}", 999_999)
                .then()
                .statusCode(404)
                .body("error", equalTo("seminar_not_found"));
    }

    @Test
    void createsSeminar() {
        String body = """
                {
                  "title": "Domain-Driven Design Intensiv",
                  "description": "Aggregates, bounded contexts and the ubiquitous language.",
                  "startDate": "2030-04-08",
                  "endDate": "2030-04-10",
                  "maxParticipants": 14,
                  "priceEuro": 1990.00
                }
                """;

        given()
                .contentType("application/json")
                .body(body)
                .when().post("/api/seminare")
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("id", notNullValue())
                .body("title", equalTo("Domain-Driven Design Intensiv"))
                .body("bookedSeats", equalTo(0))
                .body("freeSeats", equalTo(14))
                .body("durationInDays", equalTo(3));
    }

    @Test
    void rejectsSeminarWithoutTitle() {
        String body = """
                {
                  "title": "",
                  "startDate": "2030-04-08",
                  "endDate": "2030-04-10",
                  "maxParticipants": 5,
                  "priceEuro": 100.00
                }
                """;

        given()
                .contentType("application/json")
                .body(body)
                .when().post("/api/seminare")
                .then()
                .statusCode(400);
    }
}
