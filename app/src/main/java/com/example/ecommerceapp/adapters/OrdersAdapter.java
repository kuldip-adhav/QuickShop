package com.example.ecommerceapp.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.MyCartModel;
import com.example.ecommerceapp.models.OrderModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.ViewHolder> {

    private Context context;
    private List<OrderModel> orderModelList;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private FirebaseFirestore firestore;

    public OrdersAdapter(Context context, List<OrderModel> orderModelList) {
        this.context = context;
        this.orderModelList = orderModelList;
        this.firestore = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderModel order = orderModelList.get(position);

        if (order.getProducts() != null && !order.getProducts().isEmpty()) {
            MyCartModel firstProduct = order.getProducts().get(0);
            holder.productName.setText(firstProduct.getProductName());
            Glide.with(context).load(firstProduct.getProductImage()).into(holder.productImage);
        }

        if (order.getOrderDate() != null) {
            holder.orderDate.setText("Order Date: " + dateFormat.format(order.getOrderDate()));
        }

        holder.totalAmount.setText("Total: ₹" + String.format("%.2f", order.getTotalAmount()));
        holder.orderStatus.setText("Status: " + order.getOrderStatus());

        if ("Placed".equalsIgnoreCase(order.getOrderStatus())) {
            holder.cancelOrderButton.setVisibility(View.VISIBLE);
            holder.orderStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.pink));
            holder.cancelOrderButton.setOnClickListener(v -> showCancelOrderDialog(order, position));
        } else {
            holder.cancelOrderButton.setVisibility(View.GONE);
            if ("Cancelled".equalsIgnoreCase(order.getOrderStatus())) {
                holder.orderStatus.setBackgroundColor(Color.RED);
            } else {
                holder.orderStatus.setBackgroundColor(Color.GRAY);
            }
        }
    }

    private void showCancelOrderDialog(OrderModel order, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Cancel Order")
                .setMessage("Are you sure you want to cancel this order?")
                .setPositiveButton("Yes", (dialog, which) -> cancelOrder(order, position))
                .setNegativeButton("No", null)
                .show();
    }

    private void cancelOrder(OrderModel order, int position) {
        firestore.collection("Orders").document(order.getOrderId())
                .update("orderStatus", "Cancelled")
                .addOnSuccessListener(aVoid -> {
                    order.setOrderStatus("Cancelled");
                    notifyItemChanged(position);
                    Toast.makeText(context, "Order cancelled successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Failed to cancel order", Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return orderModelList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName, orderDate, totalAmount, orderStatus;
        Button cancelOrderButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.product_image);
            productName = itemView.findViewById(R.id.product_name);
            orderDate = itemView.findViewById(R.id.order_date);
            totalAmount = itemView.findViewById(R.id.total_amount);
            orderStatus = itemView.findViewById(R.id.order_status);
            cancelOrderButton = itemView.findViewById(R.id.cancel_order_button);
        }
    }
}
