package es.ugr.dss.dssshop.model;

import java.util.List;

// Representa los productos que Android envía al backend.
public class OrderRequest {

    private final List<Long> productIds;

    public OrderRequest(List<Long> productIds) {
        this.productIds = productIds;
    }

    public List<Long> getProductIds() {
        return productIds;
    }
}
