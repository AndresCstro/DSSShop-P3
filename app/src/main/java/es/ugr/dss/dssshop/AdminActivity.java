package es.ugr.dss.dssshop;

import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private EditText edtUsername;
    private EditText edtPassword;
    private EditText edtName;
    private EditText edtPrice;
    private EditText edtImageUrl;

    private RecyclerView recyclerProducts;
    private final List<Product> products = new ArrayList<>();
    private AdminAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        edtUsername = findViewById(R.id.edtAdminUsername);
        edtPassword = findViewById(R.id.edtAdminPassword);
        edtName = findViewById(R.id.edtProductName);
        edtPrice = findViewById(R.id.edtProductPrice);
        edtImageUrl = findViewById(R.id.edtProductImageUrl);

        recyclerProducts = findViewById(R.id.recyclerAdminProducts);
        recyclerProducts.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new AdminAdapter();
        recyclerProducts.setAdapter(adapter);

        Button btnCreate = findViewById(R.id.btnCreateProduct);
        Button btnRefresh = findViewById(R.id.btnRefreshProducts);
        Button btnBack = findViewById(R.id.btnBackAdmin);

        btnCreate.setOnClickListener(v -> createProduct());
        btnRefresh.setOnClickListener(v -> loadProducts());
        btnBack.setOnClickListener(v -> finish());

        loadProducts();
    }

    // Construir la cabecera de autenticación HTTP Basic
    private String getAuthorization() {

        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Enter username and password",
                    Toast.LENGTH_SHORT).show();
            return null;
        }

        String credentials = username + ":" + password;

        String encoded = Base64.encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8),
                Base64.NO_WRAP
        );

        return "Basic " + encoded;
    }

    // Crear un producto mediante POST.
    private void createProduct() {

        String authorization = getAuthorization();
        if (authorization == null) return;

        String name = edtName.getText().toString().trim();
        String priceText = edtPrice.getText().toString()
                .trim().replace(',', '.');

        double price;

        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            edtPrice.setError("Invalid price");
            return;
        }

        if (name.isEmpty()) {
            edtName.setError("Product name is required");
            return;
        }

        if (!Double.isFinite(price) || price <= 0) {
            edtPrice.setError("Price must be greater than zero");
            return;
        }


        // Obtener la URL de la imagen
        String imageUrl = edtImageUrl.getText().toString().trim();

        // Validar la URL cuando se haya proporcionado
        if (!imageUrl.isEmpty()
                && !imageUrl.startsWith("https://")
                && !imageUrl.startsWith("http://")) {

            edtImageUrl.setError("Enter a valid HTTP or HTTPS URL");
            return;
        }

        // Crear el producto con imagen opcional
        Product product = new Product(
                name,
                price,
                imageUrl.isEmpty() ? null : imageUrl
        );


        ApiClient.getProductApi()
                .createProduct(authorization, product)
                .enqueue(new Callback<Product>() {

                    @Override
                    public void onResponse(
                            Call<Product> call,
                            Response<Product> response) {

                        if (response.code() == 201) {

                            Toast.makeText(
                                    AdminActivity.this,
                                    "Product created",
                                    Toast.LENGTH_SHORT
                            ).show();

                            edtName.setText("");
                            edtPrice.setText("");
                            edtImageUrl.setText("");
                            loadProducts();

                        } else {
                            showHttpError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Product> call, Throwable t) {

                        showConnectionError();
                    }
                });
    }

    // Consultar productos mediante GET
    private void loadProducts() {

        ApiClient.getProductApi()
                .getProducts()
                .enqueue(new Callback<List<Product>>() {

                    @Override
                    public void onResponse(
                            Call<List<Product>> call,
                            Response<List<Product>> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            products.clear();
                            products.addAll(response.body());
                            adapter.notifyDataSetChanged();

                        } else {
                            showHttpError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Product>> call,
                            Throwable t) {

                        showConnectionError();
                    }
                });
    }

    // Confirmar eliminación de un producto
    private void confirmDelete(Product product) {

        new AlertDialog.Builder(this)
                .setTitle("Delete product")
                .setMessage("Delete " + product.getName() + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete",
                        (dialog, which) -> deleteProduct(product))
                .show();
    }

    // Delete
    private void deleteProduct(Product product) {

        String authorization = getAuthorization();
        if (authorization == null) return;

        ApiClient.getProductApi()
                .deleteProduct(authorization, product.getId())
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(
                            Call<Void> call,
                            Response<Void> response) {

                        if (response.code() == 204) {

                            Toast.makeText(
                                    AdminActivity.this,
                                    "Product deleted",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadProducts();

                        } else {
                            showHttpError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Void> call, Throwable t) {

                        showConnectionError();
                    }
                });
    }

    // Errores HTTP
    private void showHttpError(int code) {

        String message;

        if (code == 401) {
            message = "Invalid credentials";
        } else if (code == 403) {
            message = "Administrator permissions required";
        } else if (code == 400) {
            message = "Invalid product data";
        } else if (code == 404) {
            message = "Product not found";
        } else {
            message = "HTTP error: " + code;
        }

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void showConnectionError() {
        Toast.makeText(this,
                "Cannot connect to the server",
                Toast.LENGTH_LONG).show();
    }

    // Adaptador para administrar productos
    private class AdminAdapter extends
            RecyclerView.Adapter<AdminAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {

            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_product, parent, false);

            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(
                @NonNull ViewHolder holder, int position) {

            Product product = products.get(position);

            holder.name.setText(product.getName());

            holder.price.setText(String.format(
                    Locale.getDefault(),
                    "%.2f EUR", product.getPrice()
            ));

            holder.deleteButton.setText("Delete");

            holder.deleteButton.setOnClickListener(
                    v -> confirmDelete(product)
            );
        }

        @Override
        public int getItemCount() {
            return products.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {

            TextView name;
            TextView price;
            Button deleteButton;

            ViewHolder(View itemView) {
                super(itemView);

                name = itemView.findViewById(R.id.txtProductName);
                price = itemView.findViewById(R.id.txtProductPrice);
                deleteButton = itemView.findViewById(
                        R.id.btnAddToCart
                );
            }
        }
    }
}
