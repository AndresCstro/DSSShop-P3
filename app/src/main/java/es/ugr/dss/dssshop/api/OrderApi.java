
package es.ugr.dss.dssshop.api;

import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

// Define la petición REST para enviar pedidos al backend.
public interface OrderApi {

    @POST("api/orders")
    Call<OrderResponse> sendOrder(
            @Header("Authorization") String authorization,
            @Body OrderRequest request
    );
}
