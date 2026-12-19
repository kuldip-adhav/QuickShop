package com.example.ecommerceapp.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.ecommerceapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class HelpSupportActivity extends AppCompatActivity {

    // FAQ Views
    private LinearLayout faqCancelOrderLayout, faqTrackOrderLayout, faqRefundPolicyLayout, faqPaymentIssuesLayout;
    private TextView faqCancelOrderAnswer, faqTrackOrderAnswer, faqRefundPolicyAnswer, faqPaymentIssuesAnswer;

    // Contact Buttons
    private MaterialButton emailSupportBtn, callSupportBtn, whatsappSupportBtn;

    // Support Ticket Form
    private Spinner issueTypeSpinner;
    private EditText messageEditText;
    private MaterialButton submitTicketBtn;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Submitting ticket...");
        progressDialog.setCancelable(false);

        // Initialize Views
        initFaqViews();
        initContactButtons();
        initTicketForm();

        setupFaqToggle();
        setupContactClickListeners();
        setupTicketSubmission();
    }

    private void initFaqViews() {
        faqCancelOrderLayout = findViewById(R.id.faq_cancel_order_layout);
        faqTrackOrderLayout = findViewById(R.id.faq_track_order_layout);
        faqRefundPolicyLayout = findViewById(R.id.faq_refund_policy_layout);
        faqPaymentIssuesLayout = findViewById(R.id.faq_payment_issues_layout);

        faqCancelOrderAnswer = findViewById(R.id.faq_cancel_order_answer);
        faqTrackOrderAnswer = findViewById(R.id.faq_track_order_answer);
        faqRefundPolicyAnswer = findViewById(R.id.faq_refund_policy_answer);
        faqPaymentIssuesAnswer = findViewById(R.id.faq_payment_issues_answer);
    }

    private void initContactButtons() {
        emailSupportBtn = findViewById(R.id.email_support_btn);
        callSupportBtn = findViewById(R.id.call_support_btn);
        whatsappSupportBtn = findViewById(R.id.whatsapp_support_btn);
    }

    private void initTicketForm() {
        issueTypeSpinner = findViewById(R.id.issue_type_spinner);
        messageEditText = findViewById(R.id.message_edit_text);
        submitTicketBtn = findViewById(R.id.submit_ticket_btn);

        // Setup Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.issue_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        issueTypeSpinner.setAdapter(adapter);
    }

    private void setupFaqToggle() {
        setToggleListener(faqCancelOrderLayout, faqCancelOrderAnswer);
        setToggleListener(faqTrackOrderLayout, faqTrackOrderAnswer);
        setToggleListener(faqRefundPolicyLayout, faqRefundPolicyAnswer);
        setToggleListener(faqPaymentIssuesLayout, faqPaymentIssuesAnswer);
    }

    private void setToggleListener(View questionLayout, final TextView answerView) {
        questionLayout.setOnClickListener(v -> {
            if (answerView.getVisibility() == View.VISIBLE) {
                answerView.setVisibility(View.GONE);
            } else {
                answerView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupContactClickListeners() {
        emailSupportBtn.setOnClickListener(v -> openEmailIntent());
        callSupportBtn.setOnClickListener(v -> openDialerIntent());
        whatsappSupportBtn.setOnClickListener(v -> openWhatsAppIntent());
    }

    private void openEmailIntent() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:support@ecommerceapp.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Support Request");
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void openDialerIntent() {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:+1234567890"));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "No dialer app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void openWhatsAppIntent() {
        String phoneNumber = "+1234567890";
        String url = "https://api.whatsapp.com/send?phone=" + phoneNumber;
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupTicketSubmission() {
        submitTicketBtn.setOnClickListener(v -> {
            FirebaseUser currentUser = firebaseAuth.getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "You must be logged in to submit a ticket", Toast.LENGTH_SHORT).show();
                return;
            }

            String issueType = issueTypeSpinner.getSelectedItem().toString();
            String message = messageEditText.getText().toString().trim();

            if (TextUtils.isEmpty(message)) {
                messageEditText.setError("Message cannot be empty");
                return;
            }

            saveTicketToFirestore(currentUser, issueType, message);
        });
    }

    private void saveTicketToFirestore(FirebaseUser user, String issueType, String message) {
        progressDialog.show();

        Map<String, Object> ticket = new HashMap<>();
        ticket.put("userId", user.getUid());
        ticket.put("userEmail", user.getEmail());
        ticket.put("issueType", issueType);
        ticket.put("message", message);
        ticket.put("status", "Open");
        ticket.put("timestamp", com.google.firebase.Timestamp.now());

        firestore.collection("supportTickets")
                .add(ticket)
                .addOnSuccessListener(documentReference -> {
                    progressDialog.dismiss();
                    Toast.makeText(HelpSupportActivity.this, "Support ticket submitted successfully", Toast.LENGTH_LONG).show();
                    clearForm();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(HelpSupportActivity.this, "Failed to submit ticket: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void clearForm() {
        issueTypeSpinner.setSelection(0);
        messageEditText.setText("");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
