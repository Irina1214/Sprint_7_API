package org.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Класс тестирования API сервиса Яндекс.Самокат.
 *
 * @author irina_zakirova
 */
public class ScooterApiTest {
    /**
     * Базовый URL API сервиса Яндекс.Самокат.
     */
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    /**
     * Идентификатор курьера для очистки тестовых данных после выполнения теста.
     */
    private int courierId;

    /**
     * Метод очистки тестовых данных после выполнения каждого теста.
     * Удаляет созданного в тесте курьера через API, если courierId не равен 0.
     */
    @AfterEach
    public void tearDown() {
        if (courierId != 0) {
            deleteCourier(courierId);
        }
    }

    @Step("Удаление курьера с ID: {courierId}")
    private void deleteCourier(int courierId) {
        given()
                .baseUri(BASE_URL)
                .delete("/api/v1/courier/" + courierId)
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Создание курьера с валидными данными и обязательными полями")
    @Description("Проверка, что курьера можно создать и возвращается ok: true")
    public void testCreateCourierSuccess() {
        String login = "courier_" + System.currentTimeMillis();
        String password = "Frflf85";
        String firstName = "Игорь";

        createCourierWithValidData(login, password, firstName);
        this.courierId = loginAndGetId(login, password);
    }

    @Step("Создание курьера с валидными данными: логин {login}, имя {firstName}")
    private void createCourierWithValidData(String login, String password, String firstName) {
        Courier courier = new Courier(login, password, firstName);

        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier");

        response.then()
                .statusCode(201)
                .body("ok", is(true));
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Проверка, что при создании курьера с существующим логином возвращается ошибка")
    public void testCreateDuplicateCourier() {
        String login = "duplicate_" + System.currentTimeMillis();
        String password = "password123";
        String firstName = "Duplicate Courier";

        createFirstCourier(login, password, firstName);
        createDuplicateCourierAndVerifyError(login, password, firstName);
        this.courierId = loginAndGetId(login, password);
    }

    @Step("Создание первого курьера: {login}")
    private void createFirstCourier(String login, String password, String firstName) {
        Courier courier = new Courier(login, password, firstName);

        given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier")
                .then()
                .statusCode(201);
    }

    @Step("Попытка создания дубликата курьера и проверка ошибки: {login}")
    private void createDuplicateCourierAndVerifyError(String login, String password, String firstName) {
        Courier courier = new Courier(login, password, firstName);

        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier");

        response.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
    }

    @Test
    @DisplayName("Создание курьера без логина")
    @Description("Проверка ошибки при создании курьера без логина (обязательное поле)")
    public void testCreateCourierWithoutLogin() {
        createCourierWithoutLoginAndVerifyError();
    }

    @Step("Создание курьера без логина и проверка ошибки")
    private void createCourierWithoutLoginAndVerifyError() {
        Courier courier = new Courier(null, "password123", "No Login Courier");

        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier");

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без пароля")
    @Description("Проверка ошибки при создании курьера без пароля (обязательное поле)")
    public void testCreateCourierWithoutPassword() {
        createCourierWithoutPasswordAndVerifyError();
    }

    @Step("Создание курьера без пароля и проверка ошибки")
    private void createCourierWithoutPasswordAndVerifyError() {
        String login = "nopassword_" + System.currentTimeMillis();
        Courier courier = new Courier(login, null, "No Password Courier");

        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier");

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без имени")
    @Description("Проверка ошибки при создании курьера без имени (обязательное поле)")
    public void testCreateCourierWithoutFirstName() {
        createCourierWithoutFirstNameAndVerifyError();
    }

    @Step("Создание курьера без имени и проверка ошибки")
    private void createCourierWithoutFirstNameAndVerifyError() {
        String login = "noname_" + System.currentTimeMillis();
        Courier courier = new Courier(login, "password123", null);

        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier");

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    @Description("Проверка, что курьер может авторизоваться и возвращается id")
    public void testLoginCourierSuccess() {
        String login = "login_" + System.currentTimeMillis();
        String password = "vfs755";

        this.courierId = createAndLoginCourier(login, password, "Login Courier");
        loginCourierAndVerifySuccess(login, password);
    }

    @Step("Авторизация курьера и проверка успешного входа: {login}")
    private void loginCourierAndVerifySuccess(String login, String password) {
        given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(new Courier(login, password, null))
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    @Description("Проверка ошибки при авторизации с неверным паролем")
    public void testLoginWithWrongPassword() {
        String login = "wrongpass_" + System.currentTimeMillis();
        String password = "password123";

        this.courierId = createAndLoginCourier(login, password, "Wrong Password Courier");
        loginWithWrongPasswordAndVerifyError(login);
    }

    @Step("Авторизация с неверным паролем и проверка ошибки: {login}")
    private void loginWithWrongPasswordAndVerifyError(String login) {
        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(new Courier(login, "wrongpassword", null))
                .post("/api/v1/courier/login");

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация без пароля")
    @Description("Проверка ошибки при авторизации без пароля")
    public void testLoginWithoutPassword() {
        loginWithoutPasswordAndVerifyError();
    }

    @Step("Авторизация без пароля и проверка ошибки")
    private void loginWithoutPasswordAndVerifyError() {
        String login = "nopasslogin_" + System.currentTimeMillis();

        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(new Courier(login, null, null))
                .post("/api/v1/courier/login");

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация без логина")
    @Description("Проверка ошибки при авторизации без логина")
    public void testLoginWithoutLogin() {
        loginWithoutLoginAndVerifyError();
    }

    @Step("Авторизация без логина и проверка ошибки")
    private void loginWithoutLoginAndVerifyError() {
        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(new Courier(null, "password123", null))
                .post("/api/v1/courier/login");

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация под несуществующим пользователем")
    @Description("Проверка ошибки при авторизации под несуществующим пользователем")
    public void testLoginWithNonExistentUser() {
        loginWithNonExistentUserAndVerifyError();
    }

    @Step("Авторизация под несуществующим пользователем и проверка ошибки")
    private void loginWithNonExistentUserAndVerifyError() {
        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(new Courier("nonexistent_user", "password123", null))
                .post("/api/v1/courier/login");

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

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

    /**
     * Метод создания и авторизации курьера для получения ID.
     *
     * @param login     логин курьера.
     * @param password  пароль курьера.
     * @param firstName имя курьера.
     * @return ID созданного курьера.
     */
    @Step("Создание и авторизация курьера: {login}")
    private int createAndLoginCourier(String login, String password, String firstName) {
        given().baseUri(BASE_URL).header("Content-type", "application/json")
                .body(new Courier(login, password, firstName))
                .post("/api/v1/courier").then().statusCode(201);

        return loginAndGetId(login, password);
    }

    /**
     * Метод авторизации курьера в системе.
     *
     * @param login    логин курьера.
     * @param password пароль курьера.
     * @return ID курьера.
     */
    @Step("Авторизация курьера и получение ID: {login}")
    private int loginAndGetId(String login, String password) {
        return given().baseUri(BASE_URL).header("Content-type", "application/json")
                .body(new Courier(login, password, null))
                .post("/api/v1/courier/login")
                .jsonPath().getInt("id");
    }
}