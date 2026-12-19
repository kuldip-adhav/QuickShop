package com.example.ecommerceapp.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.MyCartModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class MyCartAdapter extends RecyclerView.Adapter<MyCartAdapter.ViewHolder> {

    private Context context;
    private List<MyCartModel> list;
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private CartAdapterListener listener;

    public interface CartAdapterListener {
        void onTotalAmountChanged(double totalAmount);
    }

    public MyCartAdapter(Context context, List<MyCartModel> list, CartAdapterListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.my_cart_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MyCartModel cartModel = list.get(position);

        if (cartModel.getProductImage() != null && !cartModel.getProductImage().isEmpty()) {
            Glide.with(context)
                    .load(cartModel.getProductImage())
                    .placeholder(R.drawable.placeholder)
                    .error(R.drawable.error_image)
                    .into(holder.productImage);
        } else {
            holder.productImage.setImageResource(R.drawable.placeholder);
        }

        holder.name.setText(cartModel.getProductName());
        holder.price.setText("₹" + cartModel.getProductPrice());
        holder.quantity.setText(cartModel.getTotalQuantity());
        holder.totalPrice.setText("Total: ₹" + String.valueOf(cartModel.getTotalPrice()));

        holder.deleteItem.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Remove Item")
                    .setMessage("Are you sure you want to remove this item?")
                    .setPositiveButton("YES", (dialog, which) -> {
                        firestore.collection("AddToCart").document(auth.getCurrentUser().getUid())
                                .collection("User")
                                .document(cartModel.getDocumentId())
                                .delete()
                                .addOnSuccessListener(aVoid -> {
                                    list.remove(cartModel);
                                    notifyDataSetChanged();
                                    calculateAndNotifyTotal();
                                    Toast.makeText(context, "Item Removed", Toast.LENGTH_SHORT).show();
                                });
                    })
                    .setNegativeButton("CANCEL", null)
                    .show();
        });

        holder.quantityPlus.setOnClickListener(v -> {
            int quantity = Integer.parseInt(cartModel.getTotalQuantity()) + 1;
            updateQuantity(cartModel, quantity);
        });

        holder.quantityMinus.setOnClickListener(v -> {
            int quantity = Integer.parseInt(cartModel.getTotalQuantity());
            if (quantity > 1) {
                quantity--;
                updateQuantity(cartModel, quantity);
            }
        });
    }

    private void updateQuantity(MyCartModel cartModel, int quantity) {
        double price = cartModel.getProductPrice(); // Directly use the double value

        cartModel.setTotalQuantity(String.valueOf(quantity));
        cartModel.setTotalPrice((int) (quantity * price));

        firestore.collection("AddToCart").document(auth.getCurrentUser().getUid())
                .collection("User")
                .document(cartModel.getDocumentId())
                .set(cartModel)
                .addOnSuccessListener(aVoid -> {
                    notifyDataSetChanged();
                    calculateAndNotifyTotal();
                });
    }

    private void calculateAndNotifyTotal() {
        double totalAmount = 0.0;
        for (MyCartModel model : list) {
            totalAmount += model.getTotalPrice();
        }
        listener.onTotalAmountChanged(totalAmount);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage, deleteItem, quantityPlus, quantityMinus;
        TextView name, price, quantity, totalPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.cart_product_image);
            name = itemView.findViewById(R.id.product_name);
            price = itemView.findViewById(R.id.product_price);
            quantity = itemView.findViewById(R.id.total_quantity);
            totalPrice = itemView.findViewById(R.id.total_price);
            deleteItem = itemView.findViewById(R.id.delete_item);
            quantityPlus = itemView.findViewById(R.id.quantity_plus);
            quantityMinus = itemView.findViewById(R.id.quantity_minus);
        }
    }
}
