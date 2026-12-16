package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.cart.CartManager;
import es.ugr.dss.dssshop.model.Product;

public class ProductAdapter extends
        RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> products;

    public ProductAdapter(List<Product> products) {
        this.products = products;
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);

        return new ProductViewHolder(row);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ProductViewHolder holder, int position) {

        Product product = products.get(position);

        // Mostrar nombre y precio.
        holder.txtName.setText(product.getName());

        holder.txtPrice.setText(String.format(
                Locale.getDefault(),
                "%.2f EUR",
                product.getPrice()
        ));

        // Mostrar la imagen cuando exista una URL
        String imageUrl = product.getImageUrl();

        if (imageUrl != null && !imageUrl.isBlank()) {

            holder.imgProduct.setVisibility(View.VISIBLE);

            Glide.with(holder.itemView)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(holder.imgProduct);

        } else {

            // Cancelar cargas anteriores al reutilizar la fila
            Glide.with(holder.itemView)
                    .clear(holder.imgProduct);

            holder.imgProduct.setImageDrawable(null);
            holder.imgProduct.setVisibility(View.GONE);
        }

        // Añadir producto al carrito
        holder.btnAdd.setOnClickListener(v -> {

            CartManager.addProduct(product);

            Toast.makeText(
                    holder.itemView.getContext(),
                    product.getName() + " added to cart",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {

        TextView txtName;
        TextView txtPrice;
        ImageView imgProduct;
        Button btnAdd;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
