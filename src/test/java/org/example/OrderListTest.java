package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class OrderListTest extends BaseTest {

    private Integer courierId;

    private final String API = "/api/v1/orders";


    @Step("1. Подготовка: создание курьера, авторизация и создание 3-х тестовых заказов")
    @BeforeEach
    public void setUp() {
        super.setUp();
        Response CreateCourierResponse =
                given()
                        .header("Content-type", "application/json")
                        .body(createCourier)
                        .when()
                        .post("/api/v1/courier");
        CreateCourierResponse.then().assertThat()
                .body("ok", equalTo(true))
                .and()
                .statusCode(201);

        Response loginResponse = given()
                .header("Content-type", "application/json")
                .body(getCourier)
                .when()
                .post("/api/v1/courier/login");

        courierId = loginResponse.jsonPath().getInt("id");

        createOrderForCourier();
        createOrderForCourier();
        createOrderForCourier();
    }

    @Step("2. Отправка POST-запроса на создание одного заказа")
    private void createOrderForCourier() {
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("firstName", "Test");
        orderData.put("lastName", "User");
        orderData.put("address", "Test address");
        orderData.put("metroStation", "1");
        orderData.put("phone", "+79991234567");
        orderData.put("rentTime", 1);
        orderData.put("deliveryDate", "2023-01-01");
        orderData.put("comment", "Test comment");
        orderData.put("color", new String[]{"black"});

        given()
                .contentType("application/json")
                .body(orderData)
                .when()
                .post(API)
                .then()
                .statusCode(201);
    }

    @Step("Тест 1: Получение и проверка списка всех заказов конкретного курьера")
    @Test
    @Description("Все активные/завершенные заказы курьера")
    public void checkGetAllOrders() {
        Response response = given()
                .queryParam("courierId", courierId)
                .when()
                .get(API);

        response.then().assertThat()
                .statusCode(200)
                .body("orders", notNullValue());

    }

    @Step("Тест 2: Получение 10 заказов с пагинацией возле метро 'Калужская'")
    @Test
    @Description("10 заказов, доступных для взятия курьером возле метро 'Калужская'")
    public void checkGetOrdersWithPagination() {
        Response response = given()
                .queryParam("limit", 10)
                .queryParam("page", 0)
                .when()
                .get(API);

        response.then().assertThat()
                .statusCode(200)
                .body("orders", isA(java.util.List.class))
                .body("pageInfo.page", equalTo(0))
                .body("pageInfo.limit", equalTo(10));
    }

    @Step("Тест 3: Получение заказов курьера с фильтрацией по станциям метро")
    @Test
    @Description("Заказы курьера на станциях Бульвар Рокоссовского(1) или Черкизовская(2)")
    public void checkGetOrdersByStations() {
        given()
                .queryParam("courierId", courierId)
                .queryParam("nearestStation", "[\"1\", \"2\"]")
                .when()
                .get(API)
                .then()
                .statusCode(200)
                .body("orders", notNullValue());
    }

    @Step("Тест 4: Получение 10 заказов с пагинацией (без привязки к станции)")
    @Test
    @Description("10 заказов, доступных для взятия курьером")
    public void checkGetTenOrders() {
        given()
                .queryParam("limit", 10)
                .queryParam("page", 0)
                .when()
                .get(API)
                .then()
                .statusCode(200)
                .body("orders", isA(java.util.List.class))
                .body("pageInfo.page", equalTo(0))
                .body("pageInfo.limit", equalTo(10));
    }

    @Step("Тест 5: Проверка обработки запроса с несуществующим ID курьера")
    @Test
    @Description("Запрос с несуществующим ID")
    public void checkGetOrdersWithNonExistentCourierId() {
        Response response = given()
                .queryParam("courierId", 99999)
                .when()
                .get(API);

        response.then().assertThat()
                .statusCode(404)
                .body("message", containsString("не найден"));
    }

}
