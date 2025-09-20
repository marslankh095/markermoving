package com.track.kwick_tracking_app;

import android.content.Intent;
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
public class ListQrActivity extends AppCompatActivity {
    private static final String TAG = "QRCodes_list";
    private DatabaseReference dbRef;
    private ListView listView;
    private ArrayList<String> qrCodeList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_qr_list);

        listView = findViewById(R.id.listView);
        qrCodeList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, qrCodeList);
        listView.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference("eBilty");
        fetchAllQRCodes();

        // 🔥 Set Item Click Listener for ListView
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedQrCode = qrCodeList.get(position);
                Log.d(TAG, "Selected QR Code: " + selectedQrCode);

                // Open QRCodeDetailsActivity and pass selected QR code
                Intent intent = new Intent(ListQrActivity.this, QRCodeDetailsActivity.class);
                intent.putExtra("qrCode", selectedQrCode);
                startActivity(intent);
            }
        });
    }

    private void fetchAllQRCodes() {
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                qrCodeList.clear();
                for (DataSnapshot ebiltySnapshot : snapshot.getChildren()) {
                    String qrCode = ebiltySnapshot.child("QRCode").getValue(String.class);
                    if (qrCode != null) {
                        qrCodeList.add(qrCode);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching QR codes", error.toException());
                Toast.makeText(ListQrActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
