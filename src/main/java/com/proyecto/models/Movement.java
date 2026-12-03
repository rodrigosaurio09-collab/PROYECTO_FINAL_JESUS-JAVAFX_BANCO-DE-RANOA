package com.proyecto.models;

public class Movement {

    private String date;//ya formateada: yyyy-MM-dd HH:mm
    private String type;
    private String detail;
    private double amount;// positivo = entra dinero, negativo = sale

    public Movement(String date, String type, String detail, double amount) {
        this.date = date;
        this.type = type;
        this.detail = detail;
        this.amount = amount;
    }

    public String getDate() { return date; }
    public String getType() { return type; }
    public String getDetail() { return detail; }
    public double getAmount() { return amount; }

    // Lo que se muestra en la columna "Monto"
    public String getAmountText() {
        return String.format("%s$%.2f", amount < 0 ? "-" : "+", Math.abs(amount));
    }
}