package com.track.kwick_tracking_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.journeyapps.barcodescanner.ScanOptions
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult

class Bar : AppCompatActivity() {

    private lateinit var scanQrBtn: ImageView
    private lateinit var scannedValueTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.bar2)

        scanQrBtn = findViewById(R.id.btn_scan)
        scannedValueTv = findViewById(R.id.scannedValueTv)
        registerUiListener()
    }

    private fun registerUiListener() {
        scanQrBtn.setOnClickListener {
            scannerLauncher.launch(ScanOptions().setPrompt("Scan QR Code").setDesiredBarcodeFormats(ScanOptions.QR_CODE))
        }
    }

    private val scannerLauncher = registerForActivityResult<ScanOptions, ScanIntentResult>(ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(this, "Cancelled", Toast.LENGTH_SHORT).show()
        } else {
            scannedValueTv.text = "Scanned Value : " + result.contents
            // Send the scanned QR value to QRCodeDetailsActivity
            val intent = Intent(this, QRCodeDetailsActivity::class.java)
            intent.putExtra("qrCode", result.contents)  // Passing the QR code value
            startActivity(intent)
        }
    }
}
