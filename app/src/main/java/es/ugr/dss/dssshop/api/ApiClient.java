package es.ugr.dss.dssshop.api;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import es.ugr.dss.dssshop.api.StoreApi;
public class ApiClient{
    private static final String BASE_URL =
            "http://10.0.2.2:8080/";
    private static final Retrofit retrofit =
            new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
    public static ProductApi getProductApi(){
        return retrofit.create(ProductApi.class);
    }

    // Proporciona el cliente REST para los pedidos.
    public static OrderApi getOrderApi() {
        return retrofit.create(OrderApi.class);
    }

    // Proporciona cliente REST para las tiendas
    public static StoreApi getStoreApi() {
        return retrofit.create(StoreApi.class);
    }
}