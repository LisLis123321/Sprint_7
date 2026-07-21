package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;


class CreatingCourierTest extends BaseTest {

    private final String API = "/api/v1/courier";

    @Step("Тест создания курьера")
    @Test
    @Description("Курьера можно создать. " +
            "Успешный запрос возвращает ok: true" +
            "Запрос возвращает правильный код ответа")
    void checkCreateCourier() {
        Response response1 =
                given()
                        .header("Content-type", "application/json")
                        .body(createCourier)
                        .when()
                        .post(API);
        response1.then().assertThat()
                .body("ok", equalTo(true))
                .and()
                .statusCode(201);


        Response response2 =
                given()
                        .header("Content-type", "application/json")
                        .body(getCourier)
                        .when()
                        .post("/api/v1/courier/login");
        courierId = response2.then().statusCode(200).extract().path("id");
    }

    @Step("Тест проверки на невозможность создания 2-х одинаковых курьеров")
    @Test
    @Description("Нельзя создать двух одинаковых курьеров. " +
            "Если создать пользователя с логином, который уже есть, возвращается ошибка." +
            "Запрос возвращает правильный код ответа")
    void checkDoNotCreateDuplicateCourier() {
        given()
                .header("Content-type", "application/json")
                .body(createCourier)
                .post(API);

        given()
                .header("Content-type", "application/json")
                .body(createCourier)
                .post(API)
                .then().assertThat().body("message", equalTo("Этот логин уже используется. Попробуйте другой."))
                .statusCode(409);
    }

    static Object[][] missingFieldsData() {
        return new Object[][]{
                {"{\"password\": \"1234\", \"firstName\": \"saske\"}", "отсутствует login"},
                {"{\"login\": \"ninja_test_1\", \"firstName\": \"saske\"}", "отсутствует password"}

        };
    }

    @Step("Тест возможности создания курьера с заполненными обязательными полями")
    @ParameterizedTest
    @MethodSource("missingFieldsData")
    @Description("Чтобы создать курьера, нужно передать в ручку все обязательные поля." +
            "Если одного из полей нет, запрос возвращает ошибку." +
            "Запрос возвращает правильный код ответа.")
    void shouldReturnErrorIfFieldIsMissing(String jsonBody) {

        given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post(API)
                .then().assertThat().body("message", equalTo("Недостаточно данных для создания учетной записи"))
                .and()
                .statusCode(400);
    }
}