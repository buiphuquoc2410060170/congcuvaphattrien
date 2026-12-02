package com.example.warehouse.model;

public enum TransactionType {
    IN("Nhập kho", "in"),
    OUT("Xuất kho", "out");

    private final String label;
    private final String path;

    TransactionType(String label, String path) {
        this.label = label;
        this.path = path;
    }

    public String getLabel() { return label; }
    public String getPath() { return path; }
}
