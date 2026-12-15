package es.ugr.dss.dssshop.model;

// Representa la respuesta de validación devuelta por Spring Boot
public class OrderResponse {

    private String message;
    private int items;
    private double total;
    private Long orderId;
    public Long getOrderId() {
        return orderId;
    }
    public String getMessage() {
        return message;
    }

    public int getItems() {
        return items;
    }

    public double getTotal() {
        return total;
    }
}
