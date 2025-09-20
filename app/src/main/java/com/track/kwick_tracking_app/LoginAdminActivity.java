package com.track.kwick_tracking_app;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginAdminActivity extends AppCompatActivity {
    private EditText etEmail;    //   android:layout_margin="9dp"
    private LinearLayout btnLogin;
    private static final String TAG = "E-Bilty";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_truck);

        etEmail = findViewById(R.id.etEmail);
        btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            checkUserRole(email);
        });
    }

    private void checkUserRole(String email) {
        if (email.equals("admin@gmail.com")) {
            Log.d(TAG, "Admin Logged In");
            Toast.makeText(LoginAdminActivity.this, "Admin Logged In", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginAdminActivity.this, AdminActivity.class);
            intent.putExtra("loggedInUseradmin", email);
            startActivity(intent);
        } else if (email.equals("sup@gmail.com")) {
            Log.d(TAG, "Supplier Logged In");
            Toast.makeText(LoginAdminActivity.this, "Supplier Logged In", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginAdminActivity.this, SupplierActivity.class);
            intent.putExtra("loggedInUser", email);
            startActivity(intent);
        } else if (email.equals("tra@gmail.com")) {
            Log.d(TAG, "Transporter Logged In");
            Toast.makeText(LoginAdminActivity.this, "Transporter Logged In", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginAdminActivity.this, TransporterActivity.class);
            intent.putExtra("loggedInUser", email);
            startActivity(intent);
        } else if (email.equals("im@gmail.com")) {
            Log.d(TAG, "Importer Logged In");
            Toast.makeText(LoginAdminActivity.this, "Importer Logged In", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginAdminActivity.this, ImporterActivity.class);
            intent.putExtra("loggedInUser", email);
            startActivity(intent);
        } else {
            Log.d(TAG, "Invalid User");
            Toast.makeText(LoginAdminActivity.this, "Invalid User", Toast.LENGTH_SHORT).show();
        }
    }
}
