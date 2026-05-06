package com.antharjala.watch.data

import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.PropertyName

data class BorewellData(
    @get:PropertyName("latitude") @set:PropertyName("latitude") var latitude: Double = 0.0,
    @get:PropertyName("longitude") @set:PropertyName("longitude") var longitude: Double = 0.0,
    @get:PropertyName("depth") @set:PropertyName("depth") var depth: Double = 0.0,
    @get:PropertyName("yield") @set:PropertyName("yield") var yield: Double = 0.0,
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis()
) {
    fun toLatLng(): LatLng = LatLng(latitude, longitude)
}
