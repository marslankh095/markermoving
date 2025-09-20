package com.track.kwick_tracking_app.maps

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.preference.PreferenceManager
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.track.kwick_tracking_app.databinding.ActivityOsmNavigationBinding
import kotlinx.coroutines.*
import org.osmdroid.bonuspack.routing.OSRMRoadManager
import org.osmdroid.bonuspack.routing.Road
import org.osmdroid.bonuspack.routing.RoadManager
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker

class OsmNavigation : AppCompatActivity() {
    lateinit var binding: ActivityOsmNavigationBinding
    private var roadManager: OSRMRoadManager? = null
    private lateinit var startPoint: GeoPoint
    private lateinit var endPoint: GeoPoint
    private lateinit var movingMarker: Marker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().load(
            applicationContext,
            PreferenceManager.getDefaultSharedPreferences(applicationContext)
        )
        binding = ActivityOsmNavigationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap2() // Updated method call
        setupButtons()
    }

    private fun setupMap2() {
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK)
        binding.mapView.setMultiTouchControls(true)

        // Static coordinates for Lahore and Islamabad
        startPoint = GeoPoint(31.5497, 74.3436) // Lahore Coordinates
        endPoint = GeoPoint(33.6844, 73.0479) // Islamabad Coordinates

        // Log coordinates for debugging purposes
        Log.d("MapSetup", "Start Point (Lahore): Latitude: ${startPoint.latitude}, Longitude: ${startPoint.longitude}")
        Log.d("MapSetup", "End Point (Islamabad): Latitude: ${endPoint.latitude}, Longitude: ${endPoint.longitude}")

        binding.mapView.controller.setZoom(6.0) // Adjust zoom level to fit the map
        binding.mapView.controller.setCenter(startPoint)

        roadManager = OSRMRoadManager(this, "MY_USER_AGENT")

        CoroutineScope(Dispatchers.IO).launch {
            drawRoute()
        }

        // Add a marker for the start and end point
        addMarker(startPoint, "Start Location (Lahore)", Color.BLUE)
        addMarker(endPoint, "Destination (Islamabad)", Color.RED)

        // Add a dynamic marker for moving
        movingMarker = Marker(binding.mapView)
        movingMarker.position = startPoint  // Initially set to start point
        movingMarker.icon = createCustomMarker(Color.GREEN)
        binding.mapView.overlays.add(movingMarker)
    }

    private suspend fun drawRoute() {
        val waypoints = arrayListOf(startPoint, endPoint)
        val road = roadManager!!.getRoad(waypoints)

        if (road.mStatus != Road.STATUS_OK) {
            runOnUiThread {
                // Handle error in route loading
                Log.e("MapSetup", "Error loading route")
            }
            return
        }

        val roadOverlay = RoadManager.buildRoadOverlay(road)
        roadOverlay.width = 12f
        roadOverlay.color = Color.BLUE

        val durationInMinutes = (road.mDuration / 60).toInt() // Convert seconds to minutes
        val distanceInKm = String.format("%.1f km", road.mLength)

        withContext(Dispatchers.Main) {
            binding.mapView.overlays.add(roadOverlay)
            binding.mapView.invalidate()

            // Update UI elements for time and distance
            binding.remains.text = distanceInKm
            binding.remainstime.text = "$durationInMinutes min"
        }
    }

    private fun addMarker(point: GeoPoint, title: String, color: Int) {
        val marker = Marker(binding.mapView)
        marker.position = point
        marker.title = title
        marker.icon = createCustomMarker(color)
        binding.mapView.overlays.add(marker)
    }

    private fun createCustomMarker(color: Int): BitmapDrawable {
        val size = 80
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            this.color = color
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2.5f, paint)

        return BitmapDrawable(resources, bitmap)
    }

    private fun setupButtons() {
        binding.btnCenterLocation.setOnClickListener {
            binding.mapView.controller.animateTo(startPoint)
            binding.mapView.controller.setZoom(6.0)
        }

        binding.btnRecenter.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                drawRoute()
            }
        }

        // Add button to simulate marker movement
        binding.btnRedraw.setOnClickListener {
            simulateMarkerMovement()
        }
    }

    // Function to simulate the movement of the marker (in real life, you would update this with live data)
    private fun simulateMarkerMovement() {
        CoroutineScope(Dispatchers.IO).launch {
            for (i in 0..100) {  // Simulate movement
                val lat = startPoint.latitude + (endPoint.latitude - startPoint.latitude) * (i / 100.0)
                val lon = startPoint.longitude + (endPoint.longitude - startPoint.longitude) * (i / 100.0)
                val newPoint = GeoPoint(lat, lon)

                withContext(Dispatchers.Main) {
                    updateMarkerPosition(newPoint)
                }

                delay(100)  // Simulate movement delay
            }
        }
    }

    // Update the marker's position
    private fun updateMarkerPosition(newPoint: GeoPoint) {
        movingMarker.position = newPoint
        binding.mapView.controller.animateTo(newPoint)  // Move map center to the new position
        binding.mapView.invalidate()  // Refresh the map
    }
}
