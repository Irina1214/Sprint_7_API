package org.example;

import java.util.List;

/**
 * Класс заказа в системе Яндекс.Самокат.
 * Используется для создания новых заказов через API.
 *
 * @author irina_zakirova
 */
public class Order {
    /**
     * Имя заказчика.
     */
    private String firstName;
    /**
     * Фамилия заказчика.
     */
    private String lastName;
    /**
     * Адрес заказчика.
     */
    private String address;
    /**
     * Ближайшая к заказчику станция метро.
     */
    private String metroStation;
    /**
     * Телефон заказчика.
     */
    private String phone;
    /**
     * Количество дней аренды.
     */
    private int rentTime;
    /**
     * Дата доставки.
     */
    private String deliveryDate;
    /**
     * Комментарий от заказчика.
     */
    private String comment;
    /**
     * Предпочитаемый цвет самоката.
     */
    private List<String> color;

    /**
     * Конструктор без параметров.
     */
    public Order() {

    }

    /**
     * Конструктор с параметрами.
     *
     * @param firstName    имя заказчика.
     * @param lastName     фамилия заказчика.
     * @param address      адрес заказчика.
     * @param metroStation ближайшая к заказчику станция метро.
     * @param phone        телефон заказчика.
     * @param rentTime     количество дней аренды.
     * @param deliveryDate дата доставкт.
     * @param comment      комментарий от заказчика.
     * @param color        предпочитаемый цвет самоката.
     */
    public Order(String firstName, String lastName, String address, String metroStation,
                 String phone, int rentTime, String deliveryDate, String comment, List<String> color) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.metroStation = metroStation;
        this.phone = phone;
        this.rentTime = rentTime;
        this.deliveryDate = deliveryDate;
        this.comment = comment;
        this.color = color;
    }

    /**
     * Геттеры и сеттеры для доступа к приватным полям класса.
     */
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getMetroStation() {
        return metroStation;
    }

    public void setMetroStation(String metroStation) {
        this.metroStation = metroStation;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getRentTime() {
        return rentTime;
    }

    public void setRentTime(int rentTime) {
        this.rentTime = rentTime;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(String deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<String> getColor() {
        return color;
    }

    public void setColor(List<String> color) {
        this.color = color;
    }
}