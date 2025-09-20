package com.track.kwick_tracking_app;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
public class AdminActivity extends AppCompatActivity {
    ConstraintLayout btnSupplier, btnTransporter, btnScanRFID, ebuiltycard;
    ArrayList<Company> transporterList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_truck);

        btnTransporter = findViewById(R.id.btn_t_porter_card);
        btnSupplier = findViewById(R.id.btnSupplier);
        btnScanRFID = findViewById(R.id.btn_scan_rf_card);
        ebuiltycard = findViewById(R.id.ebuiltycard);

        btnScanRFID.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, Bar.class);
            startActivity(intent);
        });
        ebuiltycard.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, ListQrActivity.class);
            startActivity(intent);
        });
        btnTransporter.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, TransporterActivityNew.class);
            intent.putExtra("transporterList", transporterList);
            startActivity(intent);
        });
        btnSupplier.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, ListCompaniesActivity.class);
            startActivity(intent);
        });
        fetchCompanies();
    }
    private void fetchCompanies() {
        transporterList = new ArrayList<>();

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("companies");
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                transporterList.clear();
                for (DataSnapshot companySnapshot : snapshot.getChildren()) {
                    Company company = companySnapshot.getValue(Company.class);
                    if (company != null && "transporter".equalsIgnoreCase(company.getType())) {
                        transporterList.add(company);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}
