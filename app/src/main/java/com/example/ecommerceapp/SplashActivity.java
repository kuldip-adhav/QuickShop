package com.example.ecommerceapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommerceapp.activities.LoginActivity;
import com.example.ecommerceapp.activities.MainActivity;
import com.example.ecommerceapp.activities.OnBoardingActivity;
import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("onBoardingScreen", MODE_PRIVATE);
        boolean isFirstTime = prefs.getBoolean("firstTime", true);
        Log.d("SPLASH_DEBUG", "isFirstTime = " + isFirstTime);
        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (isFirstTime) {
            startActivity(new Intent(SplashActivity.this, OnBoardingActivity.class));
        } else {
            if (auth.getCurrentUser() != null) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
        }

        finish();
    }
}