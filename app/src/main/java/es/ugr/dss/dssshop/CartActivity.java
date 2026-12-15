package es.ugr.dss.dssshop;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.cart.CartManager;
import android.widget.Button;
import android.widget.TextView;
import java.util.Locale;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.text.InputType;
import androidx.appcompat.app.AlertDialog;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;
// Se comunica con el layout de activity_cart
public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;

    private TextView txtCartTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Cargar diseño de la pantalla del carrito e inicializar total-carrito
        setContentView(R.layout.activity_cart);
        txtCartTotal = findViewById(R.id.txtCartTotal);

        // Obtener recyclerView definido en el xml
        recyclerCart = findViewById(R.id.recyclerCart);

        // Organizar los productos en vertical
        recyclerCart.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Conectar el carrito con su adaptador.
        recyclerCart.setAdapter(
                new CartAdapter(
                        CartManager.getCartItems(),
                        this::updateCartTotal
                )
        );

        // Mostrar el total inicial.
        updateCartTotal();

        // Botón para iniciar el checkout
        Button btnCheckout = findViewById(R.id.btnCheckout);

        btnCheckout.setOnClickListener(v -> {
            showCheckoutDialog();
        });

        // Botón para volver al catálogo de productos.
        Button btnContinueShopping = findViewById(R.id.btnContinueShopping);

        btnContinueShopping.setOnClickListener(v -> {
            finish();
        });
    }

    // Actualiza el importe total mostrado en pantalla.
    private void updateCartTotal() {

        double total = CartManager.getTotal();

        txtCartTotal.setText(
                String.format(
                        Locale.getDefault(),
                        "Total: %.2f EUR",
                        total
                )
        );
    }


    /**
     * Muestra un diálogo para introducir las credenciales
     * necesarias antes de realizar el checkout.
     */
    private void showCheckoutDialog() {

        // Campo para introducir el nombre de usuario.
        EditText inputUsername = new EditText(this);
        inputUsername.setHint("Username");
        inputUsername.setSingleLine(true);

        // Campo para introducir la contraseña.
        EditText inputPassword = new EditText(this);
        inputPassword.setHint("Password");
        inputPassword.setSingleLine(true);

        // Oculta visualmente los caracteres de la contraseña.
        inputPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        // Contenedor vertical para los dos campos.
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (
                20 * getResources().getDisplayMetrics().density
        );

        layout.setPadding(padding, 0, padding, 0);

        layout.addView(inputUsername);
        layout.addView(inputPassword);

        // Construcción del diálogo de autenticación.
        new AlertDialog.Builder(this)
                .setTitle("Checkout authentication")
                .setMessage("Enter your Spring Boot shop credentials")
                .setView(layout)

                // Cierra el diálogo sin realizar ninguna acción.
                .setNegativeButton("Cancel", null)

                // Obtiene las credenciales al pulsar Continue.
                .setPositiveButton("Continue", (dialog, which) -> {

                    String username =
                            inputUsername.getText().toString().trim();

                    String password =
                            inputPassword.getText().toString();

                    // Comprobar que ambos campos tienen contenido.
                    if (username.isEmpty() || password.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Username and password are required",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    // Enviar el pedido al backend con las credenciales introducidas.
                    sendOrder(username, password);

                })
                .show();
    }

    /**
     * Envía los productos del carrito al backend Spring Boot
     * utilizando Retrofit y autenticación HTTP Basic.
     */
    private void sendOrder(String username, String password) {

        // Recuperar los identificadores de los productos del carrito.
        List<Long> productIds = new ArrayList<>();

        for (Product product : CartManager.getCartItems()) {
            productIds.add(product.getId());
        }

        // Evitar enviar un pedido vacío.
        if (productIds.isEmpty()) {
            Toast.makeText(
                    this,
                    "Cart is empty",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Crear el objeto que Gson convertirá a JSON.
        OrderRequest request = new OrderRequest(productIds);

        // Codificar las credenciales para HTTP Basic.
        String credentials = username + ":" + password;

        String encodedCredentials = Base64.encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8),
                Base64.NO_WRAP
        );

        String authorization = "Basic " + encodedCredentials;

        // Enviar la petición POST de manera asíncrona.
        ApiClient.getOrderApi()
                .sendOrder(authorization, request)
                .enqueue(new Callback<OrderResponse>() {

                    @Override
                    public void onResponse(
                            Call<OrderResponse> call,
                            Response<OrderResponse> response) {

                        // Comprobar si el servidor aceptó el pedido.

                        if (response.isSuccessful() && response.body() != null) {

                            // Recuperar la confirmación del pedido.
                            OrderResponse order = response.body();

                            // Vaciar el carrito cuando el backend
                            // haya confirmado que la compra se ha registrado
                            CartManager.clearCart();

                            // Actualizar los productos y el total de la pantalla
                            recyclerCart.getAdapter().notifyDataSetChanged();
                            updateCartTotal();

                            // Mostrar el resultado de la compra
                            new AlertDialog.Builder(CartActivity.this)
                                    .setTitle("Order registered")
                                    .setMessage(String.format(
                                            Locale.getDefault(),
                                            "Order ID: %d\nItems: %d\nTotal: %.2f EUR",
                                            order.getOrderId(),
                                            order.getItems(),
                                            order.getTotal()
                                    ))
                                    .setPositiveButton("Continue Shopping",
                                            (dialog, which) -> finish())
                                    .show();
                        }
                        else {

                            // Mostrar errores HTTP como 400 o 401.
                            Toast.makeText(
                                    CartActivity.this,
                                    "Order error: HTTP " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<OrderResponse> call,
                            Throwable error) {

                        // Error de conexión con Spring Boot.
                        Toast.makeText(
                                CartActivity.this,
                                "Connection error: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }


}