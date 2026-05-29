package com.torhristis.astacopter;

public class TelemetryParameter {

    private int id;  // Уникальный идентификатор (например, "param1")
    private boolean value1; // Первое значение
    private String value2; // Второе значение
    private String value3; // Третье значение
    private String value4; // 4 значение

    // Конструктор
    public TelemetryParameter(int id, boolean value1, String value2, String value3, String value4) {
        this.id = id;
        this.value1 = value1;
        this.value2 = value2;
        this.value3 = value3;
        this.value4 = value4;
    }

    // Геттеры
    public int getId() { return id; }
    public boolean getValue1() { return value1; }
    public String getValue2() { return value2; }
    public String getValue3() { return value3; }
    public String getValue4() { return value4; }

    // Опционально: сеттеры для изменения значений
    public void setValue1(boolean value1) { this.value1 = value1; }
    public void setValue2(String value2) { this.value2 = value2; }
    public void setValue3(String value3) { this.value3 = value3; }
    public void setValue4(String value4) { this.value4 = value4; }

}