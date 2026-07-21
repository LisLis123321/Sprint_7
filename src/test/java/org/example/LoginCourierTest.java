package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class LoginCourierTest extends BaseTest {
    private final String API = "/api/v1/courier";

    @Step("Создание курьера перед тестами")
    @BeforeEach
    void createCourierBeforeLoginTest() {
        given()
                .header("Content-type", "application/json")
                .body(createCourier)
                .when()
                .post(API)
                .then().assertThat()
                .body("ok", equalTo(true))
                .and()
                .statusCode(201);
    }

    @Step("Тест авторизации курьера")
    @Test
    @Description("Курьер может авторизоваться. Успешный запрос возвращает id.")
    void checkLoginCourier() {
        Response response = given()
                .header("Content-type", "application/json")
                .body(getCourier)
                .when()
                .post("/api/v1/courier/login");
        response.then().assertThat().body("id", notNullValue())
                .and()
                .statusCode(200);
        courierId = response.jsonPath().getInt("id");
    }

    static Object[][] requiredFieldsDataMissing() {
        return new Object[][]{
                {"{\"password\": \"1234\"}", "отсутствует login"},
                {"{\"login\": \"ninja202567845\"}", "отсутствует password"}
        };
    }

    @Step("Тест отображения ошибки при неверных логине или пароле")
    @ParameterizedTest
    @MethodSource("requiredFieldsDataMissing")
    @Description("Cистема вернёт ошибку, если неправильно указать логин или пароль." +
            "Если какого-то поля нет, запрос возвращает ошибку." +
            "BUG: API зависает при отсутствии пароля. Возвращает 504 Gateway Timeout вместо 400")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldReturnErrorIfRequiredFieldsAreMissing(String jsonBody) {
        Response response = given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post("/api/v1/courier/login");
        response.then().assertThat().body("message", equalTo("Недостаточно данных для входа"))
                .and()
                .statusCode(400);
    }

    @Step("Тест отображения ошибки при авторизации под несуществующим пользователем")
    @Test
    @Description("Если авторизоваться под несуществующим пользователем, запрос возвращает ошибку")
    void shouldReturnErrorIfUserIsNotRegistered() {
        Response response = given()
                .header("Content-type", "application/json")
                .body(userIsNotRegister)
                .when()
                .post("/api/v1/courier/login");
        response.then().assertThat().body("message", equalTo("Учетная запись не найдена"))
                .statusCode(404);
    }


    /**
     * Тесты на проверку авторизации с неверным логином или паролем разделил, так как при использовании их в
     * параметризованных тестах падаем по таймауту как и в shouldReturnErrorIfRequiredFieldsAreMissing
     */

    @Step("Тест отображения ошибки если указать правильный пароль , но неправильный логин")
    @Test
    @Description("Система вернёт ошибку, если указать правильный пароль , но неправильный логин")
    void shouldReturnErrorIfLoginIsWrong() {

        String fakeUser = "{\"login\": \"fake_user_99999\", \"password\": \"1234\"}";

        given()
                .header("Content-type", "application/json")
                .body(fakeUser)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .body("message", equalTo("Учетная запись не найдена"))
                .statusCode(404);
    }

    @Step("Тест отображения ошибки если указать правильный логин, но неправильный пароль")
    @Test
    @Description("Система вернёт ошибку, если указать правильный логин, но неправильный пароль")
    void shouldReturnErrorIfPasswordIsWrong() {

        String wrongPassword = "{\"login\": \"ninja\", \"password\": \"wrong_password_123\"}";

        given()
                .header("Content-type", "application/json")
                .body(wrongPassword)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .body("message", equalTo("Учетная запись не найдена"))
                .statusCode(equalTo(404));
    }
}
