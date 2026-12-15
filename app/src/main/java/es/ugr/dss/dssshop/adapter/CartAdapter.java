
package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.cart.CartManager;
import es.ugr.dss.dssshop.model.Product;

// Adaptador que conecta los productos del carrito con el RecyclerView.
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    // Lista de productos que se mostrarán en el carrito.
    private final List<Product> products;

    private final Runnable onCartChanged;
    // Constructor: recibe la lista de productos del carrito.
    public CartAdapter(List<Product> products, Runnable onCartChanged) {
        this.products = products;
        this.onCartChanged = onCartChanged;
    }

    // Crea una nueva fila visual a partir de item_product.xml.
    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);

        return new CartViewHolder(row);
    }

    // Asocia los datos de un producto con una fila del RecyclerView.
    @Override
    public void onBindViewHolder(
            @NonNull CartViewHolder holder, int position) {

        // Obtiene el producto correspondiente a la posición actual.
        Product p = products.get(position);

        // Muestra el nombre y el precio del producto.
        holder.txtName.setText(p.getName());

        holder.txtPrice.setText(
                String.format(
                        Locale.getDefault(),
                        "%.2f EUR",
                        p.getPrice()
                )
        );

        // Reutilizamos el botón Add del catálogo como botón Remove.
        holder.btnRemove.setText("Remove");

        // Define qué ocurre cuando se pulsa Remove.
        holder.btnRemove.setOnClickListener(v -> {

            // Obtiene la posición actual de la fila.
            int currentPosition = holder.getBindingAdapterPosition();

            // Comprueba que la posición siga siendo válida.
            if (currentPosition == RecyclerView.NO_POSITION) {
                return;
            }

            // Identifica el producto que queremos eliminar.
            Product selectedProduct = products.get(currentPosition);

            // Elimina el producto de la lista almacenada en CartManager.
            CartManager.removeProduct(selectedProduct);

            // Notifica al RecyclerView que debe actualizar sus filas.
            notifyDataSetChanged();

            // Avisar a CartActivity de que el carrito ha cambiado.
            onCartChanged.run();
        });
    }

    // Devuelve el número de productos que contiene el carrito.
    @Override
    public int getItemCount() {
        return products.size();
    }

    // Mantiene las referencias a las vistas de una fila.
    // Permite reutilizarlas sin buscarlas cada vez.
    static class CartViewHolder extends RecyclerView.ViewHolder {

        TextView txtName;
        TextView txtPrice;
        Button btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            // Relaciona los componentes Java con los elementos del XML.
            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);

            // Es el mismo botón del XML, pero aquí servirá para eliminar.
            btnRemove = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
