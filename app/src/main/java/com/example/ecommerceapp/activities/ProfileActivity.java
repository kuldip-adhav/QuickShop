package com.example.ecommerceapp.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.ecommerceapp.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private static final int PICK_IMAGE_REQUEST = 1;
    // Updated SharedPreferences file name
    private static final String USER_DATA_PREFS = "USER_DATA";

    // Keys are now generated dynamically, so static keys are removed.

    private CircleImageView profileImg;
    private TextInputEditText profileName, profilePhone, profileAddress;
    private TextInputLayout profileNameLayout, profilePhoneLayout, profileAddressLayout;
    private TextView profileEmail;
    private Button updateProfileBtn;
    private LinearLayout editImageOptions;
    private TextView textPickGallery, textRemoveImage;


    private FirebaseAuth auth;
    private Uri imageUri;

    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.profile_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login to view your profile", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
            return;
        }

        profileImg = findViewById(R.id.profile_img);
        profileName = findViewById(R.id.profile_name);
        profilePhone = findViewById(R.id.profile_phone);
        profileAddress = findViewById(R.id.profile_address);
        profileNameLayout = findViewById(R.id.profile_name_layout);
        profilePhoneLayout = findViewById(R.id.profile_phone_layout);
        profileAddressLayout = findViewById(R.id.profile_address_layout);
        profileEmail = findViewById(R.id.profile_email);
        updateProfileBtn = findViewById(R.id.update_profile_btn);
        editImageOptions = findViewById(R.id.edit_image_options);
        textPickGallery = findViewById(R.id.text_pick_gallery);
        textRemoveImage = findViewById(R.id.text_remove_image);

        loadUserProfile();
        setEditMode(false);

        updateProfileBtn.setOnClickListener(v -> {
            if (isEditMode) {
                saveUserProfile();
            } else {
                setEditMode(true);
            }
        });

        textPickGallery.setOnClickListener(v -> openFileChooser());

        textRemoveImage.setOnClickListener(v -> {
            imageUri = null;
            profileImg.setImageResource(R.drawable.ic_profile);
        });
    }

    private void setEditMode(boolean enabled) {
        profileNameLayout.setEnabled(enabled);
        profilePhoneLayout.setEnabled(enabled);
        profileAddressLayout.setEnabled(enabled);
        editImageOptions.setVisibility(enabled ? View.VISIBLE : View.GONE);
        isEditMode = enabled;

        updateProfileBtn.setText(enabled ? "Save Profile" : "Edit Profile");
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            Glide.with(this).load(imageUri).into(profileImg);
        }
    }

    private void loadUserProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        profileEmail.setText(user.getEmail());
        String uid = user.getUid();

        SharedPreferences sharedPreferences = getSharedPreferences(USER_DATA_PREFS, Context.MODE_PRIVATE);
        profileName.setText(sharedPreferences.getString(uid + "_name", ""));
        profilePhone.setText(sharedPreferences.getString(uid + "_phone", ""));
        profileAddress.setText(sharedPreferences.getString(uid + "_address", ""));

        String imageUriString = sharedPreferences.getString(uid + "_image_uri", null);
        if (imageUriString != null) {
            imageUri = Uri.parse(imageUriString);
            Glide.with(this).load(imageUri).into(profileImg);
        } else {
            profileImg.setImageResource(R.drawable.ic_profile);
        }
    }

    /**
     * Correct SharedPreferences Saving Code
     */
    private void saveUserProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "You need to be logged in to save your profile.", Toast.LENGTH_SHORT).show();
            return;
        }

        profileNameLayout.setError(null);
        profilePhoneLayout.setError(null);
        profileAddressLayout.setError(null);

        String name = profileName.getText().toString().trim();
        String phone = profilePhone.getText().toString().trim();
        String address = profileAddress.getText().toString().trim();

        boolean hasError = false;
        if (name.isEmpty()) {
            profileNameLayout.setError("Name cannot be empty");
            hasError = true;
        }
        if (phone.isEmpty()) {
            profilePhoneLayout.setError("Phone number cannot be empty");
            hasError = true;
        }
        if (address.isEmpty()) {
            profileAddressLayout.setError("Address cannot be empty");
            hasError = true;
        }

        if(hasError) {
            return;
        }

        String uid = user.getUid();
        SharedPreferences.Editor editor = getSharedPreferences(USER_DATA_PREFS, Context.MODE_PRIVATE).edit();

        // Save data with UID-specific keys
        editor.putString(uid + "_name", name);
        editor.putString(uid + "_phone", phone);
        editor.putString(uid + "_address", address);

        if (imageUri != null) {
            editor.putString(uid + "_image_uri", imageUri.toString());
        } else {
            editor.remove(uid + "_image_uri");
        }

        editor.apply();

        Toast.makeText(this, "Profile Saved Successfully", Toast.LENGTH_SHORT).show();
        setEditMode(false);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
