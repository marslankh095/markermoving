package com.track.kwick_tracking_app;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TransporterActivityNew extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CompanyAdapterNew adp_new; // Updated adapter name
    private ArrayList<Company> transporterList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transporter_new);

        recyclerView = findViewById(R.id.recycler_view_transporters_new);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        transporterList = (ArrayList<Company>) getIntent().getSerializableExtra("transporterList");

        if (transporterList != null) {
            adp_new = new CompanyAdapterNew(this, transporterList);
            recyclerView.setAdapter(adp_new);
        }
    }
}
