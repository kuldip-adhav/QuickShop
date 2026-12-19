package com.example.ecommerceapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.BuyNowSession;
import com.example.ecommerceapp.models.NewProductsModel;
import com.example.ecommerceapp.models.PopularProductsModel;
import com.example.ecommerceapp.models.ShowAllModel;
import com.example.ecommerceapp.models.WishlistModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

public class DetailedActivity extends AppCompatActivity {

    private static final String TAG = "DetailedActivity";
    ImageView detailedImg, wishlistIcon;
    TextView rating,name,description,price,quantity;
    Button addtocart,buynow;
    ImageView addItems,removeItems;

    Toolbar toolbar;

    int totalQuantity = 1;
    int totalPrice = 0;

    NewProductsModel newProductsModel= null ;
    PopularProductsModel popularProductsModel= null ;
    ShowAllModel showAllModel= null;
    WishlistModel wishlistModel = null;

    FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detailed);

        toolbar = findViewById(R.id.detailed_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        final Object obj = getIntent().getSerializableExtra("detailed");
        final String source = getIntent().getStringExtra("source");

        if (obj instanceof NewProductsModel){
            newProductsModel = (NewProductsModel) obj;
        } else if (obj instanceof PopularProductsModel){
            popularProductsModel = (PopularProductsModel) obj;
        }  else if (obj instanceof ShowAllModel){
            showAllModel = (ShowAllModel) obj;
        } else if (obj instanceof WishlistModel) {
            wishlistModel = (WishlistModel) obj;
        }

        detailedImg = findViewById(R.id.detailed_img);
        wishlistIcon = findViewById(R.id.wishlist_icon_detail);
        quantity = findViewById(R.id.quantity);
        rating = findViewById(R.id.rating);
        name = findViewById(R.id.detailed_name);
        description = findViewById(R.id.detailed_desc);
        price = findViewById(R.id.detailed_price);
        addtocart = findViewById(R.id.add_to_cart);
        buynow = findViewById(R.id.buy_now);
        addItems = findViewById(R.id.add_item);
        removeItems = findViewById(R.id.remove_item);

        if (newProductsModel != null) {
            setupProductDetails(newProductsModel.getImg_url(), newProductsModel.getName(), newProductsModel.getRating(), newProductsModel.getDescription(), newProductsModel.getPrice());
            totalPrice = newProductsModel.getPrice() * totalQuantity;
            updateWishlistIcon(newProductsModel.getProductId());
        } else if (popularProductsModel != null) {
            setupProductDetails(popularProductsModel.getImg_url(), popularProductsModel.getName(), popularProductsModel.getRating(), popularProductsModel.getDescription(), popularProductsModel.getPrice());
            totalPrice = popularProductsModel.getPrice() * totalQuantity;
            updateWishlistIcon(popularProductsModel.getProductId());
        } else if (showAllModel != null) {
            setupProductDetails(showAllModel.getImg_url(), showAllModel.getName(), showAllModel.getRating(), showAllModel.getDescription(), showAllModel.getPrice());
            totalPrice = showAllModel.getPrice() * totalQuantity;
            updateWishlistIcon(showAllModel.getProductId());
        } else if (wishlistModel != null) {
            setupProductDetails(wishlistModel.getProductImage(), wishlistModel.getProductName(), "", "", wishlistModel.getProductPrice());
            totalPrice = wishlistModel.getProductPrice() * totalQuantity;
            updateWishlistIcon(wishlistModel.getProductId());
        }

        wishlistIcon.setOnClickListener(v -> {
            if (auth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login to use wishlist", Toast.LENGTH_SHORT).show();
                return;
            }
            toggleWishlist();
        });

        buynow.setOnClickListener(v -> {
            String productId = getProductId();
            String productName = name.getText().toString();
            String productImage = getProductImage();
            int productPrice = 0;
            try {
                productPrice = Integer.parseInt(price.getText().toString());
            } catch (NumberFormatException e) {
                Log.e("BUY_NOW_DEBUG", "Could not parse price for Buy Now", e);
                Toast.makeText(this, "Error: Invalid product data", Toast.LENGTH_SHORT).show();
                return;
            }

            if (productId.isEmpty() || productName.isEmpty() || productPrice <= 0) {
                Toast.makeText(this, "Error: Incomplete product data", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d("BUY_NOW_DEBUG", "productId=" + productId + ", productPrice=" + productPrice + ", selectedQuantity=" + totalQuantity);
            int finalAmount = productPrice * totalQuantity;
            Log.d("BUY_NOW_DEBUG", "calculatedTotal=" + finalAmount);

            BuyNowSession.getInstance().setDirectBuyProduct(productId, productName, productImage, productPrice, totalQuantity);

            Intent intent = new Intent(DetailedActivity.this, AddressActivity.class);
            intent.putExtra("BUY_TYPE", "DIRECT");
            intent.putExtra("FROM_CHECKOUT", true);
            startActivity(intent);
        });

        addtocart.setOnClickListener(v -> addtoCard());

        addItems.setOnClickListener(v -> {
            if (totalQuantity < 10) {
                totalQuantity++;
                quantity.setText(String.valueOf(totalQuantity));
                updateTotalPrice();
            }
        });

        removeItems.setOnClickListener(v -> {
            if (totalQuantity > 1) {
                totalQuantity--;
                quantity.setText(String.valueOf(totalQuantity));
                updateTotalPrice();
            }
        });
    }

    private void setupProductDetails(String imgUrl, String nameStr, String ratingStr, String descStr, int priceInt) {
        Glide.with(getApplicationContext()).load(imgUrl).into(detailedImg);
        name.setText(nameStr);
        rating.setText(ratingStr);
        description.setText(descStr);
        price.setText(String.valueOf(priceInt));
    }

    private void updateTotalPrice() {
        if (newProductsModel != null) {
            totalPrice = newProductsModel.getPrice() * totalQuantity;
        } else if (popularProductsModel != null) {
            totalPrice = popularProductsModel.getPrice() * totalQuantity;
        } else if (showAllModel != null) {
            totalPrice = showAllModel.getPrice() * totalQuantity;
        } else if (wishlistModel != null) {
            totalPrice = wishlistModel.getProductPrice() * totalQuantity;
        }
    }

    private void updateWishlistIcon(String productId) {
        if (auth.getCurrentUser() == null || productId == null || productId.isEmpty()) return;
        firestore.collection("Wishlist").document(auth.getCurrentUser().getUid()).collection("UserWishlist").document(productId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        wishlistIcon.setImageResource(R.drawable.ic_favorite_filled_24);
                    } else {
                        wishlistIcon.setImageResource(R.drawable.ic_favorite_outline_24);
                    }
                });
    }

    private void toggleWishlist() {
        String userId = auth.getCurrentUser().getUid();
        String productId = getProductId();

        if (productId.isEmpty()) {
            Toast.makeText(this, "Product data missing", Toast.LENGTH_SHORT).show();
            return;
        }

        firestore.collection("Wishlist").document(userId).collection("UserWishlist").document(productId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().exists()) {
                            // Remove from wishlist
                            firestore.collection("Wishlist").document(userId).collection("UserWishlist").document(productId).delete()
                                    .addOnSuccessListener(aVoid -> {
                                        wishlistIcon.setImageResource(R.drawable.ic_favorite_outline_24);
                                        Log.d(TAG, "Removed from wishlist: " + productId);
                                    })
                                    .addOnFailureListener(e -> Log.e(TAG, "Failed to remove from wishlist", e));
                        } else {
                            // Add to wishlist
                            WishlistModel wishlistItem = createWishlistModel();
                            if (wishlistItem != null) {
                                firestore.collection("Wishlist").document(userId).collection("UserWishlist").document(productId).set(wishlistItem)
                                        .addOnSuccessListener(aVoid -> {
                                            wishlistIcon.setImageResource(R.drawable.ic_favorite_filled_24);
                                            Log.d(TAG, "Added to wishlist: " + productId);
                                        })
                                        .addOnFailureListener(e -> Log.e(TAG, "Failed to add to wishlist", e));
                            }
                        }
                    }
                });
    }

    private String getProductId() {
        if (newProductsModel != null) return newProductsModel.getProductId();
        if (popularProductsModel != null) return popularProductsModel.getProductId();
        if (showAllModel != null) return showAllModel.getProductId();
        if (wishlistModel != null) return wishlistModel.getProductId();
        return "";
    }

    private WishlistModel createWishlistModel() {
        String productId = getProductId();
        String productName = name.getText().toString();
        String productImage = getProductImage();
        int productPrice = 0;
        try {
            productPrice = Integer.parseInt(price.getText().toString());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Could not parse price for wishlist item", e);
        }

        if (productId.isEmpty()) return null;

        return new WishlistModel(productId, productName, productImage, productPrice, new Timestamp(new Date()));
    }

    private String getProductImage() {
        if (newProductsModel != null) return newProductsModel.getImg_url();
        if (popularProductsModel != null) return popularProductsModel.getImg_url();
        if (showAllModel != null) return showAllModel.getImg_url();
        if (wishlistModel != null) return wishlistModel.getProductImage();
        return "";
    }

    private void addtoCard() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(DetailedActivity.this, "Please login to add items to your cart", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        String productId = getProductId();

        if (productId.isEmpty()) {
            Toast.makeText(DetailedActivity.this, "Product data is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        firestore.collection("AddToCart").document(userId).collection("User")
                .whereEqualTo("productId", productId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            addNewItemToCart(userId, productId);
                        } else {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                updateCartItemQuantity(document);
                            }
                        }
                    } else {
                        Log.e("ADD_TO_CART", "Error checking for existing item", task.getException());
                        Toast.makeText(DetailedActivity.this, "Failed to add to cart", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void addNewItemToCart(String userId, String productId) {
        String saveCurrentTime, saveCurrentDate;
        Calendar calForDate = Calendar.getInstance();
        SimpleDateFormat currentDate = new SimpleDateFormat("MM dd, yyyy");
        saveCurrentDate = currentDate.format(calForDate.getTime());
        SimpleDateFormat currentTime = new SimpleDateFormat("HH:mm:ss a");
        saveCurrentTime = currentTime.format(calForDate.getTime());

        final HashMap<String, Object> cartMap = new HashMap<>();
        cartMap.put("productId", productId);
        cartMap.put("productName", name.getText().toString());
        cartMap.put("productPrice", price.getText().toString());
        cartMap.put("currentTime", saveCurrentTime);
        cartMap.put("currentDate", saveCurrentDate);
        cartMap.put("totalQuantity", String.valueOf(totalQuantity));
        cartMap.put("totalPrice", totalPrice);
        cartMap.put("productImage", getProductImage());

        firestore.collection("AddToCart").document(userId)
                .collection("User").add(cartMap)
                .addOnCompleteListener(task -> {
                    Toast.makeText(DetailedActivity.this, "Added to Cart", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void updateCartItemQuantity(QueryDocumentSnapshot document) {
        int currentQuantity = Integer.parseInt(document.getString("totalQuantity"));
        int newQuantity = currentQuantity + totalQuantity;
        int newTotalPrice = Integer.parseInt(price.getText().toString()) * newQuantity;

        document.getReference().update("totalQuantity", String.valueOf(newQuantity), "totalPrice", newTotalPrice)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(DetailedActivity.this, "Added to Cart", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }
}
