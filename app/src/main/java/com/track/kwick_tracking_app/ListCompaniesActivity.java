package com.track.kwick_tracking_app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
public class ListCompaniesActivity extends AppCompatActivity {
    private static final String TAG = "Companies_list"; // Log tag for debugging
    private DatabaseReference dbRef;
    private ListView listView;
    private ArrayList<String> businessNamesList;
    private ArrayAdapter<String> adapter;
    private Map<String, Map<String, String>> companyDetailsMap; // Store company details

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_companies_list);

        listView = findViewById(R.id.listViewcompanies);
        businessNamesList = new ArrayList<>();
        companyDetailsMap = new HashMap<>(); // Store details for quick access
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, businessNamesList);
        listView.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference("companies");
        fetchCompanyBusinessNames();

        // 🔥 Set Item Click Listener to show company details in a dialog
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedBusinessName = businessNamesList.get(position);
                Log.d(TAG, "Selected Company: " + selectedBusinessName);

                if (companyDetailsMap.containsKey(selectedBusinessName)) {
                    showCompanyDetailsDialog(selectedBusinessName, companyDetailsMap.get(selectedBusinessName));
                } else {
                    Toast.makeText(ListCompaniesActivity.this, "Details not found", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    // EBUITYID_ noformat   suppliername only
    private void fetchCompanyBusinessNames() {
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                businessNamesList.clear();
                companyDetailsMap.clear(); // Clear previous data

                for (DataSnapshot companySnapshot : snapshot.getChildren()) {
                    // Skip 'admin' node
                    if (!companySnapshot.getKey().equalsIgnoreCase("admin")) {
                        String businessName = companySnapshot.child("BusinessName").getValue(String.class);
                        if (businessName != null) {
                            businessNamesList.add(businessName);

                            // Store all details of this company
                            Map<String, String> details = new HashMap<>();
                            for (DataSnapshot detailSnapshot : companySnapshot.getChildren()) {
                                Object value = detailSnapshot.getValue();
                                if (value instanceof String) {
                                    // If it's a String, add it to the map
                                    details.put(detailSnapshot.getKey(), (String) value);
                                } else {
                                    // If it's a HashMap or another object, convert to JSON-like string
                                    details.put(detailSnapshot.getKey(), value.toString());
                                }
                            }
                            companyDetailsMap.put(businessName, details);
                        }
                    }
                }
                adapter.notifyDataSetChanged(); // Update UI
                Log.d(TAG, "Fetched Companies: " + businessNamesList.toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching Companies", error.toException());
                Toast.makeText(ListCompaniesActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
            }
        });
    }


    // 🔥 Show company details inside a dialog
    private void showCompanyDetailsDialog(String businessName, Map<String, String> details) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(businessName);

        // Build the company details string
        StringBuilder detailsText = new StringBuilder();
        for (Map.Entry<String, String> entry : details.entrySet()) {
            detailsText.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        builder.setMessage(detailsText.toString());

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
        Log.d(TAG, "Displayed details for: " + businessName);
    }
}
