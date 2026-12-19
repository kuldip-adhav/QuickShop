package com.example.ecommerceapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerceapp.R;
import com.example.ecommerceapp.adapters.WishlistAdapter;
import com.example.ecommerceapp.models.WishlistModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class WishlistActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private WishlistAdapter wishlistAdapter;
    private List<WishlistModel> wishlistModelList;
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private TextView noItemsText;
    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);
        toolbar = findViewById(R.id.wishlist_toolbar);
        toolbar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               Intent intent = new Intent(WishlistActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        Toolbar toolbar = findViewById(R.id.wishlist_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.wishlist_recycler);
        noItemsText = findViewById(R.id.no_items_text);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        wishlistModelList = new ArrayList<>();
        wishlistAdapter = new WishlistAdapter(this, wishlistModelList);
        recyclerView.setAdapter(wishlistAdapter);

        if (auth.getCurrentUser() != null) {
            firestore.collection("Wishlist").document(auth.getCurrentUser().getUid()).collection("UserWishlist")
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            if (task.getResult().isEmpty()) {
                                showEmptyWishlist();
                            } else {
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    WishlistModel wishlistModel = document.toObject(WishlistModel.class);
                                    wishlistModelList.add(wishlistModel);
                                }
                                wishlistAdapter.notifyDataSetChanged();
                                updateEmptyState();
                            }
                        }
                    });
        }
    }

    public void updateEmptyState() {
        if (wishlistModelList.isEmpty()) {
            showEmptyWishlist();
        } else {
            noItemsText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showEmptyWishlist() {
        noItemsText.setText("Your wishlist is empty ❤️");
        noItemsText.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
    }
}
