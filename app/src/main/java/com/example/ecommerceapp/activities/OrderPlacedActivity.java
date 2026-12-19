package com.example.ecommerceapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.ecommerceapp.R;

public class OrderPlacedActivity extends AppCompatActivity {

    private Button doneBtn;
    private CardView successIconCard;
    private TextView congratsText, orderSuccessSubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_placed);

        doneBtn = findViewById(R.id.done_button);
        successIconCard = findViewById(R.id.success_icon_card);
        congratsText = findViewById(R.id.title);
        orderSuccessSubtitle = findViewById(R.id.subtitle);

        doneBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OrderPlacedActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        startAnimations();
    }

    private void startAnimations() {
        successIconCard.animate().alpha(1f).setDuration(500).setStartDelay(200).start();
        congratsText.animate().alpha(1f).setDuration(500).setStartDelay(400).start();
        orderSuccessSubtitle.animate().alpha(1f).setDuration(500).setStartDelay(600).start();
    }
}
