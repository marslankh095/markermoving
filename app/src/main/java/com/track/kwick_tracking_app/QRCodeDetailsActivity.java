package com.track.kwick_tracking_app;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
public class QRCodeDetailsActivity extends AppCompatActivity {
    private boolean isVehicleDetailsVisible = false;
    private static final String TAG = "QRCodeDetails"; // Log tag for debugging
    private DatabaseReference dbRef;
    private String qrCode;
    private TextView supplierIDText, businessNameText, businessAddressText, cnicText, emailText, ntnText, phoneText, strnText, typeText,eb_text_main;
    private ImageView dropdownIcon , dropdownIconRecipient ,dropdownIconVehicle;
    private View detailsContainer , recipientDetailsContainer,vehicleDetailsContainer;
    private boolean isDetailsVisible = false; // Flag to track dropdown visibility
    private boolean isDetailsVisibleRecipient = false; // Flag to track dropdown visibility

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_code_details);

        // Initialize UI elements
        supplierIDText = findViewById(R.id.supplier_id_text);
        businessNameText = findViewById(R.id.business_name_text);
        businessAddressText = findViewById(R.id.business_address_text);
        cnicText = findViewById(R.id.cnic_text);
        emailText = findViewById(R.id.email_text);
        ntnText = findViewById(R.id.ntn_text);
        phoneText = findViewById(R.id.phone_text);
        strnText = findViewById(R.id.strn_text);
        //eb_text_main
        eb_text_main = findViewById(R.id.evtvnew);
        typeText = findViewById(R.id.type_text);
        dropdownIcon = findViewById(R.id.dropdown_icon_1);
        detailsContainer = findViewById(R.id.details_container);

        // Initialize UI elements for Recipient (Updated Names)
        dropdownIconRecipient = findViewById(R.id.dropdown_icon_recipient);
        recipientDetailsContainer = findViewById(R.id.details_container_recipient);
        // Get QR code from intent (from the clicked QR)
        qrCode = getIntent().getStringExtra("qrCode");

      //  eb_text_main.setText("E-bilty no :  " + qrCode);
        // Log received QR Code for debugging
        Log.d(TAG, "Received QR Code: " + qrCode);
        // Initialize Firebase reference
        dbRef = FirebaseDatabase.getInstance().getReference();
        // Fetch SupplierID using the specific QR Code that was clicked
        fetchSupplierDetails();
        // Initialize UI elements for Vehicle Details
        dropdownIconVehicle = findViewById(R.id.dropdown_icon_vehicle);
        vehicleDetailsContainer = findViewById(R.id.details_container_vehicle);
        // Set click listener for Vehicle dropdown
        dropdownIconVehicle.setOnClickListener(v -> toggleVehicleDetails());
        // Set click listener for dropdown
        dropdownIcon.setOnClickListener(v -> toggleDetailsVisibility());
        dropdownIconRecipient.setOnClickListener(v -> tog2());

        fetchVehicleDetailsByQRCode();
        fetchAndLogDetails();

    }
    // Toggle visibility of details container
    private void toggleVehicleDetails() {
        if (isVehicleDetailsVisible) {
            vehicleDetailsContainer.setVisibility(View.GONE);
            dropdownIconVehicle.setImageResource(R.drawable.ic_dropdown_icon);
        } else {
            vehicleDetailsContainer.setVisibility(View.VISIBLE);
           // dropdownIconVehicle.setImageResource(R.drawable.ic_dropdown_icon_open);
        }
        isVehicleDetailsVisible = !isVehicleDetailsVisible;
    }

    private void fetchAndLogDetails() {
        if (qrCode == null || qrCode.isEmpty()) {
            Log.e(TAG, "No QR Code provided.");
            return;
        }

        dbRef.child("eBilty").orderByChild("QRCode").equalTo(qrCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot ebiltySnapshot : snapshot.getChildren()) {
                        DataSnapshot detailsSnapshot = ebiltySnapshot.child("Details");
                        if (detailsSnapshot.exists()) {
                            String destination = detailsSnapshot.child("DestinationAddress").getValue(String.class);
                            String goodsDescription = detailsSnapshot.child("GoodsDescription").getValue(String.class);
                            String origin = detailsSnapshot.child("OriginAddress").getValue(String.class);
                            int quantity = detailsSnapshot.child("Quantity").getValue(Integer.class);
                            int value = detailsSnapshot.child("Value").getValue(Integer.class);

                            String ManifestID = ebiltySnapshot.child("ManifestID").getValue(String.class);


                            eb_text_main.setText("E-bilty no :  " + ManifestID);
                            Log.d(TAG, "Details:");
                            Log.d(TAG, "Destination: " + destination);
                            Log.d(TAG, "Goods Description: " + goodsDescription);
                            Log.d(TAG, "Origin: " + origin);
                            Log.d(TAG, "Quantity: " + quantity);
                            Log.d(TAG, "Value: " + value);

                            // Display details in TextViews (if needed)
                            ((TextView) findViewById(R.id.goods_destination)).setText("Destination: " + (destination != null ? destination : "N/A"));
                            ((TextView) findViewById(R.id.goods_description)).setText("Goods Description: " + (goodsDescription != null ? goodsDescription : "N/A"));
                            ((TextView) findViewById(R.id.goods_origin)).setText("Origin: " + (origin != null ? origin : "N/A"));
                            ((TextView) findViewById(R.id.goods_quantity)).setText("Quantity: " + quantity);
                            ((TextView) findViewById(R.id.goods_value)).setText("Value: " + value);

                        } else {
                            Log.e(TAG, "No Details found for this QR Code.");
                        }
                        return; // Stop after fetching the first valid Details entry
                    }
                } else {
                    Log.e(TAG, "No matching eBilty found for QRCode: " + qrCode);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching Details", error.toException());
            }
        });
    }


//    private void fetchAndLogDetails() {
//        dbRef.child("eBilty").child("eBilty1").child("Details").addListenerForSingleValueEvent(new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot snapshot) {
//                if (snapshot.exists()) {
//                    String destination = snapshot.child("DestinationAddress").getValue(String.class);
//                    String goodsDescription = snapshot.child("GoodsDescription").getValue(String.class);
//                    String origin = snapshot.child("OriginAddress").getValue(String.class);
//                    int quantity = snapshot.child("Quantity").getValue(Integer.class);
//                    int value = snapshot.child("Value").getValue(Integer.class);
//
//                    Log.d(TAG, "Details:");
//                    Log.d(TAG, "Destination: " + destination);
//                    Log.d(TAG, "Goods Description: " + goodsDescription);
//                    Log.d(TAG, "Origin: " + origin);
//                    Log.d(TAG, "Quantity: " + quantity);
//                    Log.d(TAG, "Value: " + value);
//                } else {
//                    Log.e(TAG, "No Details found under eBilty1.");
//                }
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError error) {
//                Log.e(TAG, "Error fetching Details", error.toException());
//            }
//        });
//    }

    // Toggle Recipient Details (Updated to tog2)
    private void tog2() {
        if (isDetailsVisibleRecipient) {
            recipientDetailsContainer.setVisibility(View.GONE);
            dropdownIconRecipient.setImageResource(R.drawable.ic_dropdown_icon);
        } else {
            recipientDetailsContainer.setVisibility(View.VISIBLE);
            dropdownIcon.setImageResource(R.drawable.ic_dropdown_icon); // Set closed icon
        }
        isDetailsVisibleRecipient = !isDetailsVisibleRecipient;
    }
    private void toggleDetailsVisibility() {
        if (isDetailsVisible) {
            detailsContainer.setVisibility(View.GONE);
            dropdownIcon.setImageResource(R.drawable.ic_dropdown_icon); // Set closed icon
        } else {
            detailsContainer.setVisibility(View.VISIBLE);
        }
        isDetailsVisible = !isDetailsVisible;
    }
    // Fetch SupplierID from eBilty using the scanned QR Code and then fetch company details
    private void fetchSupplierDetails() {
        if (qrCode == null || qrCode.isEmpty()) {
            Log.e(TAG, "No QR Code provided.");
            Toast.makeText(this, "Invalid QR Code!", Toast.LENGTH_SHORT).show();
            return;
        }

        dbRef.child("eBilty").orderByChild("QRCode").equalTo(qrCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot ebiltySnapshot : snapshot.getChildren()) {
                        // Get SupplierID from the eBilty entry
                        String supplierID = ebiltySnapshot.child("SupplierID").getValue(String.class);
                        String recipientID = ebiltySnapshot.child("RecipientID").getValue(String.class);
                        //rec arslan
                        Log.d(TAG, "Fetched recipientID from recipientID: " + recipientID);
                        if (recipientID != null && !recipientID.isEmpty()) {
                            Log.d(TAG, "Fetched SupplierID from eBilty: " + recipientID);
                          //  supplierIDText.setText("Supplier ID: " + recipientID);
                            f2(recipientID);
                        }
                        //supp arslan
                        if (supplierID != null && !supplierID.isEmpty()) {
                            Log.d(TAG, "Fetched SupplierID from eBilty: " + supplierID);
                            // Set SupplierID in TextView
                            supplierIDText.setText("Supplier ID: " + supplierID);

                            // ✅ Pass the supplierID to fetchCompanyDetails()
                            fetchCompanyDetails(supplierID);
                        } else {
                            Log.e(TAG, "No SupplierID found for QR Code: " + qrCode);
                            Toast.makeText(QRCodeDetailsActivity.this, "No Supplier found for this QR Code!", Toast.LENGTH_SHORT).show();
                        }
                        return; // Stop after fetching the first valid SupplierID
                    }
                } else {
                    Log.d(TAG, "No matching eBilty found for QRCode: " + qrCode);
                    Toast.makeText(QRCodeDetailsActivity.this, "No details found for this QR Code!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching SupplierID", error.toException());
                Toast.makeText(QRCodeDetailsActivity.this, "Error loading SupplierID", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void f2(String recipientID) {
        if (recipientID == null || recipientID.isEmpty()) {
            Log.e(TAG, "RecipientID is null or empty, skipping recipient fetch");
            return;
        }

        dbRef.child("companies").child(recipientID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String businessName = snapshot.child("BusinessName").getValue(String.class);
                    String businessAddress = snapshot.child("BusinessAddress").getValue(String.class);
                    String cnic = snapshot.child("CNIC").getValue(String.class);
                    String email = snapshot.child("Email").getValue(String.class);
                    String ntn = snapshot.child("NTN").getValue(String.class);
                    String phoneNo = snapshot.child("PhoneNo").getValue(String.class);
                    String strn = snapshot.child("STRN").getValue(String.class);
                    String type = snapshot.child("Type").getValue(String.class);

                    ((TextView) findViewById(R.id.recipient_id)).setText("Recipient ID: " + recipientID);
                    ((TextView) findViewById(R.id.recipient_business_name)).setText("Business Name: " + (businessName != null ? businessName : "N/A"));
                    ((TextView) findViewById(R.id.recipient_business_address)).setText("Business Address: " + (businessAddress != null ? businessAddress : "N/A"));
                    ((TextView) findViewById(R.id.recipient_cnic)).setText("CNIC: " + (cnic != null ? cnic : "N/A"));
                    ((TextView) findViewById(R.id.recipient_email)).setText("Email: " + (email != null ? email : "N/A"));
                    ((TextView) findViewById(R.id.recipient_ntn)).setText("NTN: " + (ntn != null ? ntn : "N/A"));
                    ((TextView) findViewById(R.id.recipient_phone)).setText("Phone No: " + (phoneNo != null ? phoneNo : "N/A"));
                    ((TextView) findViewById(R.id.recipient_strn)).setText("STRN: " + (strn != null ? strn : "N/A"));
                    ((TextView) findViewById(R.id.recipient_type)).setText("Type: " + (type != null ? type : "N/A"));
                } else {
                    Log.e(TAG, "No recipient details found for RecipientID: " + recipientID);
                    Toast.makeText(QRCodeDetailsActivity.this, "No recipient details found!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching recipient details", error.toException());
                Toast.makeText(QRCodeDetailsActivity.this, "Error loading recipient details", Toast.LENGTH_SHORT).show();
            }
        });
    }


    //rfid
    private void fetchVehicleDetailsByQRCode() {
        if (qrCode == null || qrCode.isEmpty()) {
            Log.e(TAG, "QR Code is null or empty, skipping vehicle fetch");
            return;
        }

        dbRef.child("eBilty").orderByChild("QRCode").equalTo(qrCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot ebiltySnapshot : snapshot.getChildren()) {
                        String rfidTag = ebiltySnapshot.child("RFID_Tag").getValue(String.class);
                        String transporterID = ebiltySnapshot.child("TransporterID").getValue(String.class);

                        if (rfidTag != null && !rfidTag.isEmpty() && transporterID != null && !transporterID.isEmpty()) {
                            Log.d(TAG, "RFID Tag found: " + rfidTag);
                            Log.d(TAG, "Transporter ID found: " + transporterID);
                            fetchVehicleFromCompany(transporterID, rfidTag);
                        } else {
                            Log.e(TAG, "No RFID or TransporterID found for QR Code: " + qrCode);
                            Toast.makeText(QRCodeDetailsActivity.this, "No vehicle details found for this QR Code!", Toast.LENGTH_SHORT).show();
                        }
                        return; // Stop after finding the first matching entry
                    }
                } else {
                    Log.e(TAG, "No eBilty found for QR Code: " + qrCode);
                    Toast.makeText(QRCodeDetailsActivity.this, "No details found for this QR Code!", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching eBilty details", error.toException());
                Toast.makeText(QRCodeDetailsActivity.this, "Error loading eBilty details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchVehicleFromCompany(String transporterID, String rfidTag) {
        dbRef.child("companies").child(transporterID).child("vehicles").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot vehicleSnapshot : snapshot.getChildren()) {
                        String vehicleRFID = vehicleSnapshot.child("RFID_Tag").getValue(String.class);
                        if (rfidTag.equals(vehicleRFID)) {
                            String vehicleNo = vehicleSnapshot.child("VehicleNo").getValue(String.class);
                            String chassisNo = vehicleSnapshot.child("ChassisNo").getValue(String.class);
                            String driverName = vehicleSnapshot.child("DriverName").getValue(String.class);
                            String routeInfo = vehicleSnapshot.child("RouteInfo").getValue(String.class);
                            Boolean changeOption = vehicleSnapshot.child("ChangeOption").getValue(Boolean.class);

                            Log.d(TAG, "Vehicle Found: " + vehicleNo);
                            Log.d(TAG, "Chassis No: " + chassisNo);
                            Log.d(TAG, "Driver Name: " + driverName);
                            Log.d(TAG, "Route Info: " + routeInfo);
                            Log.d(TAG, "Change Option: " + changeOption);

                            // Update UI elements
                            ((TextView) findViewById(R.id.vehicle_no)).setText("Vehicle No: " + (vehicleNo != null ? vehicleNo : "N/A"));
                            ((TextView) findViewById(R.id.vehicle_chassis_no)).setText("Chassis No: " + (chassisNo != null ? chassisNo : "N/A"));
                            ((TextView) findViewById(R.id.driver_name)).setText("Driver Name: " + (driverName != null ? driverName : "N/A"));
                            ((TextView) findViewById(R.id.route_info)).setText("Route Info: " + (routeInfo != null ? routeInfo : "N/A"));
                            ((TextView) findViewById(R.id.change_option)).setText("Change Option: " + (changeOption != null && changeOption ? "Yes" : "No"));

                            return; // Stop after finding the first matching vehicle
                        }
                    }
                    Log.e(TAG, "No matching vehicle found for RFID: " + rfidTag);
                    Toast.makeText(QRCodeDetailsActivity.this, "No vehicle details found!", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "No vehicles found under transporter: " + transporterID);
                    Toast.makeText(QRCodeDetailsActivity.this, "No vehicles found for this transporter!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching vehicle details", error.toException());
                Toast.makeText(QRCodeDetailsActivity.this, "Error loading vehicle details", Toast.LENGTH_SHORT).show();
            }
        });
    }


    // Fetch company details using the dynamically retrieved SupplierID
    private void fetchCompanyDetails(String supplierID) {
        if (supplierID == null || supplierID.isEmpty()) {
            Log.e(TAG, "SupplierID is null or empty, skipping company fetch");
            return;
        }

        dbRef.child("companies").child(supplierID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Extract company details
                    String businessName = snapshot.child("BusinessName").getValue(String.class);
                    String businessAddress = snapshot.child("BusinessAddress").getValue(String.class);
                    String cnic = snapshot.child("CNIC").getValue(String.class);
                    String email = snapshot.child("Email").getValue(String.class);
                    String ntn = snapshot.child("NTN").getValue(String.class);
                    String phoneNo = snapshot.child("PhoneNo").getValue(String.class);
                    String strn = snapshot.child("STRN").getValue(String.class);
                    String type = snapshot.child("Type").getValue(String.class);

                    // Log company details
                    Log.d(TAG, "Fetched Company Details for SupplierID: " + supplierID);
                    Log.d(TAG, "Business Name: " + businessName);
                    Log.d(TAG, "Business Address: " + businessAddress);
                    Log.d(TAG, "CNIC: " + cnic);
                    Log.d(TAG, "Email: " + email);
                    Log.d(TAG, "NTN: " + ntn);
                    Log.d(TAG, "Phone No: " + phoneNo);
                    Log.d(TAG, "STRN: " + strn);
                    Log.d(TAG, "Type: " + type);

                    // Set company details in TextViews
                    businessNameText.setText("Business Name: " + (businessName != null ? businessName : "N/A"));
                    businessAddressText.setText("Business Address: " + (businessAddress != null ? businessAddress : "N/A"));
                    cnicText.setText("CNIC: " + (cnic != null ? cnic : "N/A"));
                    emailText.setText("Email: " + (email != null ? email : "N/A"));
                    ntnText.setText("NTN: " + (ntn != null ? ntn : "N/A"));
                    phoneText.setText("Phone No: " + (phoneNo != null ? phoneNo : "N/A"));
                    strnText.setText("STRN: " + (strn != null ? strn : "N/A"));
                    typeText.setText("Type: " + (type != null ? type : "N/A"));
                } else {
                    Log.e(TAG, "No company details found for SupplierID: " + supplierID);
                    Toast.makeText(QRCodeDetailsActivity.this, "No company details found!", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching company details", error.toException());
                Toast.makeText(QRCodeDetailsActivity.this, "Error loading company details", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
