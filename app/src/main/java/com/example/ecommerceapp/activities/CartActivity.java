package com.example.ecommerceapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerceapp.R;
import com.example.ecommerceapp.adapters.MyCartAdapter;
import com.example.ecommerceapp.models.MyCartModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity implements MyCartAdapter.CartAdapterListener {

    TextView overAllAmount;
    Toolbar toolbar;
    RecyclerView recyclerView;
    List<MyCartModel> cartModelList;
    MyCartAdapter cartAdapter;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private TextView emptyCartView;
    private Button buyNowBtn;
    private double totalAmount = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        toolbar = findViewById(R.id.my_cart_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        overAllAmount = findViewById(R.id.textView4);
        recyclerView = findViewById(R.id.cart_rec);
        emptyCartView = findViewById(R.id.empty_cart_view);
        buyNowBtn = findViewById(R.id.buy_now);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartModelList = new ArrayList<>();
        cartAdapter = new MyCartAdapter(this, cartModelList, this);
        recyclerView.setAdapter(cartAdapter);

        firestore.collection("AddToCart").document(auth.getCurrentUser().getUid())
                .collection("User").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            // ISSUE 2 FIX: Clear the list to prevent duplication on reload
                            cartModelList.clear();

                            if (task.getResult().isEmpty()) {
                                showEmptyCart();
                            } else {
                                for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                                    MyCartModel myCartModel = new MyCartModel();
                                    myCartModel.setDocumentId(doc.getId());
                                    myCartModel.setCurrentTime(doc.getString("currentTime"));
                                    myCartModel.setCurrentDate(doc.getString("currentDate"));
                                    myCartModel.setProductName(doc.getString("productName"));
                                    myCartModel.setProductImage(doc.getString("productImage"));

                                    // --- ISSUE 1 FIX: Safely handle totalQuantity ---
                                    Object quantityObject = doc.get("totalQuantity");
                                    String quantityString = "1"; // Default value
                                    if (quantityObject instanceof String) {
                                        quantityString = (String) quantityObject;
                                    } else if (quantityObject instanceof Number) {
                                        quantityString = String.valueOf(((Number) quantityObject).intValue());
                                    }
                                    myCartModel.setTotalQuantity(quantityString);


                                    // --- Safely handle productPrice ---
                                    Object priceObject = doc.get("productPrice");
                                    double productPrice = 0.0;
                                    if (priceObject instanceof String) {
                                        try {
                                            productPrice = Double.parseDouble((String) priceObject);
                                        } catch (NumberFormatException e) { /* default to 0.0 */ }
                                    } else if (priceObject instanceof Number) {
                                        productPrice = ((Number) priceObject).doubleValue();
                                    }
                                    myCartModel.setProductPrice(productPrice);


                                    // --- Safely handle totalPrice ---
                                    Object totalPriceObject = doc.get("totalPrice");
                                    int totalPrice = 0;
                                    if (totalPriceObject instanceof String) {
                                        try {
                                            totalPrice = (int) Double.parseDouble((String) totalPriceObject);
                                        } catch (NumberFormatException e) { /* default to 0 */ }
                                    } else if (totalPriceObject instanceof Number) {
                                        totalPrice = ((Number) totalPriceObject).intValue();
                                    }
                                    myCartModel.setTotalPrice(totalPrice);

                                    cartModelList.add(myCartModel);
                                }
                                
                                // Notify adapter AFTER the loop is complete for efficiency
                                cartAdapter.notifyDataSetChanged();
                                calculateTotalAmount(cartModelList);
                            }
                        } else {
                            // Handle the error, e.g., show a toast or log it
                            showEmptyCart();
                        }
                    }
                });

        buyNowBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CartActivity.this, AddressActivity.class);
                intent.putExtra("checkout_type", "cart");
                intent.putExtra("totalAmount", totalAmount);
                intent.putExtra("cartItems", (Serializable) cartModelList);
                intent.putExtra("FROM_CHECKOUT", true);
                startActivity(intent);
            }
        });
    }

    public void calculateTotalAmount(List<MyCartModel> cartModelList) {
        totalAmount = 0.0;
        for (MyCartModel myCartModel : cartModelList) {
            totalAmount += myCartModel.getTotalPrice();
        }
        overAllAmount.setText("Total Price : ₹" + totalAmount);

        if (totalAmount == 0.0) {
            showEmptyCart();
        }
    }

    private void showEmptyCart() {
        recyclerView.setVisibility(View.GONE);
        buyNowBtn.setVisibility(View.GONE);
        overAllAmount.setVisibility(View.GONE);
        emptyCartView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onTotalAmountChanged(double totalAmount) {
        this.totalAmount = totalAmount;
        overAllAmount.setText("Total Price : ₹" + totalAmount);
    }
}
