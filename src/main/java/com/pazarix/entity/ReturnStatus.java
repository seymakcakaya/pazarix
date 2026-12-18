package com.pazarix.entity;

public enum ReturnStatus {
    REQUESTED("Satıcı onayı bekliyor", "warning"),
    APPROVED("İade onaylandı", "success"),
    REJECTED("İade reddedildi", "danger");

    private final String label;
    private final String color;

    ReturnStatus(String label, String color) { this.label = label; this.color = color; }
    public String getLabel() { return label; }
    public String getColor() { return color; }
}
