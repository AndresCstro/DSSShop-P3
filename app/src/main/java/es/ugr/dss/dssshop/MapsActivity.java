package es.ugr.dss.dssshop;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import android.content.Intent;
import android.net.Uri;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import java.util.List;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Store;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapsActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private GoogleMap googleMap;

    // Gestiona la respuesta del usuario a la solicitud de permisos.
    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    permissions -> {

                        boolean fine = Boolean.TRUE.equals(
                                permissions.get(Manifest.permission.ACCESS_FINE_LOCATION));

                        boolean coarse = Boolean.TRUE.equals(
                                permissions.get(Manifest.permission.ACCESS_COARSE_LOCATION));

                        if (fine || coarse) {
                            enableMyLocation();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Location permission denied",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_maps);

        // Botón para regresar al catálogo.
        Button btnBack = findViewById(R.id.btnBackFromMap);
        btnBack.setOnClickListener(v -> finish());

        // Obtener e inicializar el fragmento del mapa.
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }


    @Override
    public void onMapReady(@NonNull GoogleMap map) {

        googleMap = map;

        // Posición inicial del mapa: Granada.
        LatLng granada = new LatLng(37.1773, -3.5986);

        googleMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(granada, 12f)
        );

        // Mostrar controles de zoom.
        googleMap.getUiSettings()
                .setZoomControlsEnabled(true);

        // Mantener la ubicación del dispositivo.
        enableMyLocation();

        // Obtener las tiendas desde Spring Boot.
        loadStores();


        // Abrir indicaciones al pulsar el nombre de una tienda
        googleMap.setOnInfoWindowClickListener(marker -> {

            // Recuperar las coordenadas del marcador seleccionado
            LatLng destination = marker.getPosition();

            // Construir la URL de indicaciones de Google Maps
            String url = "https://www.google.com/maps/dir/?api=1"
                    + "&destination=" + destination.latitude
                    + "," + destination.longitude
                    + "&travelmode=driving";

            // Abrir Google Maps o un navegador compatible
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
            );

            startActivity(intent);
        });

    }


    // Comprueba los permisos antes de activar la ubicación.
    @SuppressLint("MissingPermission")
    private void enableMyLocation() {

        if (googleMap == null) {
            return;
        }

        boolean fineGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {

            // Mostrar la posición del dispositivo en el mapa.
            googleMap.setMyLocationEnabled(true);

            // Mostrar el botón para centrar el mapa en esa posición.
            googleMap.getUiSettings()
                    .setMyLocationButtonEnabled(true);

        } else {

            // Solicitar ambos permisos durante la ejecución.
            locationPermissionLauncher.launch(
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }
            );
        }
    }

    private void loadStores() {

        // Asíncrono
        ApiClient.getStoreApi().getStores().enqueue(
                new Callback<List<Store>>() {

                    @Override
                    public void onResponse(
                            Call<List<Store>> call,
                            Response<List<Store>> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            List<Store> stores = response.body();

                            // Eliminar marcadores anteriores.
                            googleMap.clear();

                            // Crear un marcador para cada tienda.
                            for (Store store : stores) {

                                LatLng position = new LatLng(
                                        store.getLatitude(),
                                        store.getLongitude()
                                );

                                googleMap.addMarker(
                                        new MarkerOptions()
                                                .position(position)
                                                .title(store.getName())
                                );
                            }

                        } else {

                            Toast.makeText(
                                    MapsActivity.this,
                                    "Error loading stores: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Store>> call,
                            Throwable t) {

                        Toast.makeText(
                                MapsActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

}
