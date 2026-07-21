package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class CreateOrderTest extends BaseTest {

    private final String API = "/api/v1/orders";

    @Step("Тест создания заказа с разными комбинациями цветов")
    @ParameterizedTest
    @CsvFileSource(resources = "/createOrder.csv")
    @Description("Можно создать заказ с разными комбинациями цветов")
    void createOrderWithDifferentCombinationOfColors(String firstName,
                                                     String lastName,
                                                     String address,
                                                     String metroStation,
                                                     String phone,
                                                     int rentTime,
                                                     String deliveryDate,
                                                     String comment,
                                                     String color) {

        Map<String, Object> orderData = new HashMap<>();
        orderData.put("firstName", firstName);
        orderData.put("lastName", lastName);
        orderData.put("address", address);
        orderData.put("metroStation", metroStation);
        orderData.put("phone", phone);
        orderData.put("rentTime", rentTime);
        orderData.put("deliveryDate", deliveryDate);
        orderData.put("comment", comment);

        if (color != null && !color.trim().isEmpty()) {
            orderData.put("color", color.split(","));
        }
        Response response = given()
                .contentType(ContentType.JSON)
                .body(orderData)
                .when()
                .post(API);


        response.then().assertThat().body("track", notNullValue())
                .and()
                .statusCode(201);
    }


}
