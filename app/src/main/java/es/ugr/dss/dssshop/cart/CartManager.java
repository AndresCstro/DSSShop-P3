package es.ugr.dss.dssshop.cart;

import java.util.ArrayList;
import java.util.List;

import es.ugr.dss.dssshop.model.Product;

public class CartManager {

    // La lista de la compra (carrito)
    private static final List<Product> cartItems = new ArrayList<>();

    // Función para añadir un producto al carrito
    public static void addProduct(Product product) {
        cartItems.add(product);
    }

    // Función para eliminar un producto del carrito
    public static void removeProduct(Product product) {
        cartItems.remove(product);
    }

    // Función para listar los distintos productos del carrito
    public static List<Product> getCartItems() {
        return cartItems;
    }

    // Función para eliminar todos los productos del carrito
    public static void clearCart() {
        cartItems.clear();
    }

    // Calcula el precio total de los productos del carrito.
    public static double getTotal() {

        double total = 0;

        for (Product product : cartItems) {
            total += product.getPrice();
        }

        return total;
    }
}