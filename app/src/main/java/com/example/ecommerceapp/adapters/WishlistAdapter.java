package com.example.ecommerceapp.adapters;

import android.content.Context;
import android.content.Intent;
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
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.activities.DetailedActivity;
import com.example.ecommerceapp.models.ShowAllModel;
import com.example.ecommerceapp.models.WishlistModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.ViewHolder> {

    private Context context;
    private List<WishlistModel> list;
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;

    public WishlistAdapter(Context context, List<WishlistModel> list) {
        this.context = context;
        this.list = list;
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.wishlist_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WishlistModel product = list.get(position);

        Glide.with(context).load(product.getProductImage()).into(holder.wishlistImg);
        holder.wishlistName.setText(product.getProductName());
        holder.wishlistPrice.setText("₹" + product.getProductPrice());

        holder.itemView.setClickable(false);
        holder.itemView.setFocusable(false);
        holder.itemView.setOnClickListener(null);

        holder.addToCartBtn.setOnClickListener(v -> addToCart(product));

        holder.wishlistDelete.setOnClickListener(v -> {
            if (auth.getCurrentUser() != null) {
                firestore.collection("Wishlist").document(auth.getCurrentUser().getUid())
                        .collection("UserWishlist").document(product.getProductId())
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                            Toast.makeText(context, "Removed from Wishlist", Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    private void addToCart(WishlistModel product) {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(context, "Please login to add items to your cart", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        firestore.collection("AddToCart").document(userId).collection("User")
                .whereEqualTo("productId", product.getProductId())
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            // Add as new item
                            String saveCurrentTime, saveCurrentDate;
                            Calendar calForDate = Calendar.getInstance();
                            SimpleDateFormat currentDate = new SimpleDateFormat("MM dd, yyyy");
                            saveCurrentDate = currentDate.format(calForDate.getTime());
                            SimpleDateFormat currentTime = new SimpleDateFormat("HH:mm:ss a");
                            saveCurrentTime = currentTime.format(calForDate.getTime());

                            final HashMap<String, Object> cartMap = new HashMap<>();
                            cartMap.put("productId", product.getProductId());
                            cartMap.put("productName", product.getProductName());
                            cartMap.put("productPrice", String.valueOf(product.getProductPrice()));
                            cartMap.put("currentTime", saveCurrentTime);
                            cartMap.put("currentDate", saveCurrentDate);
                            cartMap.put("totalQuantity", "1");
                            cartMap.put("totalPrice", product.getProductPrice());
                            cartMap.put("productImage", product.getProductImage());

                            firestore.collection("AddToCart").document(userId).collection("User").add(cartMap)
                                    .addOnSuccessListener(documentReference -> Toast.makeText(context, "Added to Cart", Toast.LENGTH_SHORT).show());
                        } else {
                            // Update quantity
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                int currentQuantity = Integer.parseInt(document.getString("totalQuantity"));
                                int newQuantity = currentQuantity + 1;
                                int newTotalPrice = product.getProductPrice() * newQuantity;

                                document.getReference().update("totalQuantity", String.valueOf(newQuantity), "totalPrice", newTotalPrice)
                                        .addOnSuccessListener(aVoid -> Toast.makeText(context, "Added to Cart", Toast.LENGTH_SHORT).show());
                            }
                        }
                    }
                });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView wishlistImg, wishlistDelete;
        TextView wishlistName, wishlistPrice;
        Button addToCartBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            wishlistImg = itemView.findViewById(R.id.wishlist_img);
            wishlistName = itemView.findViewById(R.id.wishlist_name);
            wishlistPrice = itemView.findViewById(R.id.wishlist_price);
            addToCartBtn = itemView.findViewById(R.id.add_to_cart_btn);
            wishlistDelete = itemView.findViewById(R.id.wishlist_delete);
        }
    }
}
