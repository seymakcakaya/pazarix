package com.pazarix.entity;

public enum OrderStatus {
    PREPARING("Hazırlanıyor", "warning"),
    SHIPPED("Kargoda", "info"),
    DELIVERED("Teslim Edildi", "success"),
    CANCELLED("İptal Edildi", "secondary"),

    RETURNED("İade Edildi", "dark");

    private final String label;
    private final String color;

    OrderStatus(String label, String color) { this.label = label; this.color = color; }
    public String getLabel() { return label; }
    public String getColor() { return color; }
}
