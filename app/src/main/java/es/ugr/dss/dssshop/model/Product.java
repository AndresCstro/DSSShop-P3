
package es.ugr.dss.dssshop.model;

public class Product {

    private Long id;
    private String name;
    private double price;
    private String imageUrl;

    // Constructor vacío para Gson.
    public Product() {
    }

    // Constructor para crear productos sin imagen
    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    // Constructor para crear productos con imagen
    public Product(String name, double price, String imageUrl) {
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
