package at.cgsit.ctrain.seminarapp.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class SeminarResourceTest {

    @Test
    void liefertFreiePlaetze() {
        given()
                .queryParam("kapazitaet", 10)
                .queryParam("gebucht", 3)
                .when().get("/seminare/freie-plaetze")
                .then()
                .statusCode(200)
                .body("freiePlaetze", is(7))
                .body("ausgebucht", is(false));
    }

    @Test
    void freiePlaetzeSindNieNegativ() {
        given()
                .queryParam("kapazitaet", 10)
                .queryParam("gebucht", 12)
                .when().get("/seminare/freie-plaetze")
                .then()
                .statusCode(200)
                .body("freiePlaetze", is(0))
                .body("ausgebucht", is(true));
    }
}
