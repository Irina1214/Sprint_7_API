package org.example;

/**
 * Класс курьера в системе Яндекс.Самокат.
 * Используется для создания и авторизации курьеров через API.
 *
 * @author irina_zakirova
 */
public class Courier {

    /**
     * Логин курьера.
     */
    private String login;
    /**
     * Пароль курьера.
     */
    private String password;
    /**
     * Имя курьера.
     */
    private String firstName;

    /**
     * Констркутор без параметров.
     */
    public Courier() {
    }

    /**
     * Конструктор с параметрами.
     *
     * @param login     логин курьера.
     * @param password  пароль курьера.
     * @param firstName имя курьера.
     */
    public Courier(String login, String password, String firstName) {
        this.login = login;
        this.password = password;
        this.firstName = firstName;
    }

    /**
     * Геттеры и сеттеры для доступа к приватным полям класса.
     *
     */
    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
}
