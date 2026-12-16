package es.ugr.dss.dssshop;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.adapter.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerProducts;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        // Botón que permite acceder a la pantalla del carrito.
        Button btnViewCart = findViewById(R.id.btnViewCart);

        // Al pulsarlo, se abre CartActivity
        btnViewCart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CartActivity.class);
            startActivity(intent);
        });

        recyclerProducts=findViewById(R.id.recyclerProducts);
        recyclerProducts.setLayoutManager(
                new LinearLayoutManager(this));
        //loadProducts();

        // Abrir el mapa desde el catálogo
        Button btnViewStoresMap = findViewById(R.id.btnViewStoresMap);

        btnViewStoresMap.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MapsActivity.class);
            startActivity(intent);
        });


        // Abrir la pantalla de administración.
        Button btnAdminProducts = findViewById(R.id.btnAdminProducts);

        btnAdminProducts.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AdminActivity.class
            );
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        // Actualizar el catálogo al volver a esta pantalla.
        loadProducts();
    }


    private void loadProducts() {

        ApiClient.getProductApi()
                .getProducts()
                .enqueue(new Callback<List<Product>>() {

                    @Override
                    public void onResponse(
                            Call<List<Product>> call,
                            Response<List<Product>> response) {

                        if (!response.isSuccessful()) {
                            Toast.makeText(
                                    MainActivity.this,
                                    "HTTP error: " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        List<Product> products = response.body();


                        if (products == null) {
                            Toast.makeText(
                                    MainActivity.this,
                                    "Invalid server response",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        // Actualizar siempre
                        recyclerProducts.setAdapter(new ProductAdapter(products));

                    }

                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable t) {

                        Toast.makeText(
                                MainActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}