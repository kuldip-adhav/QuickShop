package com.example.ecommerceapp.activities;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.BuyNowSession;
import com.example.ecommerceapp.models.MyCartModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PaymentActivity extends AppCompatActivity {

    private static final String TAG = "PaymentActivity";
    private static final String CHANNEL_ID = "order_channel";
    private static final int NOTIFICATION_PERMISSION_CODE = 101;

    private Toolbar toolbar;
    private TextView total;
    private Button checkoutBtn;
    private RadioGroup paymentOptions;
    private RadioButton radioCod;
    private RadioButton radioOnline;
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        toolbar = findViewById(R.id.payment_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        total = findViewById(R.id.total_amt);
        checkoutBtn = findViewById(R.id.checkout_btn);
        paymentOptions = findViewById(R.id.payment_options);
        radioOnline = findViewById(R.id.radio_online);
        radioCod = findViewById(R.id.radio_cod);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Create Notification Channel for Android 8+
        createNotificationChannel();

        // Request Notification Permission for Android 13+
        requestNotificationPermission();

        double totalAmount = 0.0;
        String checkoutType = getIntent().getStringExtra("BUY_TYPE");

        if ("DIRECT".equals(checkoutType) && BuyNowSession.getInstance().hasData()) {
            int directPrice = BuyNowSession.getInstance().getProductPrice();
            int directQuantity = BuyNowSession.getInstance().getQuantity();
            if (directPrice > 0) {
                totalAmount = (double) directPrice * directQuantity;
            }
        } else {
            totalAmount = getIntent().getDoubleExtra("totalAmount", 0.0);
        }

        total.setText("₹" + String.format("%.2f", totalAmount));

        double finalTotalAmount = totalAmount;
        checkoutBtn.setOnClickListener(v -> {
            int selectedId = paymentOptions.getCheckedRadioButtonId();

            if (selectedId == -1) {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            } else if (selectedId == R.id.radio_online) {
                showOnlinePaymentDialog();
            } else if (selectedId == R.id.radio_cod) {
                placeOrder(finalTotalAmount, checkoutType);
            }
        });
    }

    /**
     * Creates a notification channel for Android 8.0 and above.
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Order Notifications";
            String description = "Notifications for order status";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Requests POST_NOTIFICATIONS permission for Android 13+.
     */
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    /**
     * Triggers a local notification when an order is placed.
     */
    private void sendOrderNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher) // Using existing app icon
                .setContentTitle("Order Placed ✅")
                .setContentText("Your order has been placed successfully!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    private void showOnlinePaymentDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Online Payment Unavailable")
                .setMessage("Online payment is currently not supported. Please select Cash on Delivery to complete your order.")
                .setPositiveButton("Select COD", (dialog, which) -> {
                    radioCod.setChecked(true);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }

    private void placeOrder(double totalAmount, String checkoutType) {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Login required to place order", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        String orderId = UUID.randomUUID().toString();
        String address = getIntent().getStringExtra("address");

        List<Map<String, Object>> productList = new ArrayList<>();

        if ("DIRECT".equals(checkoutType)) {
            if (!BuyNowSession.getInstance().hasData()) {
                Toast.makeText(this, "Error: Session expired.", Toast.LENGTH_SHORT).show();
                return;
            }

            BuyNowSession session = BuyNowSession.getInstance();
            Map<String, Object> product = new HashMap<>();
            product.put("productId", session.getProductId());
            product.put("productName", session.getProductName());
            product.put("productPrice", session.getProductPrice());
            product.put("productQuantity", session.getQuantity());
            product.put("productImage", session.getProductImage());
            productList.add(product);

        } else {
            List<MyCartModel> cartItems = (List<MyCartModel>) getIntent().getSerializableExtra("cartItems");
            if (cartItems == null || cartItems.isEmpty()) {
                Toast.makeText(this, "Error: Cart is empty.", Toast.LENGTH_SHORT).show();
                return;
            }
            for (MyCartModel item : cartItems) {
                Map<String, Object> product = new HashMap<>();
                product.put("productId", item.getDocumentId());
                product.put("productName", item.getProductName());
                product.put("productPrice", item.getProductPrice());
                product.put("productQuantity", Integer.parseInt(item.getTotalQuantity()));
                product.put("productImage", item.getProductImage());
                productList.add(product);
            }
        }

        Map<String, Object> addressMap = new HashMap<>();
        addressMap.put("fullAddress", address);

        Map<String, Object> orderMap = new HashMap<>();
        orderMap.put("orderId", orderId);
        orderMap.put("userId", userId);
        orderMap.put("orderStatus", "Placed");
        orderMap.put("paymentMethod", "Cash on Delivery");
        orderMap.put("totalAmount", totalAmount);
        orderMap.put("orderDate", FieldValue.serverTimestamp());
        orderMap.put("orderTime", FieldValue.serverTimestamp());
        orderMap.put("address", addressMap);
        orderMap.put("products", productList);

        firestore.collection("Orders").document(orderId)
                .set(orderMap)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Trigger Notification on Success
                        sendOrderNotification();

                        if ("DIRECT".equals(checkoutType)) {
                            BuyNowSession.getInstance().clear();
                        } else {
                            clearCart(userId);
                        }
                        Intent intent = new Intent(PaymentActivity.this, OrderPlacedActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(PaymentActivity.this, "Failed to place order", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void clearCart(String userId) {
        firestore.collection("AddToCart").document(userId)
                .collection("User")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            document.getReference().delete();
                        }
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Notification permission granted");
            } else {
                Log.d(TAG, "Notification permission denied");
            }
        }
    }
}
