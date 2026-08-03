package at.cgs.training.seminar.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

/**
 * Abuse cases for tenant isolation.
 *
 * <p>These are ordinary tests with an inverted expectation: not "does it work",
 * but "does it stay unreachable". Every one of them describes a request a
 * curious or malicious client would actually send.</p>
 */
@QuarkusTest
class MandantIsolationTest {

    private static final String CGS = "cgs";
    private static final String AKADEMIE = "akademie";

    @Test
    @DisplayName("A tenant sees only its own seminars")
    void seminareAreScopedToTenant() {
        given().header("X-Mandant", CGS)
                .when().get("/api/seminare")
                .then().statusCode(200)
                .body("title", not(hasItem("Grundlagen Projektmanagement")));

        given().header("X-Mandant", AKADEMIE)
                .when().get("/api/seminare")
                .then().statusCode(200)
                .body("title", hasItem("Grundlagen Projektmanagement"))
                .body("title", not(hasItem("Clean Architecture kompakt")));
    }

    @Test
    @DisplayName("A foreign seminar id answers 404, not 403 — the record must not be revealed")
    void foreignSeminarIdIsNotFound() {
        Integer foreignId = given().header("X-Mandant", AKADEMIE)
                .when().get("/api/seminare")
                .then().statusCode(200)
                .extract().path("[0].id");

        given().header("X-Mandant", CGS)
                .when().get("/api/seminare/" + foreignId)
                .then().statusCode(404);
    }

    @Test
    @DisplayName("Booking into a foreign seminar is rejected")
    void bookingIntoForeignSeminarIsRejected() {
        Integer foreignId = given().header("X-Mandant", AKADEMIE)
                .when().get("/api/seminare")
                .then().statusCode(200)
                .extract().path("[0].id");

        given().header("X-Mandant", CGS)
                .contentType("application/json")
                .body("""
                      {"seminarId": %d,
                       "participantName": "Fremde Person",
                       "participantEmail": "fremd@example.com"}
                      """.formatted(foreignId))
                .when().post("/api/buchungen")
                .then().statusCode(404);
    }

    @Test
    @DisplayName("The same e-mail address may exist in two tenants without them seeing each other")
    void sameEmailInTwoTenantsStaysSeparate() {
        Integer akademieKundeId = given().header("X-Mandant", AKADEMIE)
                .when().get("/api/kunden")
                .then().statusCode(200)
                .extract().path("find { it.email == 'anna.berger@example.com' }.id");

        given().header("X-Mandant", CGS)
                .when().get("/api/kunden/" + akademieKundeId)
                .then().statusCode(404);
    }

    @Test
    @DisplayName("Without the header the request falls back to the default tenant, never to everything")
    void missingHeaderFallsBackToDefaultTenant() {
        given().when().get("/api/seminare")
                .then().statusCode(200)
                .body("title", not(hasItem("Grundlagen Projektmanagement")));

        given().when().get("/api/kunden")
                .then().statusCode(200)
                .body("email", everyItem(not(emptyString())));
    }
}
