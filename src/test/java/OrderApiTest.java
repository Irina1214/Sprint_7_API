import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Класс тестирования API заказов сервиса Яндекс.Самокат.
 *
 * @author irina_zakirova
 */
public class OrderApiTest {
    /**
     * Базовый URL API сервиса Яндекс.Самокат.
     */
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";

    @ParameterizedTest
    @ValueSource(strings = {"BLACK", "GREY", "BOTH", "NONE"})
    @DisplayName("Создание заказа с разными вариантами цветов")
    public void testCreateOrderWithDifferentColors(String colorOption) {
        createOrderWithColor(colorOption);
    }

    @Step("Создание заказа с цветом: {colorOption}")
    private void createOrderWithColor(String colorOption) {
        List<String> colors;
        if ("BLACK".equals(colorOption)) {
            colors = List.of("BLACK");
        } else if ("GREY".equals(colorOption)) {
            colors = List.of("GREY");
        } else if ("BOTH".equals(colorOption)) {
            colors = List.of("BLACK", "GREY");
        } else {
            colors = null;
        }

        Order order = new Order(
                "Иван", "Петров", "Москва, ул. Ленина, д. 1",
                "Комсомольская", "+79991234567", 3, "2025-12-12",
                "Оставьте у двери", colors
        );

        given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("track", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа через конструктор без параметров с использованием сеттеров")
    public void testCreateOrderWithDefaultConstructor() {
        createOrderUsingSetters();
    }

    @Step("Создание заказа через конструктор без параметров с использованием сеттеров")
    private void createOrderUsingSetters() {
        Order order = new Order();

        order.setFirstName("Сеттер");
        order.setLastName("Тест");
        order.setAddress("Москва");
        order.setMetroStation("Тестовская");
        order.setPhone("+79990000000");
        order.setRentTime(2);
        order.setDeliveryDate("2025-06-15");
        order.setComment("Тестируем сеттеры");
        order.setColor(List.of("GREY"));

        given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("track", notNullValue());
    }

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Проверка, что в тело ответа возвращается список заказов")
    public void testGetOrdersList() {
        getOrdersListAndVerify();
    }

    @Step("Получение списка заказов и проверка ответа")
    private void getOrdersListAndVerify() {
        Response response = given()
                .baseUri(BASE_URL)
                .get("/api/v1/orders");

        response.then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("orders", instanceOf(List.class))
                .body("orders.size()", greaterThanOrEqualTo(0));
    }
}