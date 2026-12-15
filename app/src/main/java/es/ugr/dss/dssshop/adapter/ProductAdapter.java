package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;


import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.cart.CartManager;


import android.view.View;
import android.widget.Button;
import android.widget.TextView;


public class ProductAdapter extends
RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
private final List<Product>products;
public ProductAdapter(List<Product> products){
    this.products=products;
}
@Override public int getItemCount(){
    return products.size();
}
    @Override
    public ProductViewHolder onCreateViewHolder(
            ViewGroup parent, int viewType){
        View row= LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product,parent, false);
        return new ProductViewHolder(row);
    }
    @Override
    public void onBindViewHolder(
            ProductViewHolder holder, int position){
        Product p= products.get(position);
        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(
                Locale.getDefault(), "%.2fEUR",p.getPrice()));

        // Cuando se pulse el botón add --> se guarda el producto en la lista de CartManager
        holder.btnAdd.setOnClickListener(v -> {
            CartManager.addProduct(p);
            Toast.makeText(
                    holder.itemView.getContext(),
                    p.getName() + " added to cart",
                    Toast.LENGTH_SHORT
            ).show();

        });
    }
    static class ProductViewHolder extends RecyclerView.ViewHolder {

        TextView txtName;
        TextView txtPrice;
        Button btnAdd;

        public ProductViewHolder(View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
