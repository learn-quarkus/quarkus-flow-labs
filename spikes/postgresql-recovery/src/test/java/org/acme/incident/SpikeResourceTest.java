package org.acme.incident;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class SpikeResourceTest {

    @Test
    void startsAWorkflowThatWaitsForApproval() {
        given()
                .contentType("application/json")
                .body(new IncidentRequest("INC-TEST", "Test incident"))
                .when().post("/spike/incidents")
                .then()
                .statusCode(202)
                .body("instanceId", notNullValue());

        given()
                .when().get("/spike/decisions/INC-TEST")
                .then()
                .statusCode(404);
    }
}
