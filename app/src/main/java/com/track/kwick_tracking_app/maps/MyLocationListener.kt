package com.track.kwick_tracking_app.maps

import android.location.Location

interface MyLocationListener {
    fun onLocationChanged(location: Location)
}