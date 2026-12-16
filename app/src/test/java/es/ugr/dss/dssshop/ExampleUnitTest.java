
package es.ugr.dss.dssshop;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import es.ugr.dss.dssshop.cart.CartManager;
import es.ugr.dss.dssshop.model.Product;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ExampleUnitTest {

    @Before
    public void setUp() {
        // Empezar cada prueba con el carrito vacío.
        CartManager.clearCart();
    }

    @After
    public void tearDown() {
        // Evitar que una prueba afecte a las siguientes.
        CartManager.clearCart();
    }

    @Test
    public void addProduct_addsItemToCart() {

        Product product = new Product("Leche", 1.50);

        CartManager.addProduct(product);

        assertEquals(1, CartManager.getCartItems().size());
        assertTrue(CartManager.getCartItems().contains(product));
    }

    @Test
    public void removeProduct_removesItemFromCart() {

        Product product = new Product("Pan", 2.00);

        CartManager.addProduct(product);
        CartManager.removeProduct(product);

        assertTrue(CartManager.getCartItems().isEmpty());
    }

    @Test
    public void getTotal_calculatesCorrectAmount() {

        CartManager.addProduct(new Product("Leche", 1.50));
        CartManager.addProduct(new Product("Queso", 8.75));

        assertEquals(10.25, CartManager.getTotal(), 0.001);
    }

    @Test
    public void clearCart_removesAllItems() {

        CartManager.addProduct(new Product("Pan", 2.00));
        CartManager.addProduct(new Product("Cafe", 3.40));

        CartManager.clearCart();

        assertTrue(CartManager.getCartItems().isEmpty());
        assertEquals(0.0, CartManager.getTotal(), 0.001);
    }
}
