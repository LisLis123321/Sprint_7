package org.example;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.File;

import static io.restassured.RestAssured.given;

public class BaseTest {
    protected final File createCourier = new File("src/test/resources/createCourier");
    protected final File getCourier = new File("src/test/resources/getCourier");
    protected final File userIsNotRegister = new File("src/test/resources/userIsNotRegister");
    protected Integer courierId = null;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        cleanupCourier();
    }

    @AfterEach
    void tearDown() {
        cleanupCourier();
        courierId = null;
    }

    /**
     * Удаляет курьера с фиксированными тестовыми данными (если он существует)
     */
    protected void cleanupCourier() {
        try {
            Response loginResponse = given()
                    .header("Content-Type", "application/json")
                    .body(getCourier)
                    .when()
                    .post("/api/v1/courier/login");

            if (loginResponse.getStatusCode() == 200) {
                int id = loginResponse.jsonPath().getInt("id");
                given()
                        .when()
                        .delete("/api/v1/courier/" + id)
                        .then()
                        .statusCode(200);
            }
        } catch (Exception e) {
        }
    }

}
