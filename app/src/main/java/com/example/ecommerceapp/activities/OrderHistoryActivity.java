package com.example.ecommerceapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerceapp.R;
import com.example.ecommerceapp.adapters.OrdersAdapter;
import com.example.ecommerceapp.models.OrderModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView ordersRecyclerView;
    private OrdersAdapter ordersAdapter;
    private List<OrderModel> orderModelList;
    private TextView noOrdersText;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        ordersRecyclerView = findViewById(R.id.orders_recycler_view);
        noOrdersText = findViewById(R.id.no_orders_text);

        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        orderModelList = new ArrayList<>();
        ordersAdapter = new OrdersAdapter(this, orderModelList);
        ordersRecyclerView.setAdapter(ordersAdapter);

        loadOrders();
    }

    private void loadOrders() {
        String currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        if (currentUserId == null) {
            noOrdersText.setVisibility(View.VISIBLE);
            ordersRecyclerView.setVisibility(View.GONE);
            return;
        }

        db.collection("Orders").whereEqualTo("userId", currentUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        orderModelList.clear();
                        for (DocumentSnapshot doc : task.getResult()) {
                            OrderModel order = doc.toObject(OrderModel.class);
                            order.setOrderId(doc.getId());
                            orderModelList.add(order);
                        }

                        // Manual Safe Sorting for "Latest First" (Descending)
                        Collections.sort(orderModelList, (o1, o2) -> {
                            if (o1.getOrderTime() == null && o2.getOrderTime() == null) {
                                return 0; // Both are old, keep original order
                            }
                            if (o1.getOrderTime() == null) {
                                return 1; // o1 is old, send to bottom
                            }
                            if (o2.getOrderTime() == null) {
                                return -1; // o2 is old, send to bottom (so o1 comes first)
                            }
                            // Both have timestamps, sort newest first
                            return o2.getOrderTime().compareTo(o1.getOrderTime());
                        });

                        if (orderModelList.isEmpty()) {
                            noOrdersText.setVisibility(View.VISIBLE);
                            ordersRecyclerView.setVisibility(View.GONE);
                        } else {
                            noOrdersText.setVisibility(View.GONE);
                            ordersRecyclerView.setVisibility(View.VISIBLE);
                            ordersAdapter.notifyDataSetChanged();
                        }
                    } else {
                        noOrdersText.setVisibility(View.VISIBLE);
                        ordersRecyclerView.setVisibility(View.GONE);
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
